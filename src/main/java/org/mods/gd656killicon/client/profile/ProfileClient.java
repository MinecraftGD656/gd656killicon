package org.mods.gd656killicon.client.profile;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.network.Connection;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.mods.gd656killicon.client.gui.theme.*;
import org.mods.gd656killicon.profile.*;
import static org.mods.gd656killicon.profile.BattlefieldProfile.*;
import static org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.*;
import static org.mods.gd656killicon.client.gui.theme.BattlefieldPovLayout.Rect;

@Mod.EventBusSubscriber(modid="gd656killicon",value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class ProfileClient {
    private static final Map<UUID,Identity> identities=new LinkedHashMap<>(64,.75f,true);
    private static final Set<UUID> pending=new LinkedHashSet<>();
    private static final Map<UUID,ResourceLocation> textures=new HashMap<>();
    private static Connection connection;
    private static Career career;
    private static History history=History.empty();
    private static int ticks,lastXp=-1;
    private static long noticeUntil;
    private static int gained,previousLevel;
    private static final ProfileSyncState sync=new ProfileSyncState();
    private ProfileClient() {}
    public static boolean supported(){var mc=Minecraft.getInstance();return mc.getConnection()!=null&&ProfileNetwork.supported(mc.getConnection().getConnection());}
    public static Career career(){return career;}
    public static History history(){return history;}
    public static boolean loaded(){var mc=Minecraft.getInstance();return mc.player!=null&&identities.containsKey(mc.player.getUUID());}
    public static String error(){return sync.error();}
    public static boolean saving(){return sync.saving();}
    public static boolean canLeave(){return sync.canLeave();}
    public static void dismissEditError(){sync.dismissEditError();}
    public static int savedRevision(){return sync.savedRevision();}
    public static Identity self(){var mc=Minecraft.getInstance();if(mc.player==null)return null;return identities.getOrDefault(mc.player.getUUID(),new Identity(mc.player.getUUID(),mc.player.getScoreboardName(),"",new byte[0]));}
    public static String label(UUID id,String fallback){var value=identities.get(id);if(value==null&&id!=null)pending.add(id);return value==null?fallback:value.label();}
    public static Identity identity(UUID id,String fallback){var value=identities.get(id);if(value==null)pending.add(id);return value==null?new Identity(id,fallback,"",new byte[0]):value;}
    public static void refresh(){sync.refresh();var mc=Minecraft.getInstance();if(supported()&&mc.player!=null)ProfileNetwork.query(new ProfileNetwork.Query(List.of(mc.player.getUUID()),true));}
    public static void save(String name,byte[] avatar){if(!supported())return;sync.beginSave();ProfileNetwork.update(new ProfileNetwork.Update(name,avatar));}
    public static void receive(ProfileNetwork.Response response){
        if(response.history()!=null)history=response.history();
        for(var value:response.identities()){
            var old=identities.put(value.id(),value);
            pending.remove(value.id());
            if(old!=null&&!Arrays.equals(old.avatar(),value.avatar()))release(value.id());
            while(identities.size()>256){var iterator=identities.keySet().iterator();UUID first=iterator.next();iterator.remove();release(first);}
        }
        if(response.career()!=null){
            var next=response.career();
            if(career!=null&&next.totalXp()>career.totalXp()){
                gained=next.totalXp()-career.totalXp();previousLevel=career.level();noticeUntil=net.minecraft.Util.getMillis()+6500;
            }
            career=next;
        }
        sync.receive(response.editResult(),response.saved(),response.error());
    }
    private static void release(UUID id){var texture=textures.remove(id);if(texture!=null)Minecraft.getInstance().getTextureManager().release(texture);}
    private static void clear(){for(UUID id:List.copyOf(textures.keySet()))release(id);identities.clear();pending.clear();career=null;history=History.empty();sync.reset();lastXp=-1;noticeUntil=0;}
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event){
        if(event.phase!=TickEvent.Phase.END)return;var mc=Minecraft.getInstance();var next=mc.getConnection()==null?null:mc.getConnection().getConnection();
        if(next!=connection){clear();connection=next;}
        if(mc.player==null||!supported()||++ticks%20!=0)return;
        if(sync.canQuery()){
            if(!identities.containsKey(mc.player.getUUID()))pending.add(mc.player.getUUID());
            var missing=pending.stream().limit(32).toList();pending.removeAll(missing);
            boolean xpChanged=lastXp!=mc.player.totalExperience;lastXp=mc.player.totalExperience;
            if(!missing.isEmpty()||xpChanged)ProfileNetwork.query(new ProfileNetwork.Query(missing,xpChanged||career==null));
        }
    }
    public static ResourceLocation texture(byte[] avatar,String key)throws IOException {
        if(avatar.length<24)throw new IOException("头像 PNG 数据不完整");
        var header=java.nio.ByteBuffer.wrap(avatar);
        if(header.getLong()!=0x89504e470d0a1a0aL||header.getInt(16)!=64||header.getInt(20)!=64)throw new IOException("头像数据应为 64×64 PNG");
        var image=NativeImage.read(new ByteArrayInputStream(avatar));
        if(image.getWidth()!=64||image.getHeight()!=64){image.close();throw new IOException("头像数据应为 64×64");}
        var texture=new DynamicTexture(image);texture.setFilter(true,false);return Minecraft.getInstance().getTextureManager().register(key,texture);
    }
    public static void avatar(GuiGraphics g,Identity identity,Rect box){avatar(g,identity,box,0xffffffff);}
    public static void avatar(GuiGraphics g,Identity identity,Rect box,int tint){
        if(identity==null||(tint>>>24)==0)return;var mc=Minecraft.getInstance();boolean external=AvatarClient.supported();ResourceLocation texture=external?AvatarClient.texture(identity.id()):identity.avatar().length==0?null:textures.get(identity.id());
        if(!external&&texture==null&&identity.avatar().length>0){
            try{texture=texture(identity.avatar(),"bf_profile_"+identity.id());textures.put(identity.id(),texture);}
            catch(IOException e){LogUtils.getLogger().warn("Invalid profile image for {}",identity.id(),e);identities.put(identity.id(),new Identity(identity.id(),identity.accountName(),identity.displayName(),new byte[0]));}
        }
        prepareAvatar(g);
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor((tint>>16&255)/255f,(tint>>8&255)/255f,(tint&255)/255f,(tint>>>24)/255f);
        try {
            if(texture!=null)g.blit(texture,Math.round(box.x()),Math.round(box.y()),Math.round(box.w()),Math.round(box.h()),0,0,64,64,64,64);
            else {
                var info=mc.getConnection()==null?null:mc.getConnection().getPlayerInfo(identity.id());
                var skin=info==null?DefaultPlayerSkin.getDefaultSkin(identity.id()):info.getSkinLocation();
                PlayerFaceRenderer.draw(g,skin,Math.round(box.x()),Math.round(box.y()),Math.round(box.w()));
            }
            g.flush();
        } finally {com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1,1,1,1);}
    }
    private static void prepareAvatar(GuiGraphics g){g.flush();com.mojang.blaze3d.systems.RenderSystem.enableBlend();com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1,1,1,1);}
    public static void drawTexture(GuiGraphics g,ResourceLocation texture,Rect box){prepareAvatar(g);g.blit(texture,Math.round(box.x()),Math.round(box.y()),Math.round(box.w()),Math.round(box.h()),0,0,64,64,64,64);}
    @SubscribeEvent public static void notice(RenderGuiEvent.Post event){
        var mc=Minecraft.getInstance();if(career==null||mc.player==null||mc.options.hideGui||mc.screen!=null||net.minecraft.Util.getMillis()>=noticeUntil)return;
        var g=event.getGuiGraphics();float scale=Math.min(g.guiWidth()/1920f,g.guiHeight()/1080f);
        g.pose().pushPose();g.pose().translate((g.guiWidth()-1920*scale)/2,(g.guiHeight()-1080*scale)/2,0);g.pose().scale(scale,scale,1);
        var c=new BattlefieldPovOverlay.GameCanvas(g,BattlefieldUiTheme.current());
        c.rect(1410,145,470,112,0xe30c171d);ProfileLayout.rank(c,career.level(),new Rect(1427,159,65,80));
        c.text(career.level()>previousLevel?"军衔晋升":"对局经验",Face.HEADING,21,1510,163,0xffe6e6d8,Align.LEFT);
        c.text("+"+gained+" XP",Face.NUMBER,27,1510,197,0xffe6e6d8,Align.LEFT);
        c.text(BattlefieldProfile.rank(career.level())+"  "+career.level(),Face.TEXT,17,1860,211,0xffe6e6d8,Align.RIGHT);
        g.pose().popPose();
    }
}
