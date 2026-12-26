package org.mods.gd656killicon.common.feed;

import java.lang.reflect.*;
import java.util.*;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.fml.ModList;

/** Reads the exact 0.10.6 room/camp contract while keeping Conquest optional. */
final class ConquestFeedScope {
    private static final boolean PRESENT=ModList.get().isLoaded("gd656conquest");
    private static Method of,find,core,sameCamp,downed,level;
    private ConquestFeedScope() {}
    private static Object manager(MinecraftServer server)throws ReflectiveOperationException{
        if(of==null){
            var type=Class.forName("org.mods.gd656conquest.server.room.entry.RoomCoreRuntimeManager");
            of=type.getMethod("of",MinecraftServer.class);find=type.getMethod("findPlayerRoomId",UUID.class);core=type.getMethod("coreService");
            downed=type.getMethod("isPlayerDowned",UUID.class);
            level=Class.forName("org.mods.gd656conquest.server.player.level.PlayerLevelService").getMethod("getEffectiveLevel",ServerPlayer.class);
            sameCamp=Class.forName("org.mods.gd656conquest.server.room.core.RoomCoreService").getMethod("isSameCampPlayer",ServerPlayer.class,ServerPlayer.class);
        }
        return of.invoke(null,server);
    }
    static String room(ServerPlayer player)throws ReflectiveOperationException{
        if(!PRESENT)return "";
        Object manager=manager(player.server);var room=(Optional<?>)find.invoke(manager,player.getUUID());return room.isPresent()?room.get().toString():"";
    }
    static int relation(ServerPlayer viewer,ServerPlayer player,String room)throws ReflectiveOperationException{
        if(player==null)return KillFeedEvent.NEUTRAL;
        if(viewer.getUUID().equals(player.getUUID()))return KillFeedEvent.SELF;
        if(PRESENT&&!room.isEmpty()){
            Object service=core.invoke(manager(viewer.server));
            if(service==null)return KillFeedEvent.NEUTRAL;
            return Boolean.TRUE.equals(sameCamp.invoke(service,viewer,player))?KillFeedEvent.ALLY:KillFeedEvent.ENEMY;
        }
        return viewer.getTeam()==null||player.getTeam()==null?KillFeedEvent.NEUTRAL:viewer.isAlliedTo(player)?KillFeedEvent.ALLY:KillFeedEvent.ENEMY;
    }
    static boolean downed(ServerPlayer player)throws ReflectiveOperationException{if(!PRESENT)return false;Object manager=manager(player.server);return Boolean.TRUE.equals(downed.invoke(manager,player.getUUID()));}
    static int level(ServerPlayer player)throws ReflectiveOperationException{if(!PRESENT||player==null)return -1;manager(player.server);return (Integer)level.invoke(null,player);}
}
