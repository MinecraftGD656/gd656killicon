package org.mods.gd656killicon.profile.avatar;

import java.net.*;

/** Player-supplied image addresses; DNS policy is enforced by the client's actual connector. */
public final class AvatarUrl {
    public static final int MAX_LENGTH=2048;
    private AvatarUrl() {}
    public static String normalize(String input){
        if(input==null)throw new IllegalArgumentException("请输入图片直链");
        String value=input.strip();
        if(value.isEmpty()||value.length()>MAX_LENGTH)throw new IllegalArgumentException("请输入2048字符以内的HTTPS图片直链");
        URI uri;try{uri=new URI(value);}catch(URISyntaxException e){throw new IllegalArgumentException("图片链接格式无效");}
        String host=uri.getHost();
        if(!"https".equalsIgnoreCase(uri.getScheme())||host==null||uri.getUserInfo()!=null||uri.getFragment()!=null||(uri.getPort()!=-1&&uri.getPort()!=443))throw new IllegalArgumentException("请使用公开的HTTPS图片直链，端口为443");
        String plain=host.replace("[","").replace("]","").toLowerCase(java.util.Locale.ROOT);
        if(plain.equals("localhost")||plain.endsWith(".localhost")||plain.endsWith(".local")||plain.endsWith(".internal"))throw new IllegalArgumentException("头像链接须指向公网图片");
        if(plain.matches("[0-9.]+")||plain.indexOf(':')>=0){
            try{if(!isPublic(InetAddress.getByName(plain)))throw new IllegalArgumentException("头像链接须指向公网图片");}
            catch(UnknownHostException e){throw new IllegalArgumentException("图片地址无效");}
        }
        String encoded=uri.toASCIIString();if(encoded.length()>MAX_LENGTH)throw new IllegalArgumentException("图片链接编码后超过2048字符，请使用较短直链");return encoded;
    }
    public static InetAddress[] resolvePublic(String host)throws UnknownHostException {
        InetAddress[] addresses=InetAddress.getAllByName(host);
        for(var address:addresses)if(!isPublic(address))throw new UnknownHostException("图片域名指向非公网地址");
        return addresses;
    }
    public static boolean isPublic(InetAddress address){
        if(address.isAnyLocalAddress()||address.isLoopbackAddress()||address.isLinkLocalAddress()||address.isSiteLocalAddress()||address.isMulticastAddress())return false;
        byte[] bytes=address.getAddress();int a=bytes[0]&255,b=bytes[1]&255;
        if(bytes.length==4){
            int c=bytes[2]&255;
            return a!=0&&a<224&&!(a==100&&b>=64&&b<=127)&&!(a==192&&b==0&&(c==0||c==2))&&!(a==198&&(b==18||b==19||b==51&&c==100))&&!(a==203&&b==0&&c==113);
        }
        return (a&0xe0)==0x20&&!(a==0x20&&b==1&&(bytes[2]&255)==0x0d&&(bytes[3]&255)==0xb8);
    }
    public static String hash(String value){
        if(value==null||!value.matches("[a-f0-9]{64}"))throw new IllegalArgumentException("图片指纹无效，请重新预览后审核");
        return value;
    }
}
