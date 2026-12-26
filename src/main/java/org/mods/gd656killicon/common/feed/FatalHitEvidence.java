package org.mods.gd656killicon.common.feed;

import java.util.*;

/** Joins a fatal hit to that projectile's damage evidence, including hurt events that end in downed state. */
public final class FatalHitEvidence {
    public record Hit(UUID victim,int entity,UUID attacker,UUID projectile,long tick) {}
    public record Gun(String id,boolean headshot) {}
    private final LinkedHashMap<Hit,Gun> hits=new LinkedHashMap<>();
    public void record(Hit hit,String gun,boolean headshot){
        if(hit.projectile()==null||gun==null||gun.isBlank())return;
        hits.put(hit,new Gun(gun,headshot));while(hits.size()>512)hits.remove(hits.keySet().iterator().next());
    }
    public Gun find(Hit hit){return hits.get(hit);}
    public void prune(long tick){hits.keySet().removeIf(hit->tick-hit.tick()>2);}
    public void clear(){hits.clear();}
}
