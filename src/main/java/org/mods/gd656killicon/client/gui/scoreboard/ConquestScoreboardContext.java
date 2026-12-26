package org.mods.gd656killicon.client.gui.scoreboard;

import com.mojang.logging.LogUtils;
import org.mods.gd656killicon.client.bridge.ClientBridge;
import java.lang.reflect.Method;
import java.util.*;
import static org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.Match;

/** Reads the optional Conquest client's already-synchronised RoomHudSyncPacket state. */
final class ConquestScoreboardContext {
    private static final String[] GETTERS={"getRoomId","getRoomState","getSelfTeam","getScoreMethod",
        "getCampAScore","getCampBScore","getCampAGoal","getCampBGoal","getRunningSeconds","getRemainSeconds","getCaptureIcons","getExtraPayload"};
    private static Map<String,Method> access=resolve();
    private static ConquestMatchDecoder.Raw previous;
    private static String previousTeam;
    private static Match cached=Match.unknown();
    private ConquestScoreboardContext() {}
    private static Map<String,Method> resolve() {
        if(!ClientBridge.loader().isModLoaded("gd656conquest"))return null;
        try {
            Class<?> type=Class.forName("org.mods.gd656conquest.client.hud.ClientHudDebugState");
            Map<String,Method> result=new HashMap<>();
            for(String name:GETTERS)result.put(name,type.getMethod(name));
            return result;
        } catch(ReflectiveOperationException e) {
            LogUtils.getLogger().warn("Conquest HUD contract unavailable; see docs/scoreboard-data-interface/README.md",e);return null;
        }
    }
    private static String text(String name) throws ReflectiveOperationException {return (String)access.get(name).invoke(null);}
    private static int number(String name) throws ReflectiveOperationException {return (Integer)access.get(name).invoke(null);}
    static Match read(String leftTeam) {
        if(access==null)return Match.unknown();
        try {
            var raw=new ConquestMatchDecoder.Raw(text("getRoomId"),text("getRoomState"),text("getSelfTeam"),text("getScoreMethod"),
                number("getCampAScore"),number("getCampBScore"),number("getCampAGoal"),number("getCampBGoal"),
                number("getRunningSeconds"),number("getRemainSeconds"),text("getCaptureIcons"),text("getExtraPayload"));
            if(!raw.equals(previous) || !Objects.equals(leftTeam,previousTeam)) {
                cached=ConquestMatchDecoder.decode(raw,leftTeam);previous=raw;previousTeam=leftTeam;
            }
            return cached;
        } catch(ReflectiveOperationException | ClassCastException e) {
            LogUtils.getLogger().warn("Conquest HUD snapshot could not be read",e);access=null;
            previous=null;cached=Match.unknown();return cached;
        }
    }
}
