package org.mods.gd656killicon.profile.avatar;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.util.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.mods.gd656killicon.profile.ProfileServer;
import static org.mods.gd656killicon.profile.avatar.AvatarStore.*;

@Mod.EventBusSubscriber(modid="gd656killicon",bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class AvatarServer {
    private static final Map<MinecraftServer,AvatarStore> stores=new HashMap<>();
    private static final Map<UUID,Long> actions=new HashMap<>(),submissions=new HashMap<>(),queries=new HashMap<>();
    private AvatarServer() {}
    private static AvatarStore store(MinecraftServer server)throws IOException {var value=stores.get(server);if(value==null){value=new AvatarStore(server.getWorldPath(LevelResource.ROOT).resolve("gd656killicon/profiles/external-avatars"));stores.put(server,value);}return value;}
    @SubscribeEvent public static void stopped(ServerStoppedEvent e){stores.remove(e.getServer());actions.clear();submissions.clear();queries.clear();}
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){UUID id=e.getEntity().getUUID();actions.remove(id);submissions.remove(id);queries.remove(id);}
    public static void query(ServerPlayer player,AvatarNetwork.Query query){
        long now=System.currentTimeMillis();Long last=queries.put(player.getUUID(),now);if(last!=null&&now-last<200)return;
        try{
            var store=store(player.server);var refs=query.ids().stream().distinct().limit(32).map(id->store.read(id).ref()).toList();
            int page=-1,pages=0;List<Entry> reviews=List.of();
            if(query.page()>=0){if(!player.hasPermissions(2))throw new IllegalArgumentException("头像审核需要管理员权限");var all=store.reviews();pages=Math.max(1,(all.size()+5)/6);page=Math.min(query.page(),pages-1);reviews=all.subList(page*6,Math.min(all.size(),page*6+6));}
            AvatarNetwork.reply(player,new AvatarNetwork.Result(0,"",query.self()?store.read(player.getUUID()):null,player.hasPermissions(2),refs,reviews,page,pages));
        }catch(IllegalArgumentException e){replyError(player,0,e.getMessage());}catch(IOException e){failure(player,0,e);}
    }
    public static void action(ServerPlayer player,AvatarNetwork.Action request){
        try{
            if(request.request()<=0)throw new IllegalArgumentException("请求编号无效，请重新打开头像页面");
            int kind=request.kind();if(kind<0||kind>4)throw new IllegalArgumentException("头像操作无效");
            if(kind<=1&&!request.target().equals(player.getUUID()))throw new IllegalArgumentException("只能修改自己的头像");
            if(kind>=2&&!player.hasPermissions(2))throw new IllegalArgumentException("头像审核需要管理员权限");
            long now=System.currentTimeMillis();Long last=actions.get(player.getUUID());if(last!=null&&now-last<350)throw new IllegalArgumentException("操作较快，请稍后重试");actions.put(player.getUUID(),now);
            var store=store(player.server);Entry next;
            if(kind==0){Long submitted=submissions.get(player.getUUID());if(submitted!=null&&now-submitted<10000)throw new IllegalArgumentException("请间隔10秒再提交头像");next=store.submit(player.getUUID(),player.getScoreboardName(),ProfileServer.displayName(player),request.value());submissions.put(player.getUUID(),now);}
            else if(kind==1)next=store.clear(player.getUUID(),request.revision());
            else if(kind==2)next=store.approve(request.target(),request.pending(),request.value(),player.getUUID());
            else if(kind==3)next=store.reject(request.target(),request.pending(),request.reason(),player.getUUID());
            else next=store.revoke(request.target(),request.revision(),request.reason(),player.getUUID());
            String message=switch(kind){case 0->"已提交，等待管理员审核";case 1->"已恢复皮肤头像";case 2->"审核通过";case 3->"已退回头像申请";default->"已撤销头像";};
            AvatarNetwork.reply(player,new AvatarNetwork.Result(request.request(),message,store.read(player.getUUID()),player.hasPermissions(2),List.of(next.ref()),List.of(),-1,0));
            var target=player.server.getPlayerList().getPlayer(next.id());
            for(var other:player.server.getPlayerList().getPlayers())if(other!=player){
                if(kind==1||kind==2||kind==4||other==target)AvatarNetwork.reply(other,new AvatarNetwork.Result(0,"",other==target?next:null,other.hasPermissions(2),List.of(next.ref()),List.of(),-1,0));
            }
        }catch(IllegalArgumentException e){replyError(player,request.request(),e.getMessage());}catch(IOException e){failure(player,request.request(),e);}
    }
    private static void replyError(ServerPlayer player,int request,String message){AvatarNetwork.reply(player,new AvatarNetwork.Result(request,message,null,player.hasPermissions(2),List.of(),List.of(),-1,0));}
    private static void failure(ServerPlayer player,int request,IOException error){LogUtils.getLogger().error("Cannot access avatar review for {}",player.getUUID(),error);replyError(player,request,"头像审核记录读写失败，请联系服主检查存档");}
}
