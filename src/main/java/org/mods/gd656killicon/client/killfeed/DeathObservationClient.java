package org.mods.gd656killicon.client.killfeed;

import java.util.UUID;
import net.minecraft.client.Minecraft;
import org.mods.gd656killicon.common.feed.DeathObservationEvent;

/** Read by the native-state downed provider; this class owns no death UI or highlight. */
public final class DeathObservationClient {
    private static final DeathObservationState STATE=new DeathObservationState();
    public record Receipt(DeathObservationEvent event,long receivedAtNanos) {}
    private static long receivedAtNanos;
    private DeathObservationClient() {}
    public static void receive(DeathObservationEvent event){var player=Minecraft.getInstance().player;if(player!=null&&player.getUUID().equals(event.victimId())&&STATE.accept(event,net.minecraft.Util.getMillis()))receivedAtNanos=System.nanoTime();}
    /** scope is the wire scope: room:room_07, or dimension:minecraft:overworld outside rooms. */
    public static DeathObservationEvent current(UUID victim,String scope){return STATE.current(victim,scope,net.minecraft.Util.getMillis());}
    public static Receipt currentReceipt(UUID victim,String scope){var event=current(victim,scope);return event==null?null:new Receipt(event,receivedAtNanos);}
    public static void clear(UUID victim){STATE.clear(victim);}
    public static void reset(){STATE.reset();receivedAtNanos=0;}
}
