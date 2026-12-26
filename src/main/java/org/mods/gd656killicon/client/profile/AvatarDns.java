package org.mods.gd656killicon.client.profile;

import com.google.gson.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.*;
import org.mods.gd656killicon.profile.avatar.AvatarUrl;

/** Preserve public-only connections when a local VPN represents domains with 198.18/15 fake IPs. */
public final class AvatarDns {
    private record Cached(InetAddress[] addresses,long until) {}
    private static final Map<String,Cached> cache=new LinkedHashMap<>();
    private static final class Doh {
        static final CloseableHttpClient CLIENT=HttpClients.custom().setDnsResolver(AvatarUrl::resolvePublic)
            .setDefaultRequestConfig(RequestConfig.custom().setConnectTimeout(3000).setSocketTimeout(3000).setConnectionRequestTimeout(3000).build())
            .setMaxConnTotal(2).setMaxConnPerRoute(2).disableAutomaticRetries().disableRedirectHandling().disableCookieManagement().build();
    }
    public static boolean fake(InetAddress address){byte[] b=address.getAddress();return b.length==4&&(b[0]&255)==198&&((b[1]&255)==18||(b[1]&255)==19);}
    public static InetAddress[] resolve(String host)throws UnknownHostException {
        InetAddress[] addresses=InetAddress.getAllByName(host);boolean virtual=false;
        for(var address:addresses){if(fake(address))virtual=true;else if(!AvatarUrl.isPublic(address))throw new UnknownHostException("图片域名指向非公网地址");}
        if(!virtual)return addresses;
        synchronized(cache){var hit=cache.get(host);if(hit!=null&&hit.until()>System.currentTimeMillis())return hit.addresses().clone();}
        var request=new HttpGet("https://1.1.1.1/dns-query?name="+URLEncoder.encode(host,StandardCharsets.UTF_8)+"&type=A");request.setHeader("Accept","application/dns-json");
        try(var response=Doh.CLIENT.execute(request)){
            if(response.getStatusLine().getStatusCode()!=200||response.getEntity()==null)throw new IOException("公开DNS查询失败");
            byte[] raw;try(var input=response.getEntity().getContent()){raw=input.readNBytes(16385);}if(raw.length>16384)throw new IOException("DNS响应过大");
            addresses=parse(new String(raw,StandardCharsets.UTF_8));
            synchronized(cache){cache.put(host,new Cached(addresses,System.currentTimeMillis()+60000));while(cache.size()>64)cache.remove(cache.keySet().iterator().next());}
            return addresses.clone();
        }catch(IOException|JsonParseException|IllegalStateException|IllegalArgumentException e){var failure=new UnknownHostException("图床域名解析失败，请检查代理DNS或稍后重试");failure.initCause(e);throw failure;}
        finally{request.releaseConnection();}
    }
    public static InetAddress[] parse(String input)throws UnknownHostException {
        try{return parseResponse(input);}catch(JsonParseException|IllegalStateException|NullPointerException|NumberFormatException e){var invalid=new UnknownHostException("公开DNS响应格式无效");invalid.initCause(e);throw invalid;}
    }
    private static InetAddress[] parseResponse(String input)throws UnknownHostException {
        var data=JsonParser.parseString(input).getAsJsonObject();
        if(!data.has("Status")||data.get("Status").getAsInt()!=0||!data.has("Answer"))throw new UnknownHostException("图床没有公开IPv4地址");
        var result=new ArrayList<InetAddress>();
        for(var item:data.getAsJsonArray("Answer")){var answer=item.getAsJsonObject();if(answer.get("type").getAsInt()!=1)continue;String ip=answer.get("data").getAsString();if(!ip.matches("[0-9.]+"))throw new UnknownHostException("DNS地址无效");var address=InetAddress.getByName(ip);if(!AvatarUrl.isPublic(address))throw new UnknownHostException("图片域名指向非公网地址");result.add(address);if(result.size()>16)throw new UnknownHostException("DNS地址过多");}
        if(result.isEmpty())throw new UnknownHostException("图床没有公开IPv4地址");return result.toArray(InetAddress[]::new);
    }
    private AvatarDns() {}
}
