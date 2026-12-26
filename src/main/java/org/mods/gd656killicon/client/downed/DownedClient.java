package org.mods.gd656killicon.client.downed;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import org.mods.gd656killicon.client.gui.theme.*;
import org.mods.gd656killicon.client.hud.BattlefieldHud;
import org.mods.gd656killicon.client.profile.ProfileClient;
import static org.mods.gd656killicon.client.downed.DownedTimeline.*;
import static org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.*;
import static org.mods.gd656killicon.client.gui.theme.BattlefieldPovLayout.Rect;
import static org.mods.gd656killicon.client.hud.BattlefieldHudConfig.Module.DOWNED;

@Mod.EventBusSubscriber(modid="gd656killicon",value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class DownedClient {
    private static final DownedTimeline TIMELINE=new DownedTimeline();
    private static Object observedLevel;
    private static java.util.UUID observedPlayer;
    private record WeaponArt(ResourceLocation texture,net.minecraft.world.item.ItemStack item,float aspect) {}
    private static final java.util.Map<String,WeaponArt> weaponArt=new java.util.LinkedHashMap<>();
    public static void clearWeaponArt(){weaponArt.clear();}
    private static WeaponArt art(String id) {
        var cached=weaponArt.get(id);if(cached!=null)return cached;
        ResourceLocation texture=null;float aspect=3;var stack=net.minecraft.world.item.ItemStack.EMPTY;
        if(id.startsWith("tacz:")&&ModList.get().isLoaded("tacz")) {
            var key=ResourceLocation.tryParse(id.substring(5));
            if(key!=null)texture=com.tacz.guns.api.TimelessAPI.getClientGunIndex(key).map(v->v.getDefaultDisplay().getHUDTexture()).orElse(null);
        } else if(id.startsWith("item:")) {
            var key=ResourceLocation.tryParse(id.substring(5));
            var item=key==null?null:net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(key);
            if(item!=null)stack=new net.minecraft.world.item.ItemStack(item);
        } else if(id.startsWith("translate:")) {
            String description=id.substring(10);
            var item=net.minecraftforge.registries.ForgeRegistries.ITEMS.getValues().stream().filter(v->v.getDescriptionId().equals(description)).findFirst().orElse(null);
            if(item!=null)stack=new net.minecraft.world.item.ItemStack(item);
        }
        if(!stack.isEmpty()&&ModList.get().isLoaded("superbwarfare")){texture=Sbw.icon(stack);if(texture!=null)aspect=4;}
        var value=new WeaponArt(texture,stack,aspect);
        if(weaponArt.size()>=16)weaponArt.remove(weaponArt.keySet().iterator().next());weaponArt.put(id,value);return value;
    }
    private static final class Sbw {
        // The build dependency exposes icon; installed 0.8.9.2 Kotlin exposes getIcon().
        private static final java.lang.reflect.AccessibleObject ICON=iconAccessor();
        private static java.lang.reflect.AccessibleObject iconAccessor() {
            Class<?> type=com.atsuishio.superbwarfare.data.gun.DefaultGunData.class;
            try {return type.getMethod("getIcon");}
            catch(NoSuchMethodException oldVersion) {
                try {return type.getField("icon");}
                catch(NoSuchFieldException missing){throw new IllegalStateException("SBW weapon icon contract is unavailable",missing);}
            }
        }
        static ResourceLocation icon(net.minecraft.world.item.ItemStack item) {
            if(!(item.getItem() instanceof com.atsuishio.superbwarfare.item.gun.GunItem))return null;
            var data=com.atsuishio.superbwarfare.data.gun.GunData.from(item).getDefault();
            try {return (ResourceLocation)(ICON instanceof java.lang.reflect.Method method?method.invoke(data):((java.lang.reflect.Field)ICON).get(data));}
            catch(ReflectiveOperationException error){throw new IllegalStateException("Cannot read SBW firing weapon icon",error);}
        }
    }
    private DownedClient() {}
    public static void observe(Snapshot snapshot) {
        TIMELINE.observe(snapshot,System.nanoTime());var mc=Minecraft.getInstance();
        observedLevel=TIMELINE.active()?mc.level:null;observedPlayer=TIMELINE.active()&&mc.player!=null?mc.player.getUUID():null;
    }
    public static boolean active() {var mc=Minecraft.getInstance();return TIMELINE.active()&&mc.getConnection()!=null&&observedLevel==mc.level&&mc.player!=null&&mc.player.getUUID().equals(observedPlayer);}
    public static Frame frame() {return active()?TIMELINE.frame(System.nanoTime()):null;}
    public static boolean allowsScreen(net.minecraft.client.gui.screens.Screen screen){return screen==null||screen instanceof net.minecraft.client.gui.screens.ChatScreen;}
    public static boolean visible() {if(BattlefieldAccessibility.classic())return false;var mc=Minecraft.getInstance();return active()&&mc.player!=null&&mc.level!=null&&!mc.options.hideGui&&!MenuWorldOverlay.menuActive()&&allowsScreen(mc.screen);}
    @SubscribeEvent public static void disconnected(TickEvent.ClientTickEvent e) {if(e.phase==TickEvent.Phase.END&&(Minecraft.getInstance().level==null||Minecraft.getInstance().player==null)){TIMELINE.clear();clearWeaponArt();}}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void camera(ViewportEvent.ComputeCameraAngles e) {
        if(!visible())return;var f=frame();if(f==null||!f.state().rescuable())return;
        float size=switch(BattlefieldUiTheme.current()){case BF1->.16f;case BF2042->.23f;case BF6->.28f;};
        e.setRoll(e.getRoll()+(float)Math.sin(f.age()*2.7)*size*f.entrance());
    }
    @SubscribeEvent public static void render(RenderGuiEvent.Post e) {if(visible())render(e.getGuiGraphics());}
    public static void render(GuiGraphics g) {
        if(BattlefieldAccessibility.classic())return;
        var frame=frame();if(frame==null)return;var theme=BattlefieldUiTheme.current();
        float scale=Math.min(g.guiWidth()/1920f,g.guiHeight()/1080f);g.pose().pushPose();
        try {g.pose().translate((g.guiWidth()-1920*scale)/2,(g.guiHeight()-1080*scale)/2,0);g.pose().scale(scale,scale,1);
            BattlefieldHud.begin(g,theme,DOWNED,DownedLayout.bounds(theme));
            try {DownedLayout.render(new GameCanvas(g,theme),theme,frame);} finally {BattlefieldHud.end(g);}
        } finally {g.pose().popPose();}
    }
    public static String weaponName(String id,String fallback) {
        if(id.startsWith("tacz:")&&ModList.get().isLoaded("tacz")) {var key=ResourceLocation.tryParse(id.substring(5));if(key!=null)return com.tacz.guns.api.TimelessAPI.getClientGunIndex(key).map(v->Component.translatable(v.getName()).getString()).orElse(fallback);}
        return id.startsWith("translate:")?Component.translatable(id.substring(10)).getString():fallback;
    }
    private static final class GameCanvas extends BattlefieldPovOverlay.GameCanvas implements DownedLayout.Canvas {
        GameCanvas(GuiGraphics g,Theme theme) {super(g,theme);}
        public int background(int color) {return BattlefieldHud.background(theme,DOWNED,color);}
        public int frame(int color) {return BattlefieldHud.frame(theme,DOWNED,color);}
        public int content(int color) {return BattlefieldHud.content(theme,DOWNED,color);}
        public void avatar(java.util.UUID id,String name,Rect box,int color) {
            if(id==null)return;
            // ProfileClient owns the shared image cache and player-skin fallback.
            ProfileClient.avatar(g,ProfileClient.identity(id,name),box,color);
        }
        public void weapon(String id,String name,Rect box,int color) {
            if((color>>>24)==0)return;
            var art=art(id);ResourceLocation texture=art.texture();
            if(texture==null) {
                if(art.item().isEmpty())return;
                g.flush();RenderSystem.setShaderColor(1,1,1,(color>>>24)/255f);g.pose().pushPose();
                try {float scale=Math.min(box.w(),box.h())/16f;g.pose().translate(box.x()+(box.w()-16*scale)/2,box.y()+(box.h()-16*scale)/2,0);g.pose().scale(scale,scale,1);g.renderItem(art.item(),0,0);g.flush();}
                finally {g.pose().popPose();RenderSystem.setShaderColor(1,1,1,1);}return;
            }
            float w=Math.min(box.w(),box.h()*art.aspect()),h=w/art.aspect();g.flush();Minecraft.getInstance().getTextureManager().getTexture(texture).setFilter(true,false);
            RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.setShaderColor((color>>16&255)/255f,(color>>8&255)/255f,(color&255)/255f,(color>>>24)/255f);
            g.blit(texture,Math.round(box.x()+(box.w()-w)/2),Math.round(box.y()+(box.h()-h)/2),Math.round(w),Math.round(h),0,0,1,1,1,1);g.flush();RenderSystem.setShaderColor(1,1,1,1);
        }
    }
}
