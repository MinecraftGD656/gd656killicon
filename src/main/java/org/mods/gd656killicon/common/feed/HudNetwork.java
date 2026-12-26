package org.mods.gd656killicon.common.feed;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;

/** Additive optional HUD v1 channel; existing main v4 and Conquest 107 codecs keep their owners. */
public final class HudNetwork {
    private static SimpleChannel channel;
    private HudNetwork() {}
    private static boolean compatible(String version){return version.equals("1")||version.equals(NetworkRegistry.ABSENT)||version.equals(NetworkRegistry.ACCEPTVANILLA);}
    public static void register(){
        channel=NetworkRegistry.newSimpleChannel(ResourceLocation.fromNamespaceAndPath("gd656killicon","hud"),()->"1",HudNetwork::compatible,HudNetwork::compatible);
        channel.messageBuilder(KillFeedEvent.class,0,NetworkDirection.PLAY_TO_CLIENT).decoder(HudNetwork::read).encoder(HudNetwork::write).consumerMainThread((event,context)->{
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->org.mods.gd656killicon.client.killfeed.KillFeedClient.receive(event));context.get().setPacketHandled(true);
        }).add();
        channel.messageBuilder(DeathObservationEvent.class,1,NetworkDirection.PLAY_TO_CLIENT).decoder(HudNetwork::readObservation).encoder(HudNetwork::writeObservation).consumerMainThread((event,context)->{
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->org.mods.gd656killicon.client.killfeed.DeathObservationClient.receive(event));context.get().setPacketHandled(true);
        }).add();
        KillFeedServer.register();
    }
    public static KillFeedEvent read(FriendlyByteBuf b){
        var event=b.readUUID();String scope=b.readUtf(160);var attacker=b.readBoolean()?b.readUUID():null;
        String attackerName=b.readUtf(64);var victim=b.readUUID();String victimName=b.readUtf(64),weapon=b.readUtf(192),name=b.readUtf(128);
        return new KillFeedEvent(event,scope,attacker,attackerName,victim,victimName,weapon,name,b.readEnum(KillFeedEvent.Kind.class),b.readUnsignedByte(),b.readUnsignedByte());
    }
    public static void write(KillFeedEvent event,FriendlyByteBuf b){
        b.writeUUID(event.eventId());b.writeUtf(event.scope(),160);b.writeBoolean(event.attackerId()!=null);if(event.attackerId()!=null)b.writeUUID(event.attackerId());
        b.writeUtf(event.attackerName(),64);b.writeUUID(event.victimId());b.writeUtf(event.victimName(),64);b.writeUtf(event.weaponId(),192);b.writeUtf(event.weaponName(),128);
        b.writeEnum(event.kind());b.writeByte(event.attackerRelation());b.writeByte(event.victimRelation());
    }
    public static void send(ServerPlayer player,KillFeedEvent event){if(channel!=null&&channel.isRemotePresent(player.connection.connection))channel.send(PacketDistributor.PLAYER.with(()->player),event);}
    public static DeathObservationEvent readObservation(FriendlyByteBuf b){return new DeathObservationEvent(b.readUUID(),b.readUtf(160),b.readUUID(),b.readBoolean()?b.readUUID():null,b.readUtf(64),b.readUtf(192),b.readUtf(128),b.readEnum(KillFeedEvent.Kind.class),b.readVarLong(),b.readFloat(),b.readFloat(),b.readVarInt(),b.readVarLong());}
    public static void writeObservation(DeathObservationEvent event,FriendlyByteBuf b){
        b.writeUUID(event.eventId());b.writeUtf(event.scope(),160);b.writeUUID(event.victimId());b.writeBoolean(event.attackerId()!=null);if(event.attackerId()!=null)b.writeUUID(event.attackerId());
        b.writeUtf(event.attackerName(),64);b.writeUtf(event.weaponId(),192);b.writeUtf(event.weaponName(),128);b.writeEnum(event.kind());b.writeVarLong(event.serverTick());b.writeFloat(event.attackerHealth());b.writeFloat(event.attackerMaxHealth());b.writeVarInt(event.attackerLevel());b.writeVarLong(event.weaponKills());
    }
    public static void observe(ServerPlayer victim,DeathObservationEvent event){if(victim.getUUID().equals(event.victimId())&&channel!=null&&channel.isRemotePresent(victim.connection.connection))channel.send(PacketDistributor.PLAYER.with(()->victim),event);}
}
