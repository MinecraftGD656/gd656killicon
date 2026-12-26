package org.mods.gd656killicon.client.profile;

import java.io.*;
import java.net.URI;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.*;
import org.mods.gd656killicon.profile.ProfileImages;
import org.mods.gd656killicon.profile.avatar.AvatarUrl;

/** Blocking image work for a bounded background executor; approved content is cached by SHA-256. */
public final class AvatarDownloads {
    public static final int MAX_BYTES=256*1024,MAX_DIMENSION=512;
    public static final long CACHE_BYTES=64L*1024*1024;
    public record Image(String hash,byte[] png) {}
    @FunctionalInterface public interface Source {byte[] read(String url)throws IOException;}
    private final Path directory;
    private final Source source;
    private static final class Http {
        static final CloseableHttpClient CLIENT=HttpClients.custom().setDnsResolver(AvatarDns::resolve)
            .setDefaultRequestConfig(RequestConfig.custom().setConnectTimeout(5000).setSocketTimeout(5000).setConnectionRequestTimeout(3000).build())
            .setMaxConnTotal(2).setMaxConnPerRoute(2).disableAutomaticRetries().disableRedirectHandling().disableCookieManagement().build();
    }
    public AvatarDownloads(Path directory){this(directory,AvatarDownloads::readHttp);}
    public AvatarDownloads(Path directory,Source source){this.directory=directory;this.source=source;}
    public Image load(String input,String approvedHash)throws IOException {
        String url=AvatarUrl.normalize(input);
        if(!approvedHash.isEmpty())AvatarUrl.hash(approvedHash);
        Path cache=approvedHash.isEmpty()?null:directory.resolve(approvedHash+".img");
        if(cache!=null&&Files.isRegularFile(cache)){
            try{var result=decode(readBounded(Files.newInputStream(cache)),approvedHash);Files.setLastModifiedTime(cache,java.nio.file.attribute.FileTime.fromMillis(System.currentTimeMillis()));return result;}
            catch(IOException|IllegalArgumentException invalid){Files.deleteIfExists(cache);}
        }
        byte[] raw=source.read(url);var result=decode(raw,approvedHash);
        if(cache!=null){
            Files.createDirectories(directory);Path temporary=Files.createTempFile(directory,"avatar-",".tmp");
            try{Files.write(temporary,raw);try{Files.move(temporary,cache,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}catch(AtomicMoveNotSupportedException e){Files.move(temporary,cache,StandardCopyOption.REPLACE_EXISTING);}}
            finally{Files.deleteIfExists(temporary);}
            prune();
        }
        return result;
    }
    public static Image decode(byte[] raw,String approvedHash)throws IOException {
        if(raw.length==0||raw.length>MAX_BYTES)throw new IOException("头像图片须为256KiB以内的PNG或JPEG");
        String hash;try{hash=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(raw));}catch(NoSuchAlgorithmException impossible){throw new AssertionError(impossible);}
        if(!approvedHash.isEmpty()&&!hash.equals(approvedHash))throw new IOException("图片内容已变化，请重新提交审核");
        return new Image(hash,ProfileImages.normalize(raw,MAX_DIMENSION));
    }
    static byte[] readBounded(InputStream input)throws IOException {
        try(input;var output=new ByteArrayOutputStream()){
            long deadline=System.nanoTime()+12_000_000_000L;byte[] buffer=new byte[8192];int count,total=0;
            while((count=input.read(buffer))!=-1){total+=count;if(total>MAX_BYTES)throw new IOException("头像图片超过256KiB");if(System.nanoTime()>deadline)throw new IOException("头像下载超时");output.write(buffer,0,count);}
            return output.toByteArray();
        }
    }
    private static byte[] readHttp(String input)throws IOException {
        return readHttp(input,Http.CLIENT);
    }
    static byte[] readHttp(String input,CloseableHttpClient client)throws IOException {
        String url=input;
        for(int redirects=0;redirects<=3;redirects++){
            url=AvatarUrl.normalize(url);var request=new HttpGet(url);request.setHeader("Accept","image/png,image/jpeg");
            try(var response=client.execute(request)){
                int status=response.getStatusLine().getStatusCode();
                if(status==301||status==302||status==303||status==307||status==308){var location=response.getFirstHeader("Location");if(location==null)throw new IOException("图片重定向地址缺失");url=AvatarUrl.normalize(URI.create(url).resolve(location.getValue()).toString());continue;}
                if(status!=200)throw new IOException("图床返回HTTP "+status);
                var entity=response.getEntity();if(entity==null)throw new IOException("图床未返回图片");
                if(entity.getContentLength()>MAX_BYTES)throw new IOException("头像图片超过256KiB");
                return readBounded(entity.getContent());
            }finally{request.releaseConnection();}
        }
        throw new IOException("图片重定向次数过多，请使用直链");
    }
    private synchronized void prune()throws IOException {
        record Cached(Path path,long bytes,long time) {}
        try(var files=Files.newDirectoryStream(directory,"*.img")){
            var entries=new ArrayList<Cached>();long total=0;
            for(Path path:files)if(path.getFileName().toString().matches("[a-f0-9]{64}\\.img"))try{var attrs=Files.readAttributes(path,java.nio.file.attribute.BasicFileAttributes.class);entries.add(new Cached(path,attrs.size(),attrs.lastModifiedTime().toMillis()));total+=attrs.size();}catch(NoSuchFileException removed){}
            entries.sort(Comparator.comparingLong(Cached::time));
            for(Cached entry:entries){if(total<=CACHE_BYTES)break;Files.deleteIfExists(entry.path());total-=entry.bytes();}
        }
    }
}
