package org.mods.gd656killicon.profile;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.Connection;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import static org.mods.gd656killicon.profile.BattlefieldProfile.*;

/** Optional additive channel: existing main v4 and Conquest protocol107 stay compatible. */
public final class ProfileNetwork {
    private static SimpleChannel channel;
    private ProfileNetwork() {}
    public record Query(List<UUID> ids,boolean career) {
        public Query(FriendlyByteBuf b){this(readIds(b),b.readBoolean());}
        public void write(FriendlyByteBuf b){b.writeVarInt(ids.size());ids.forEach(b::writeUUID);b.writeBoolean(career);}
    }
    public record Update(String name,byte[] avatar) {
        public Update(FriendlyByteBuf b){this(b.readUtf(MAX_NAME*2),b.readByteArray(MAX_AVATAR_BYTES));}
        public void write(FriendlyByteBuf b){b.writeUtf(name,MAX_NAME*2);b.writeByteArray(avatar);}
    }
    public record Response(List<Identity> identities,Career career,String error,boolean saved,boolean editResult,History history) {
        public Response(List<Identity> identities,Career career,String error,boolean saved){this(identities,career,error,saved,saved,null);}
        public Response(List<Identity> identities,Career career,String error,boolean saved,boolean editResult){this(identities,career,error,saved,editResult,null);}
        public Response(FriendlyByteBuf b){this(readIdentities(b),b.readBoolean()?readCareer(b):null,b.readUtf(256),b.readBoolean(),b.readBoolean(),readHistory(b));}
        public void write(FriendlyByteBuf b){
            b.writeVarInt(identities.size());for(var i:identities){b.writeUUID(i.id());b.writeUtf(i.accountName(),64);b.writeUtf(i.displayName(),MAX_NAME*2);b.writeByteArray(i.avatar());}
            b.writeBoolean(career!=null);if(career!=null)writeCareer(b,career);b.writeUtf(error,256);b.writeBoolean(saved);b.writeBoolean(editResult);
            b.writeBoolean(history!=null);if(history!=null)b.writeUtf(new com.google.gson.Gson().toJson(history),32768);
        }
    }
    private static History readHistory(FriendlyByteBuf b){return b.readBoolean()?new com.google.gson.Gson().fromJson(b.readUtf(32768),History.class):null;}
    private static int count(FriendlyByteBuf b){int count=b.readVarInt();if(count<0||count>32)throw new IllegalArgumentException("Profile batch exceeds 32 accounts");return count;}
    private static List<UUID> readIds(FriendlyByteBuf b){int count=count(b);var ids=new ArrayList<UUID>(count);for(int i=0;i<count;i++)ids.add(b.readUUID());return List.copyOf(ids);}
    private static List<Identity> readIdentities(FriendlyByteBuf b){int count=count(b);var ids=new ArrayList<Identity>(count);for(int i=0;i<count;i++)ids.add(new Identity(b.readUUID(),b.readUtf(64),b.readUtf(MAX_NAME*2),b.readByteArray(MAX_AVATAR_BYTES)));return List.copyOf(ids);}
    private static Career readCareer(FriendlyByteBuf b){return new Career(b.readInt(),b.readInt(),b.readInt(),b.readInt(),b.readInt(),b.readFloat(),b.readInt(),b.readInt(),b.readInt(),b.readInt(),b.readInt(),b.readInt(),b.readInt(),b.readInt(),b.readDouble());}
    private static void writeCareer(FriendlyByteBuf b,Career c){b.writeInt(c.level());b.writeInt(c.maxLevel());b.writeInt(c.totalXp());b.writeInt(c.levelXp());b.writeInt(c.nextLevelXp());b.writeFloat(c.score());b.writeInt(c.kills());b.writeInt(c.deaths());b.writeInt(c.assists());b.writeInt(c.revives());b.writeInt(c.matches());b.writeInt(c.wins());b.writeInt(c.losses());b.writeInt(c.draws());b.writeDouble(c.activeMinutes());}
    private static boolean compatible(String version){return version.equals("2")||version.equals(NetworkRegistry.ABSENT)||version.equals(NetworkRegistry.ACCEPTVANILLA);}
    public static void register(){
        org.mods.gd656killicon.profile.avatar.AvatarNetwork.register();
        channel=NetworkRegistry.newSimpleChannel(ResourceLocation.fromNamespaceAndPath("gd656killicon","profile"),()->"2",ProfileNetwork::compatible,ProfileNetwork::compatible);
        channel.messageBuilder(Query.class,0,NetworkDirection.PLAY_TO_SERVER).decoder(Query::new).encoder(Query::write).consumerMainThread((p,c)->{var sender=c.get().getSender();if(sender!=null)ProfileServer.query(sender,p);c.get().setPacketHandled(true);}).add();
        channel.messageBuilder(Update.class,1,NetworkDirection.PLAY_TO_SERVER).decoder(Update::new).encoder(Update::write).consumerMainThread((p,c)->{var sender=c.get().getSender();if(sender!=null)ProfileServer.update(sender,p);c.get().setPacketHandled(true);}).add();
        channel.messageBuilder(Response.class,2,NetworkDirection.PLAY_TO_CLIENT).decoder(Response::new).encoder(Response::write).consumerMainThread((p,c)->{
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT,()->()->org.mods.gd656killicon.client.profile.ProfileClient.receive(p));c.get().setPacketHandled(true);
        }).add();
    }
    public static boolean supported(Connection connection){return channel!=null&&channel.isRemotePresent(connection);}
    public static void query(Query request){channel.sendToServer(request);}
    public static void update(Update request){channel.sendToServer(request);}
    public static void reply(ServerPlayer player,Response response){if(supported(player.connection.connection))channel.send(PacketDistributor.PLAYER.with(()->player),response);}
}
