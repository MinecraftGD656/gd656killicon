package org.mods.gd656killicon.profile;
import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.text.Normalizer;
import java.util.*;

/** Server-owned UUID records. Name reservation and profile bytes commit together before acknowledgement. */
public final class ProfileStore {
    public record Stored(String displayName,String avatar) {
        public byte[] avatarBytes(){return avatar.isEmpty()?new byte[0]:Base64.getDecoder().decode(avatar);}
    }
    private static final Gson JSON=new Gson();
    private final Path directory;
    private final Map<UUID,Stored> records=new HashMap<>();
    private final Map<String,UUID> names=new HashMap<>();
    public ProfileStore(Path directory)throws IOException {
        this.directory=directory;Files.createDirectories(directory);
        try(var files=Files.newDirectoryStream(directory,"*.json")){
            for(Path path:files){
                UUID id;try{id=UUID.fromString(path.getFileName().toString().replaceFirst("\\.json$",""));}
                catch(IllegalArgumentException e){throw new IOException("个人资料文件名无效: "+path.getFileName(),e);}
                Stored value;
                try {
                    if(Files.size(path)>65536)throw new IOException("个人资料文件过大: "+path.getFileName());
                    value=JSON.fromJson(Files.readString(path,StandardCharsets.UTF_8),Stored.class);
                    if(value==null||value.displayName()==null||value.avatar()==null)throw new IllegalArgumentException("缺少资料字段");
                    value=new Stored(normalizeName(value.displayName()),value.avatar());
                    byte[] avatar=value.avatarBytes();if(avatar.length>BattlefieldProfile.MAX_AVATAR_BYTES)throw new IllegalArgumentException("头像数据过大");
                } catch(JsonParseException|IllegalArgumentException e){throw new IOException("个人资料无法读取: "+path.getFileName(),e);}
                if(!value.displayName().isEmpty()&&names.putIfAbsent(key(value.displayName()),id)!=null)throw new IOException("个人资料中存在重复显示 ID: "+path.getFileName());
                records.put(id,value);
            }
        }
    }
    public Stored read(UUID id){return records.getOrDefault(id,new Stored("",""));}
    public boolean contains(UUID id){return records.containsKey(id);}
    /** Name changes preserve legacy on-disk image data while external avatars use their own ledger. */
    public Stored saveName(UUID id,String name)throws IOException {
        String normalized=normalizeName(name);UUID owner=names.get(key(normalized));
        if(!normalized.isEmpty()&&owner!=null&&!owner.equals(id))throw new IllegalArgumentException("这个显示 ID 已被使用");
        Stored next=new Stored(normalized,read(id).avatar());writeJson(directory.resolve(id+".json"),next);
        Stored old=records.put(id,next);if(old!=null&&!old.displayName().isEmpty())names.remove(key(old.displayName()),id);
        if(!normalized.isEmpty())names.put(key(normalized),id);return next;
    }
    public Stored save(UUID id,String name,byte[] avatar)throws IOException {
        String normalized=normalizeName(name);UUID owner=names.get(key(normalized));
        if(!normalized.isEmpty()&&owner!=null&&!owner.equals(id))throw new IllegalArgumentException("这个显示 ID 已被使用");
        if(avatar.length>BattlefieldProfile.MAX_AVATAR_BYTES)throw new IllegalArgumentException("头像文件过大");
        byte[] image=ProfileImages.normalize(avatar,64);
        var next=new Stored(normalized,Base64.getEncoder().encodeToString(image));
        writeJson(directory.resolve(id+".json"),next);
        Stored old=records.put(id,next);if(old!=null&&!old.displayName().isEmpty())names.remove(key(old.displayName()),id);
        if(!normalized.isEmpty())names.put(key(normalized),id);
        return next;
    }
    static void writeJson(Path target,Object value)throws IOException{
        Path temporary=target.resolveSibling(target.getFileName()+".tmp");Files.writeString(temporary,JSON.toJson(value),StandardCharsets.UTF_8);
        try{Files.move(temporary,target,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}
        catch(AtomicMoveNotSupportedException e){Files.move(temporary,target,StandardCopyOption.REPLACE_EXISTING);}
    }
    public static String key(String value){return Normalizer.normalize(value,Normalizer.Form.NFKC).toLowerCase(Locale.ROOT);}
    public static String normalizeName(String value){
        String name=Normalizer.normalize(Objects.requireNonNull(value),Normalizer.Form.NFKC).strip();if(name.isEmpty())return "";
        int length=name.codePointCount(0,name.length());
        if(length<2||length>BattlefieldProfile.MAX_NAME)throw new IllegalArgumentException("显示 ID 需要 2–24 个字符");
        if(name.codePoints().anyMatch(c->!Character.isLetterOrDigit(c)&&" _-.·".indexOf(c)<0))throw new IllegalArgumentException("显示 ID 可使用中文、字母、数字、空格及 _ - . ·");
        return name;
    }
}
