package org.mods.gd656killicon.profile;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.util.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.server.ServerLifecycleHooks;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.mods.gd656killicon.server.data.PlayerDataManager;
import org.mods.gd656killicon.server.data.ServerData;
import static org.mods.gd656killicon.profile.BattlefieldProfile.*;

@Mod.EventBusSubscriber(modid="gd656killicon",bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class ProfileServer {
    @FunctionalInterface public interface CareerProvider { Career read(ServerPlayer player); }
    private static CareerProvider career=ProfileServer::coreCareer;
    private static final Map<MinecraftServer,ProfileStore> stores=new HashMap<>();
    private static final Map<MinecraftServer,CareerStore> careers=new HashMap<>();
    private ProfileServer() {}
    public static void register(CareerProvider provider){career=Objects.requireNonNull(provider);}
    @SubscribeEvent public static void stopped(ServerStoppedEvent event){
        var ledger=careers.remove(event.getServer());
        if(ledger!=null)try{ledger.flushAll();}catch(IOException e){LogUtils.getLogger().error("Cannot flush career records on shutdown",e);}
        stores.remove(event.getServer());
    }
    @SubscribeEvent public static void tick(TickEvent.ServerTickEvent event){
        var server=ServerLifecycleHooks.getCurrentServer();
        if(event.phase!=TickEvent.Phase.END||server==null||server.getTickCount()%5!=0)return;
        var ledger=careers.get(server);
        if(ledger!=null)try{ledger.flushOne();}catch(IOException e){LogUtils.getLogger().error("Cannot flush career record",e);}
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent event){
        if(event.getEntity() instanceof ServerPlayer player){var ledger=careers.get(player.server);
            if(ledger!=null)try{ledger.evict(player.getUUID());}catch(IOException e){LogUtils.getLogger().error("Cannot save departing player's career {}",player.getUUID(),e);}
        }
    }
    private static CareerStore ledger(MinecraftServer server)throws IOException {
        var value=careers.get(server);if(value==null){value=new CareerStore(server.getWorldPath(LevelResource.ROOT).resolve("gd656killicon/profiles/career"));careers.put(server,value);}return value;
    }
    public static void recordWeapon(ServerPlayer player,String weapon){
        try{ledger(player.server).weapon(player.getUUID(),weapon);}catch(IOException e){LogUtils.getLogger().error("Cannot record weapon kill for {}",player.getUUID(),e);}
    }
    /** Observation IDs carry a TACZ transport prefix before the existing canonical GunId. */
    public static long weaponKills(ServerPlayer player,String observedWeapon){
        if(player==null||observedWeapon==null||!observedWeapon.startsWith("tacz:"))return -1;
        String weapon=observedWeapon.substring(5);
        if(weapon.indexOf(':')<1)return -1;
        try{return ledger(player.server).weaponKills(player.getUUID(),weapon);}
        catch(IOException e){LogUtils.getLogger().error("Cannot read weapon career for {}",player.getUUID(),e);return -1;}
    }
    public static void recordHonor(ServerPlayer player,String honor){
        try{ledger(player.server).honor(player.getUUID(),honor);}catch(IOException e){LogUtils.getLogger().error("Cannot record honor for {}",player.getUUID(),e);}
    }
    public static void recordBattle(MinecraftServer server,UUID id,String room,String map,long instance,String outcome,int seconds,float score,int kills,int deaths,int assists,int revives){
        try{var ledger=ledger(server);ledger.battle(id,new Battle(ledger.matchKey(room,instance),map,outcome,System.currentTimeMillis(),seconds,score,kills,deaths,assists,revives));}
        catch(IOException e){LogUtils.getLogger().error("Cannot record completed battle for {}",id,e);}
    }
    private static History history(ServerPlayer player){
        try{return ledger(player.server).history(player.getUUID(),PlayerDataManager.get().getPlayerData(player.getUUID()).getAllHonorCounts());}
        catch(IOException e){LogUtils.getLogger().error("Cannot read career detail for {}",player.getUUID(),e);return new History(0,List.of(),List.of(),List.of(),"生涯明细读取失败，请联系服主检查存档");}
    }
    private static ProfileStore store(MinecraftServer server)throws IOException {
        var value=stores.get(server);if(value==null){value=new ProfileStore(server.getWorldPath(LevelResource.ROOT).resolve("gd656killicon/profiles"));stores.put(server,value);}return value;
    }
    private static Identity identity(ServerPlayer player,ProfileStore store){
        var value=store.read(player.getUUID());return new Identity(player.getUUID(),player.getScoreboardName(),value.displayName(),new byte[0]);
    }
    public static String displayName(ServerPlayer player){
        try{
            String name=store(player.server).read(player.getUUID()).displayName();
            return name.isBlank()?player.getScoreboardName():name;
        }catch(IOException e){
            LogUtils.getLogger().error("Cannot read chat display name for {}",player.getUUID(),e);
            return player.getScoreboardName();
        }
    }
    public static Career coreCareer(ServerPlayer player){
        var data=PlayerDataManager.get().getPlayerData(player.getUUID());
        return new Career(-1,-1,-1,-1,-1,data.getScore(),data.getKill(),data.getDeath(),data.getAssist(),data.getRevive(),-1,-1,-1,-1,-1);
    }
    public static void query(ServerPlayer sender,ProfileNetwork.Query query){
        try {
            var store=store(sender.server);var identities=new ArrayList<Identity>();
            for(UUID id:new LinkedHashSet<>(query.ids())){
                var player=sender.server.getPlayerList().getPlayer(id);
                if(player!=null)identities.add(identity(player,store));
                else if(PlayerDataManager.get().hasPlayerData(id)||store.contains(id)){
                    var data=PlayerDataManager.get().hasPlayerData(id)?PlayerDataManager.get().getPlayerData(id):null;
                    String account=data!=null&&!data.getLastLoginName().isBlank()?data.getLastLoginName():ServerData.get().getScoreHolderName(sender.server,id);
                    var profile=store.read(id);
                    identities.add(new Identity(id,account,profile.displayName(),new byte[0]));
                }
            }
            ProfileNetwork.reply(sender,new ProfileNetwork.Response(identities,query.career()?career.read(sender):null,"",false,false,query.career()?history(sender):null));
        }catch(IOException e){LogUtils.getLogger().error("Cannot read account profiles",e);ProfileNetwork.reply(sender,new ProfileNetwork.Response(List.of(),null,"个人资料读取失败，请联系服主检查存档",false));}
    }
    public static void update(ServerPlayer sender,ProfileNetwork.Update update){
        try {
            if(update.avatar().length>0)throw new IllegalArgumentException("请从头像页面提交图床直链，审核后生效");
            String name=ProfileStore.normalizeName(update.name());
            if(!name.isEmpty())for(var entry:PlayerDataManager.get().getAllPlayerData().entrySet()){
                if(!entry.getKey().equals(sender.getUUID())&&ProfileStore.key(entry.getValue().getLastLoginName()).equals(ProfileStore.key(name)))throw new IllegalArgumentException("这个 ID 对应另一位玩家的账号，请换一个");
            }
            var store=store(sender.server);store.saveName(sender.getUUID(),name);var card=identity(sender,store);
            ProfileNetwork.reply(sender,new ProfileNetwork.Response(List.of(card),career.read(sender),"",true));
            for(var player:sender.server.getPlayerList().getPlayers())if(player!=sender)ProfileNetwork.reply(player,new ProfileNetwork.Response(List.of(card),null,"",false));
        }catch(IllegalArgumentException e){ProfileNetwork.reply(sender,new ProfileNetwork.Response(List.of(),null,e.getMessage(),false,true));}
        catch(IOException e){LogUtils.getLogger().error("Cannot save account profile for {}",sender.getUUID(),e);ProfileNetwork.reply(sender,new ProfileNetwork.Response(List.of(),null,"资料保存失败，请检查图片或联系服主",false,true));}
    }
}
