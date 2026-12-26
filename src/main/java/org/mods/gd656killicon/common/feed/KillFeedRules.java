package org.mods.gd656killicon.common.feed;

import java.util.*;

/** Shared scope and duplicate rules, independent of the renderer and network transport. */
public final class KillFeedRules {
    private KillFeedRules() {}
    public static boolean visibleTo(String room,String dimension,String viewerRoom,String viewerDimension){
        return room.isEmpty()?viewerRoom.isEmpty()&&dimension.equals(viewerDimension):room.equals(viewerRoom);
    }
    public static KillFeedEvent.Kind weaponKind(KillFeedEvent.Kind fatal,boolean headshot){
        return switch(fatal){
            case EXPLOSION,FIRE,FALL,DROWN,SUICIDE->fatal;
            default->headshot?KillFeedEvent.Kind.HEADSHOT:KillFeedEvent.Kind.GUN;
        };
    }
    public static final class Deaths {
        private record Stamp(int entity,long tick) {}
        private final Map<UUID,Stamp> seen=new HashMap<>();
        public boolean accept(UUID victim,int entity,long tick){
            var old=seen.put(victim,new Stamp(entity,tick));
            return old==null||old.entity()!=entity||tick-old.tick()>1;
        }
        public void prune(long tick){seen.values().removeIf(value->tick-value.tick()>200);}
        public void clear(){seen.clear();}
    }
}
