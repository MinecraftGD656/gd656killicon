package org.mods.gd656killicon.profile;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import static org.mods.gd656killicon.profile.BattlefieldProfile.*;

/** Server-thread career ledger. Dirty accounts are coalesced and written one at a time. */
public final class CareerStore {
    private record Progress(long since,Map<String,Long> weapons,Map<String,Long> honors,List<Battle> battles) {}
    private static final Gson JSON=new Gson();
    private final Path directory;
    private final Map<UUID,Progress> cache=new HashMap<>();
    private final Set<UUID> dirty=new LinkedHashSet<>();
    private final String session=UUID.randomUUID().toString();
    public CareerStore(Path directory)throws IOException{this.directory=directory;Files.createDirectories(directory);}
    public String matchKey(String room,long instance){return session+":"+room+":"+instance;}
    private Progress read(UUID id)throws IOException {
        var value=cache.get(id);if(value!=null)return value;
        Path file=directory.resolve(id+".json");
        if(Files.exists(file))try{
            if(Files.size(file)>4*1024*1024)throw new IOException("Career file exceeds 4 MiB: "+id);
            value=JSON.fromJson(Files.readString(file,StandardCharsets.UTF_8),Progress.class);
            if(value==null||value.weapons()==null||value.honors()==null||value.battles()==null)throw new IllegalArgumentException("Missing career fields");
            for(var counts:List.of(value.weapons(),value.honors()))for(var entry:counts.entrySet())if(entry.getKey()==null||entry.getValue()==null||entry.getValue()<0)throw new IllegalArgumentException("Invalid career count");
            value=new Progress(value.since(),Map.copyOf(value.weapons()),Map.copyOf(value.honors()),List.copyOf(value.battles()));
        }catch(JsonParseException|IllegalArgumentException e){throw new IOException("Cannot read career: "+id,e);}
        else value=new Progress(System.currentTimeMillis(),Map.of(),Map.of(),List.of());
        cache.put(id,value);return value;
    }
    public void weapon(UUID id,String weapon)throws IOException{increment(id,weapon,true);}
    public long weaponKills(UUID id,String weapon)throws IOException{return read(id).weapons().getOrDefault(weapon,0L);}
    public void honor(UUID id,String honor)throws IOException{increment(id,honor,false);}
    private void increment(UUID id,String key,boolean weapon)throws IOException {
        if(key==null||key.isBlank()||key.length()>256)return;
        var old=read(id);var counts=new HashMap<>(weapon?old.weapons():old.honors());counts.merge(key,1L,Math::addExact);
        cache.put(id,new Progress(old.since(),weapon?Map.copyOf(counts):old.weapons(),weapon?old.honors():Map.copyOf(counts),old.battles()));dirty.add(id);
    }
    public boolean battle(UUID id,Battle battle)throws IOException {
        var old=read(id);if(old.battles().stream().anyMatch(b->b.key().equals(battle.key())))return false;
        var battles=new ArrayList<>(old.battles());battles.add(0,battle);if(battles.size()>20)battles.subList(20,battles.size()).clear();
        cache.put(id,new Progress(old.since(),old.weapons(),old.honors(),List.copyOf(battles)));dirty.add(id);return true;
    }
    public History history(UUID id,Map<String,Integer> originalHonors)throws IOException {
        var p=read(id);var honors=new HashMap<>(p.honors());originalHonors.forEach((key,value)->{if(value!=null&&value>0)honors.merge(key,value.longValue(),Math::addExact);});
        return new History(p.since(),top(p.weapons()),top(honors),p.battles(),"");
    }
    private static List<Count> top(Map<String,Long> values){return values.entrySet().stream().sorted(Map.Entry.<String,Long>comparingByValue().reversed().thenComparing(Map.Entry::getKey)).limit(20).map(e->new Count(e.getKey(),e.getValue())).toList();}
    public void flush(UUID id)throws IOException{if(!dirty.contains(id))return;ProfileStore.writeJson(directory.resolve(id+".json"),cache.get(id));dirty.remove(id);}
    public void flushOne()throws IOException{if(!dirty.isEmpty())flush(dirty.iterator().next());}
    public void flushAll()throws IOException{IOException failure=null;for(UUID id:List.copyOf(dirty))try{flush(id);}catch(IOException e){if(failure==null)failure=e;else failure.addSuppressed(e);}if(failure!=null)throw failure;}
    public void evict(UUID id)throws IOException{flush(id);cache.remove(id);}
}
