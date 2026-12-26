package org.mods.gd656killicon.client.killfeed;

import java.util.*;
import org.mods.gd656killicon.common.feed.KillFeedEvent;

/** Bounded recent deaths; event identity survives theme changes and expires in real time. */
public final class KillFeedState {
    public static final long LIFETIME_MS=8000;
    public record Entry(KillFeedEvent event,long receivedAt) {}
    private final Deque<Entry> entries=new ArrayDeque<>();
    private final LinkedHashSet<UUID> seen=new LinkedHashSet<>();
    private String scope="";
    public void accept(KillFeedEvent event,long now){
        if(!scope.equals(event.scope())){clear();scope=event.scope();}
        if(!seen.add(event.eventId()))return;
        while(seen.size()>128)seen.remove(seen.iterator().next());
        entries.addFirst(new Entry(event,now));while(entries.size()>8)entries.removeLast();
    }
    public List<Entry> visible(long now){entries.removeIf(e->now-e.receivedAt()>=LIFETIME_MS);return List.copyOf(entries);}
    public void clear(){entries.clear();seen.clear();scope="";}
}
