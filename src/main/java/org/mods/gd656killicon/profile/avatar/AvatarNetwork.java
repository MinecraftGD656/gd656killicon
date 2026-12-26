package org.mods.gd656killicon.profile.avatar;

import com.google.gson.Gson;
import java.util.*;
import net.minecraft.network.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;
import static org.mods.gd656killicon.profile.avatar.AvatarStore.*;

/** Optional metadata-only channel, independent of the existing profile v2 wire format. */
public final class AvatarNetwork {
    private static SimpleChannel channel;
    private static final Gson JSON=new Gson();
    public static final UUID NONE=new UUID(0,0);
    public record Query(List<UUID> ids,boolean self,int page) {
        public Query(FriendlyByteBuf b){this(readIds(b),b.readBoolean(),b.readInt());}
        public void write(FriendlyByteBuf b){b.writeVarInt(ids.size());ids.forEach(b::writeUUID);b.writeBoolean(self);b.writeInt(page);}
    }
    public record Action(int request,int kind,UUID target,UUID pending,long revision,String value,String reason) {
        public Action(FriendlyByteBuf b){this(b.readInt(),b.readVarInt(),b.readUUID(),b.readUUID(),b.readLong(),b.readUtf(2048),b.readUtf(160));}
        public void write(FriendlyByteBuf b){b.writeInt(request);b.writeVarInt(kind);b.writeUUID(target);b.writeUUID(pending);b.writeLong(revision);b.writeUtf(value,2048);b.writeUtf(reason,160);}
    }
    public record Result(int request,String message,Entry self,boolean moderator,List<Ref> refs,List<Entry> reviews,int page,int pages) {
        public Result(FriendlyByteBuf b){this(b.readInt(),b.readUtf(256),b.readBoolean()?JSON.fromJson(b.readUtf(16384),Entry.class):null,b.readBoolean(),readRefs(b),readEntries(b),b.readInt(),b.readInt());}
        public void write(FriendlyByteBuf b){b.writeInt(request);b.writeUtf(message,256);b.writeBoolean(self!=null);if(self!=null)b.writeUtf(JSON.toJson(self),16384);b.writeBoolean(moderator);b.writeVarInt(refs.size());for(var ref:refs){b.writeUUID(ref.id());b.writeUtf(ref.url(),2048);b.writeUtf(ref.hash(),64);b.writeLong(ref.revision());}b.writeVarInt(reviews.size());for(var entry:reviews)b.writeUtf(JSON.toJson(entry),16384);b.writeInt(page);b.writeInt(pages);}
    }
    private static int count(FriendlyByteBuf b,int max){int n=b.readVarInt();if(n<0||n>max)throw new IllegalArgumentException("Avatar batch too large");return n;}
    private static List<UUID> readIds(FriendlyByteBuf b){var list=new ArrayList<UUID>();int n=count(b,32);for(int i=0;i<n;i++)list.add(b.readUUID());return List.copyOf(list);}
    private static List<Ref> readRefs(FriendlyByteBuf b){var list=new ArrayList<Ref>();int n=count(b,32);for(int i=0;i<n;i++)list.add(new Ref(b.readUUID(),b.readUtf(2048),b.readUtf(64),b.readLong()));return List.copyOf(list);}
    private static List<Entry> readEntries(FriendlyByteBuf b){var list=new ArrayList<Entry>();int n=count(b,6);for(int i=0;i<n;i++)list.add(JSON.fromJson(b.readUtf(16384),Entry.class));return List.copyOf(list);}
    private static boolean compatible(String v){return v.equals("1")||v.equals(NetworkRegistry.ABSENT)||v.equals(NetworkRegistry.ACCEPTVANILLA);}
    public static void register(){
        channel=NetworkRegistry.newSimpleChannel(ResourceLocation.fromNamespaceAndPath("gd656killicon","avatar"),()->"1",AvatarNetwork::compatible,AvatarNetwork::compatible);
        channel.messageBuilder(Query.class,0,NetworkDirection.PLAY_TO_SERVER).decoder(Query::new).encoder(Query::write).consumerMainThread((p,c)->{var player=c.get().getSender();if(player!=null)AvatarServer.query(player,p);c.get().setPacketHandled(true);}).add();
        channel.messageBuilder(Action.class,1,NetworkDirection.PLAY_TO_SERVER).decoder(Action::new).encoder(Action::write).consumerMainThread((p,c)->{var player=c.get().getSender();if(player!=null)AvatarServer.action(player,p);c.get().setPacketHandled(true);}).add();
        channel.messageBuilder(Result.class,2,NetworkDirection.PLAY_TO_CLIENT).decoder(Result::new).encoder(Result::write).consumerMainThread((p,c)->{DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->org.mods.gd656killicon.client.profile.AvatarClient.receive(p));c.get().setPacketHandled(true);}).add();
    }
    public static boolean supported(Connection c){return channel!=null&&channel.isRemotePresent(c);}
    public static void query(Query p){channel.sendToServer(p);}
    public static void action(Action p){channel.sendToServer(p);}
    public static void reply(ServerPlayer player,Result result){if(supported(player.connection.connection))channel.send(PacketDistributor.PLAYER.with(()->player),result);}
    private AvatarNetwork() {}
}
