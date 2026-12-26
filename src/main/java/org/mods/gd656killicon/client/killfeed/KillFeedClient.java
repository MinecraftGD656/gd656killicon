package org.mods.gd656killicon.client.killfeed;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import org.mods.gd656killicon.client.gui.theme.*;
import org.mods.gd656killicon.client.hud.*;
import org.mods.gd656killicon.client.profile.ProfileClient;
import org.mods.gd656killicon.common.feed.KillFeedEvent;
import static org.mods.gd656killicon.client.gui.theme.BattlefieldPovLayout.Rect;
import static org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.*;
import static org.mods.gd656killicon.client.hud.BattlefieldHudConfig.Module.KILL_FEED;

@Mod.EventBusSubscriber(modid="gd656killicon",value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class KillFeedClient {
    private static final KillFeedState STATE=new KillFeedState();
    private static Object connection,level;
    private static String room="";
    private KillFeedClient() {}
    public static void receive(KillFeedEvent event){STATE.accept(event,net.minecraft.Util.getMillis());}
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event){
        if(event.phase!=TickEvent.Phase.END)return;var mc=Minecraft.getInstance();String nextRoom=clientRoom();
        if(mc.getConnection()!=connection||mc.level!=level||!nextRoom.equals(room)){STATE.clear();DeathObservationClient.reset();connection=mc.getConnection();level=mc.level;room=nextRoom;}
    }
    private static String clientRoom(){
        if(!ModList.get().isLoaded("gd656conquest"))return "";
        return Room.id();
    }
    private static final class Room {
        private static java.lang.reflect.Method getter;
        static String id(){try{if(getter==null)getter=Class.forName("org.mods.gd656conquest.client.hud.ClientHudDebugState").getMethod("getRoomId");return String.valueOf(getter.invoke(null));}
            catch(ReflectiveOperationException e){throw new IllegalStateException("Cannot read Conquest room for kill feed",e);}}
    }
    @SubscribeEvent public static void render(RenderGuiEvent.Post event){
        if(!BattlefieldPovOverlay.visible())return;var list=STATE.visible(net.minecraft.Util.getMillis());if(list.isEmpty())return;
        var theme=BattlefieldUiTheme.current();GuiGraphics g=event.getGuiGraphics();long now=net.minecraft.Util.getMillis();
        List<KillFeedLayout.Row> rows=new ArrayList<>();
        for(var entry:list){var value=entry.event();String attacker=value.attackerId()==null?(value.attackerName().isEmpty()?KillFeedLayout.kindLabel(value.kind()):value.attackerName()):ProfileClient.label(value.attackerId(),value.attackerName());
            rows.add(new KillFeedLayout.Row(attacker,ProfileClient.label(value.victimId(),value.victimName()),value.weaponId(),weaponName(value),value.kind(),value.attackerRelation(),value.victimRelation(),now-entry.receivedAt()));}
        float scale=Math.min(g.guiWidth()/1920f,g.guiHeight()/1080f);g.pose().pushPose();g.pose().translate((g.guiWidth()-1920*scale)/2,(g.guiHeight()-1080*scale)/2,0);g.pose().scale(scale,scale,1);
        BattlefieldHud.begin(g,theme,KILL_FEED,KillFeedLayout.bounds(theme));KillFeedLayout.render(new GameCanvas(g,theme),theme,rows);BattlefieldHud.end(g);g.pose().popPose();
    }
    private static String weaponName(KillFeedEvent event){
        if(event.weaponId().startsWith("tacz:")&&ModList.get().isLoaded("tacz"))return Guns.name(event.weaponId().substring(5));
        return event.weaponId().startsWith("translate:")?Component.translatable(event.weaponId().substring(10)).getString():event.weaponName();
    }
    private static final class Guns {
        static String name(String id){var key=ResourceLocation.tryParse(id);return key==null?id:com.tacz.guns.api.TimelessAPI.getClientGunIndex(key).map(v->Component.translatable(v.getName()).getString()).orElse(id);}
        static ResourceLocation image(String id){var key=ResourceLocation.tryParse(id);return key==null?null:com.tacz.guns.api.TimelessAPI.getClientGunIndex(key).map(v->v.getDefaultDisplay().getHUDTexture()).orElse(null);}
    }
    private static final class GameCanvas extends BattlefieldPovOverlay.GameCanvas implements KillFeedLayout.Canvas {
        GameCanvas(GuiGraphics g,Theme theme){super(g,theme);}
        public int background(int color){return BattlefieldHud.background(theme,KILL_FEED,color);}
        public int frame(int color){return BattlefieldHud.frame(theme,KILL_FEED,color);}
        public int content(int color){return BattlefieldHud.content(theme,KILL_FEED,color);}
        public void weapon(String id,String fallback,Rect r,int color){
            var texture=id.startsWith("tacz:")&&ModList.get().isLoaded("tacz")?Guns.image(id.substring(5)):null;
            if(texture!=null)image(texture,r,3,color);else fitted(fallback.isEmpty()?"—":fallback,Face.TEXT,12,r,color,Align.CENTER);
        }
        public void killIcon(KillFeedEvent.Kind kind,Rect r,int color){
            String type=kind==KillFeedEvent.Kind.HEADSHOT?"headshot":kind==KillFeedEvent.Kind.EXPLOSION?"explosion":"default";
            image(ResourceLocation.fromNamespaceAndPath("gd656killicon","textures/killicon_"+(theme==Theme.BF1?"battlefield1":"battlefield6")+"_"+type+".png"),r,1,color);
        }
        private void image(ResourceLocation texture,Rect r,float ratio,int color){
            float w=Math.min(r.w(),r.h()*ratio),h=w/ratio;g.flush();Minecraft.getInstance().getTextureManager().getTexture(texture).setFilter(true,false);
            RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.setShaderColor((color>>16&255)/255f,(color>>8&255)/255f,(color&255)/255f,(color>>>24)/255f);
            g.blit(texture,Math.round(r.x()+(r.w()-w)/2),Math.round(r.y()+(r.h()-h)/2),Math.round(w),Math.round(h),0,0,1,1,1,1);g.flush();RenderSystem.setShaderColor(1,1,1,1);
        }
    }
}
