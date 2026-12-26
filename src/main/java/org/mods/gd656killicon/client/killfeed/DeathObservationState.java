package org.mods.gd656killicon.client.killfeed;

import java.util.UUID;
import org.mods.gd656killicon.common.feed.DeathObservationEvent;

/** Single local victim observation; native revive/deploy completion can clear it immediately. */
public final class DeathObservationState {
    public static final long LIFETIME_MS=120_000;
    private DeathObservationEvent event;
    private long receivedAt;
    public boolean accept(DeathObservationEvent next,long now){
        if(event!=null&&event.scope().equals(next.scope())&&(event.eventId().equals(next.eventId())||next.serverTick()<event.serverTick()))return false;
        event=next;receivedAt=now;return true;
    }
    public DeathObservationEvent current(UUID victim,String scope,long now){
        if(event==null||now-receivedAt>=LIFETIME_MS||!event.victimId().equals(victim)||!event.scope().equals(scope))return null;
        return event;
    }
    public void clear(UUID victim){if(event!=null&&event.victimId().equals(victim))reset();}
    public void reset(){event=null;receivedAt=0;}
}
