package org.mods.gd656killicon.client.profile;

import java.io.IOException;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.BiConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.network.Connection;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.mods.gd656killicon.profile.avatar.*;
import static org.mods.gd656killicon.profile.avatar.AvatarStore.*;

/** Lazy client-only image IO. Metadata and GPU state belong to the current connection. */
@Mod.EventBusSubscriber(modid="gd656killicon",value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class AvatarClient {
    private static final ThreadPoolExecutor WORK=new ThreadPoolExecutor(2,2,30,TimeUnit.SECONDS,new ArrayBlockingQueue<>(16),r->{var t=new Thread(r,"656-avatar");t.setDaemon(true);return t;},new ThreadPoolExecutor.AbortPolicy());
    private static final Map<UUID,Ref> refs=new LinkedHashMap<>(64,.75f,true);
    private static final Set<UUID> pending=new LinkedHashSet<>();
    private static final Map<String,ResourceLocation> textures=new LinkedHashMap<>(32,.75f,true);
    private static final Set<String> loading=new HashSet<>();
    private static final Map<String,Long> failures=new LinkedHashMap<>();
    private static AvatarDownloads downloads;
    private static Connection connection;
    private static Entry self;
    private static List<Entry> reviews=List.of();
    private static boolean moderator,selfWanted;
    private static int ticks,sequence,busy,requestedPage=-1,page=-1,pages;
    private static long generation,deadline;
    private static String message="";
    private AvatarClient() {}
    public static boolean supported(){var c=Minecraft.getInstance().getConnection();return c!=null&&AvatarNetwork.supported(c.getConnection());}
    public static Entry self(){return self;}
    public static boolean moderator(){return moderator;}
    public static boolean busy(){return busy!=0;}
    public static String message(){return message;}
    public static List<Entry> reviews(){return reviews;}
    public static int page(){return page;}
    public static int pages(){return pages;}
    public static void refresh(){selfWanted=true;}
    public static void review(int desired){requestedPage=Math.max(0,desired);selfWanted=true;}
    public static void act(int kind,Entry entry,String value,String reason){
        if(!supported()||busy()||entry==null)return;
        busy=sequence=sequence==Integer.MAX_VALUE?1:sequence+1;deadline=System.currentTimeMillis()+15000;message="正在保存审核状态";
        AvatarNetwork.action(new AvatarNetwork.Action(busy,kind,entry.id(),entry.pending()==null?AvatarNetwork.NONE:entry.pending().id(),entry.revision(),value,reason));
    }
    public static void receive(AvatarNetwork.Result result){
        moderator=result.moderator();if(result.self()!=null){self=result.self();put(self.ref());}
        result.refs().forEach(AvatarClient::put);
        if(result.page()>=0){reviews=result.reviews();page=result.page();pages=result.pages();}
        if(result.request()==busy&&busy!=0){busy=0;message=result.message();if(page>=0)review(page);}
        else if(result.request()==0&&!result.message().isEmpty())message=result.message();
    }
    private static void put(Ref ref){var old=refs.get(ref.id());if(old==null||old.revision()<=ref.revision())refs.put(ref.id(),ref);pending.remove(ref.id());while(refs.size()>256)refs.remove(refs.keySet().iterator().next());}
    private static AvatarDownloads downloads(){if(downloads==null){Path root=Minecraft.getInstance().gameDirectory.toPath();downloads=new AvatarDownloads(root.resolve("cache/gd656killicon/avatars"));}return downloads;}
    /** Completion always runs on the render thread and is discarded after a connection change. */
    public static void preview(String url,String hash,BiConsumer<AvatarDownloads.Image,String> done){
        long expected=generation;AvatarDownloads loader=downloads();
        try{WORK.execute(()->{
            AvatarDownloads.Image image=null;String error="";
            try{image=loader.load(url,hash);}catch(IOException|IllegalArgumentException e){error=e.getMessage()==null?"图床连接失败，请检查直链":e.getMessage();}
            var loaded=image;String issue=error;Minecraft.getInstance().execute(()->{if(generation==expected)done.accept(loaded,issue);});
        });}catch(RejectedExecutionException full){done.accept(null,"图片下载排队中，请稍后重试");}
    }
    public static ResourceLocation texture(UUID id){
        if(!supported())return null;Ref ref=refs.get(id);
        if(ref==null){if(pending.size()<256)pending.add(id);return null;}
        if(ref.hash().isEmpty())return null;
        ResourceLocation texture=textures.get(ref.hash());if(texture!=null)return texture;
        if(loading.contains(ref.hash())||System.currentTimeMillis()<failures.getOrDefault(ref.hash(),0L))return null;
        loading.add(ref.hash());preview(ref.url(),ref.hash(),(image,error)->{
            loading.remove(ref.hash());
            if(image!=null)try{
                var value=ProfileClient.texture(image.png(),"bf_external_avatar");var old=textures.put(ref.hash(),value);if(old!=null)Minecraft.getInstance().getTextureManager().release(old);
                while(textures.size()>256){var iterator=textures.entrySet().iterator();var entry=iterator.next();iterator.remove();Minecraft.getInstance().getTextureManager().release(entry.getValue());}
                failures.remove(ref.hash());return;
            }catch(IOException e){error=e.getMessage();}
            failures.put(ref.hash(),System.currentTimeMillis()+60000);while(failures.size()>256)failures.remove(failures.keySet().iterator().next());
        });return null;
    }
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event){
        if(event.phase!=TickEvent.Phase.END)return;var mc=Minecraft.getInstance();Connection next=mc.getConnection()==null?null:mc.getConnection().getConnection();
        if(next!=connection){
            generation++;WORK.getQueue().clear();textures.values().forEach(t->mc.getTextureManager().release(t));textures.clear();refs.clear();pending.clear();loading.clear();failures.clear();reviews=List.of();self=null;moderator=false;selfWanted=true;requestedPage=page=-1;pages=busy=0;message="";connection=next;
        }
        if(busy!=0&&System.currentTimeMillis()>deadline){busy=0;message="服务器应答超时，请刷新状态后重试";refresh();}
        if(mc.player==null||!supported()||++ticks%20!=0)return;
        var ids=pending.stream().limit(32).toList();pending.removeAll(ids);
        if(!ids.isEmpty()||selfWanted||requestedPage>=0){AvatarNetwork.query(new AvatarNetwork.Query(ids,selfWanted,requestedPage));selfWanted=false;requestedPage=-1;}
    }
}
