package org.mods.gd656killicon.profile.avatar;

import com.google.gson.*;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/** Server-thread metadata ledger. Each transition commits one UUID file before acknowledgement. */
public final class AvatarStore {
    public record Ref(UUID id,String url,String hash,long revision) {}
    public record Pending(UUID id,String url,long time) {}
    public record Entry(UUID id,String account,String label,long revision,String url,String hash,Pending pending,String state,String reason,UUID reviewer,long reviewedAt) {
        public Ref ref(){return new Ref(id,url,hash,revision);}
    }
    private static final Gson JSON=new Gson();
    private final Path directory;
    private final Map<UUID,Entry> entries=new HashMap<>();
    public AvatarStore(Path directory)throws IOException {
        this.directory=directory;Files.createDirectories(directory);
        try(var files=Files.newDirectoryStream(directory,"*.json")){
            for(Path path:files)try{
                if(Files.size(path)>16384)throw new IllegalArgumentException("记录过大");
                UUID id=UUID.fromString(path.getFileName().toString().replaceFirst("\\.json$",""));
                Entry entry=JSON.fromJson(Files.readString(path,StandardCharsets.UTF_8),Entry.class);
                if(entry==null||!id.equals(entry.id())||entry.revision()<0||entry.account()==null||entry.label()==null||entry.state()==null||entry.reason()==null)throw new IllegalArgumentException("审核字段缺失");
                if(entry.url()==null||entry.hash()==null||entry.url().isEmpty()!=entry.hash().isEmpty())throw new IllegalArgumentException("头像引用不完整");
                if(!entry.url().isEmpty()){AvatarUrl.normalize(entry.url());AvatarUrl.hash(entry.hash());}
                if(entry.pending()!=null){Objects.requireNonNull(entry.pending().id());AvatarUrl.normalize(entry.pending().url());}
                entries.put(id,entry);
            }catch(JsonParseException|IllegalArgumentException|NullPointerException e){throw new IOException("头像审核记录无法读取: "+path.getFileName(),e);}
        }
    }
    public Entry read(UUID id){return entries.getOrDefault(id,new Entry(id,"","",0,"","",null,"SKIN","",null,0));}
    public List<Entry> reviews(){return entries.values().stream().filter(e->e.pending()!=null||!e.hash().isEmpty()).sorted(Comparator.<Entry>comparingInt(e->e.pending()==null?1:0).thenComparing(Comparator.comparingLong((Entry e)->e.pending()==null?e.reviewedAt():e.pending().time()).reversed()).thenComparing(e->e.id().toString())).toList();}
    public Entry submit(UUID id,String account,String label,String input)throws IOException {
        String url=AvatarUrl.normalize(input);Entry old=read(id);
        if(old.pending()==null&&entries.values().stream().filter(e->e.pending()!=null).count()>=1024)throw new IllegalArgumentException("审核队列已满，请稍后提交");
        return commit(new Entry(id,account,label,old.revision()+1,old.url(),old.hash(),new Pending(UUID.randomUUID(),url,System.currentTimeMillis()),"PENDING","",old.reviewer(),old.reviewedAt()));
    }
    public Entry approve(UUID id,UUID pending,String hash,UUID reviewer)throws IOException {
        Entry old=matchingPending(id,pending);AvatarUrl.hash(hash);
        return commit(new Entry(id,old.account(),old.label(),old.revision()+1,old.pending().url(),hash,null,"APPROVED","",reviewer,System.currentTimeMillis()));
    }
    public Entry reject(UUID id,UUID pending,String reason,UUID reviewer)throws IOException {
        Entry old=matchingPending(id,pending);
        return commit(new Entry(id,old.account(),old.label(),old.revision()+1,old.url(),old.hash(),null,"REJECTED",reason(reason),reviewer,System.currentTimeMillis()));
    }
    public Entry clear(UUID id,long revision)throws IOException {
        Entry old=matchingRevision(id,revision);
        return commit(new Entry(id,old.account(),old.label(),old.revision()+1,"","",null,"SKIN","",null,System.currentTimeMillis()));
    }
    public Entry revoke(UUID id,long revision,String reason,UUID reviewer)throws IOException {
        Entry old=matchingRevision(id,revision);
        return commit(new Entry(id,old.account(),old.label(),old.revision()+1,"","",null,"REVOKED",reason(reason),reviewer,System.currentTimeMillis()));
    }
    private Entry matchingPending(UUID id,UUID pending){Entry old=read(id);if(old.pending()==null||!old.pending().id().equals(pending))throw new IllegalArgumentException("这份提交已更新，请刷新后重新预览");return old;}
    private Entry matchingRevision(UUID id,long revision){Entry old=read(id);if(old.revision()!=revision)throw new IllegalArgumentException("审核状态已更新，请刷新后重试");return old;}
    private static String reason(String input){String result=Objects.requireNonNull(input).strip();if(result.isEmpty()||result.length()>160||result.codePoints().anyMatch(Character::isISOControl))throw new IllegalArgumentException("请填写1–160字的审核原因");return result;}
    private Entry commit(Entry entry)throws IOException {
        Path temporary=Files.createTempFile(directory,"review-",".tmp");
        try{
            try(var file=FileChannel.open(temporary,StandardOpenOption.WRITE)){ByteBuffer data=StandardCharsets.UTF_8.encode(JSON.toJson(entry));while(data.hasRemaining())file.write(data);file.force(true);}
            Path target=directory.resolve(entry.id()+".json");
            try{Files.move(temporary,target,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}catch(AtomicMoveNotSupportedException e){Files.move(temporary,target,StandardCopyOption.REPLACE_EXISTING);}
        }finally{Files.deleteIfExists(temporary);}
        entries.put(entry.id(),entry);return entry;
    }
}
