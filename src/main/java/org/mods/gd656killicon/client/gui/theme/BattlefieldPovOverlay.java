package org.mods.gd656killicon.client.gui.theme;

import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import org.mods.gd656killicon.client.gui.scoreboard.ScoreboardMatchSource;
import org.mods.gd656killicon.client.gui.theme.compat.*;
import java.lang.reflect.Method;
import java.util.*;
import org.mods.gd656killicon.client.hud.*;
import org.mods.gd656killicon.client.hud.BattlefieldHudConfig.Module;
import static org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.*;
import static org.mods.gd656killicon.client.gui.theme.BattlefieldPovLayout.*;

/** Forge HUD adapter. Server snapshots, inventory selection and weapon mechanics keep their native owners. */
@Mod.EventBusSubscriber(modid="gd656killicon",value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class BattlefieldPovOverlay {
    private static final Set<String> VANILLA=Set.of("hotbar","player_health","armor_level","food_level","air_level","experience_bar","jump_bar","potion_icons");
    private static Data data;
    private static List<Member> squad=List.of();
    private static String squadName="";
    private static String leftTeamName="",rightTeamName="";
    private static int ticks;
    private static final boolean TACZ=ModList.get().isLoaded("tacz"),CONQUEST=ModList.get().isLoaded("gd656conquest"),XAERO=ModList.get().isLoaded("xaerominimap");
    private static Theme mapTheme;
    private static int mapWidth,mapHeight;
    private static boolean mapApplied;
    private static boolean mapRendered;
    private static boolean queue;
    private static boolean ridingVehicle;
    private static BattlefieldHudConfig.Setting mapSetting;
    private BattlefieldPovOverlay() {}
    private static final class Gun {static final TaczHudAccess ACCESS=new TaczHudAccess();}
    private static final class MapView {static XaeroLayoutAccess access;}

    public static boolean deploying(){return data!=null&&data.deploying();}
    public static boolean ownsObjectives(){return CONQUEST&&data!=null&&data.inMatch()&&visible();}
    public static boolean visible(){Minecraft mc=Minecraft.getInstance();return !BattlefieldAccessibility.classic()&&mc.player!=null&&mc.level!=null&&!mc.options.hideGui&&!MenuWorldOverlay.menuActive()&&(!mc.player.isSpectator()||CONQUEST&&ConquestState.deploying());}

    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event) {
        if(event.phase!=TickEvent.Phase.END)return;
        Minecraft mc=Minecraft.getInstance();
        if(mc.player==null||mc.level==null){data=null;queue=false;ridingVehicle=false;squad=List.of();squadName="";leftTeamName=rightTeamName="";if(mapApplied){MapView.access.close();MapView.access=null;mapApplied=false;mapTheme=null;}return;}
        ++ticks;
        BattlefieldHud.bind(mc.player.getUUID());
        BattlefieldHud.viewport(mc.getWindow().getGuiScaledWidth(),mc.getWindow().getGuiScaledHeight());
        if((!BattlefieldAccessibility.personalHud()||BattlefieldAccessibility.classic())&&mapApplied){MapView.access.close();MapView.access=null;mapApplied=false;mapTheme=null;}
        if(BattlefieldAccessibility.classic()){data=null;queue=false;return;}
        ridingVehicle=serverVehicle(mc.player.getRootVehicle());
        queue=CONQUEST&&ConquestState.queue();
        BattlefieldCombatTheme.synchronize();
        BattlefieldHudSprites.prepareSymbols();
        List<Slot> slots=new ArrayList<>();
        for(int i=0;i<9;i++){ItemStack s=mc.player.getInventory().getItem(i);if(TACZ)BattlefieldHudSprites.prepare(TaczHudAccess.sideView(s));slots.add(new Slot(i,s.getHoverName().getString(),s.getCount(),s.isEmpty(),mc.player.getInventory().selected==i,TACZ?TaczHudAccess.slotAmmo(mc.player,s):""));}
        Weapon weapon=null;
        if(TACZ) {
            var gun=Gun.ACCESS.read(mc.player).orElse(null);
            if(gun!=null)weapon=new Weapon(gun.name(),Integer.toString(gun.loaded()),gun.infiniteReserve()?"∞":Integer.toString(gun.reserve()),gun.fireMode().name(),gun.overheated());
        }
        if(CONQUEST&&ticks%5==0) {
            var state=SquadRosterAccess.read(mc);squadName=state.squadLabel();
            squad=state.members().stream().map(v->new Member(org.mods.gd656killicon.client.profile.ProfileClient.label(v.playerId(),v.name()),v.classKey(),v.health(),v.maxHealth(),mc.player.getUUID().equals(v.playerId()),v.alive())).toList();
        }
        var team=mc.player.getTeam();Match match=ScoreboardMatchSource.read(team==null?"":team.getName());
        leftTeamName=team instanceof net.minecraft.world.scores.PlayerTeam actual?actual.getDisplayName().getString():team==null?"":team.getName();rightTeamName=CONQUEST?ConquestState.oppositeTeamName():"";
        data=new Data(org.mods.gd656killicon.client.profile.ProfileClient.label(mc.player.getUUID(),mc.player.getScoreboardName()),mc.player.getHealth(),mc.player.getMaxHealth(),mc.player.getFoodData().getFoodLevel(),mc.player.getArmorValue(),
            List.copyOf(slots),weapon,match,!match.mode().equals("—")&&(!CONQUEST||ConquestState.hudEnabled()||ConquestState.deploying()),CONQUEST?ConquestState.focus():"",squad,squadName,
            CONQUEST&&ConquestState.deploying(),CONQUEST?ConquestState.seconds():-1);
    }
    /** Only vehicle mod roots own the conflicting inventory area; ordinary MC mounts keep it. */
    private static boolean serverVehicle(net.minecraft.world.entity.Entity root){
        if(root==Minecraft.getInstance().player)return false;
        for(Class<?> type=root.getClass();type!=null;type=type.getSuperclass()){
            String name=type.getName();
            if(name.equals("org.ywzj.vehicle.entity.vehicle.AbstractVehicle")||name.equals("com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity"))return true;
        }
        return false;
    }
    @SubscribeEvent public static void before(RenderGuiOverlayEvent.Pre event) {
        var id=event.getOverlay().id();
        if(MenuWorldOverlay.menuActive()&&id.getNamespace().equals("xaerominimap")){event.setCanceled(true);return;}
        if(!visible()||data==null)return;
        if(BattlefieldAccessibility.personalHud()&&id.getNamespace().equals("minecraft")&&VANILLA.contains(id.getPath()))event.setCanceled(true);
        if(data.deploying()&&id.getNamespace().equals("minecraft")&&id.getPath().equals("record_overlay"))event.setCanceled(true);
        if(TACZ&&BattlefieldAccessibility.personalHud())TaczHudAccess.cancelOriginal(event,data.weapon()!=null,true);
        if(BattlefieldAccessibility.personalHud()&&id.getNamespace().equals("xaerominimap")&&id.getPath().equals("xaero")) {
            if(data.deploying()||org.mods.gd656killicon.client.downed.DownedClient.active()&&BattlefieldUiTheme.current()!=Theme.BF6){event.setCanceled(true);return;}
            placeMap();
        }
    }
    @SubscribeEvent public static void beginFrame(RenderGuiEvent.Pre event){mapRendered=false;}
    public static void mapDrawn(){mapRendered=true;}
    /** Called after Xaero finishes building its texture, before its common final-screen composite. */
    public static void tiltNativeMap(GuiGraphics g){
        if(BattlefieldUiTheme.current()!=Theme.BF2042||!visible()||MapView.access==null)return;
        var bounds=MapView.access.actualBounds(Minecraft.getInstance().getWindow().getGuiScale());
        if(bounds!=null)BattlefieldHud.applyTilt(g,BattlefieldHudTilt.BF2042_SHEAR,bounds.x()+bounds.width()/2);
    }
    private static void placeMap() {
        if(!XAERO)return;
        Minecraft mc=Minecraft.getInstance();int w=mc.getWindow().getGuiScaledWidth(),h=mc.getWindow().getGuiScaledHeight();Theme theme=BattlefieldUiTheme.current();
        var setting=BattlefieldHud.setting(theme,Module.MINIMAP);
        if(mapApplied&&mapTheme==theme&&mapWidth==w&&mapHeight==h&&setting.equals(mapSetting))return;
        if(MapView.access==null)MapView.access=new XaeroLayoutAccess();
        var viewport=BattlefieldHud.viewport(w,h);float scale=viewport.scale();
        Rect r=BattlefieldHud.transform(theme,Module.MINIMAP).rect();
        int size=Math.max(55,Math.min(250,Math.round(r.w()*scale)));
        float x=Math.max(22*scale,Math.min(w-22*scale-size,viewport.screenX(r.x())));
        float rise=Math.abs(BattlefieldHudTilt.shear(theme,Module.MINIMAP))*size/2;
        float y=Math.max(22*scale+rise,Math.min(h-22*scale-size-rise,viewport.screenY(r.y())));
        MapView.access.apply(size,theme==Theme.BF1,Math.round(x)-9,Math.round(h-y-size)-9,setting.backgroundOpacity(),setting.contentOpacity());
        mapTheme=theme;mapWidth=w;mapHeight=h;mapSetting=setting;mapApplied=true;
    }
    @SubscribeEvent public static void render(RenderGuiEvent.Post event) {
        if(!visible()||data==null||data.deploying())return;
        Minecraft mc=Minecraft.getInstance();GuiGraphics g=event.getGuiGraphics();
        var viewport=BattlefieldHud.viewport(g.guiWidth(),g.guiHeight());float scale=viewport.scale(),ox=viewport.offsetX(),oy=viewport.offsetY();
        g.pose().pushPose();g.pose().translate(ox,oy,0);g.pose().scale(scale,scale,1);
        var canvas=new GameCanvas(g,BattlefieldUiTheme.current());
        BattlefieldPovLayout.render(canvas,BattlefieldUiTheme.current(),data);
        // MainCamera.setup has already interpolated this render's yaw using partialTick.
        // Read it here so heading motion follows rendering rather than the 20 Hz HUD snapshot.
        float cameraYaw=mc.gameRenderer.getMainCamera().getYRot();
        if(BattlefieldAccessibility.personalHud()&&(!org.mods.gd656killicon.client.downed.DownedClient.active()||BattlefieldUiTheme.current()==Theme.BF6)
            &&(BattlefieldUiTheme.current()==Theme.BF6||!BattlefieldCountdownOverlay.opening()))
            BattlefieldCompassLayout.render(canvas.module(BattlefieldUiTheme.current(),Module.COMPASS),BattlefieldUiTheme.current(),BattlefieldCompassLayout.heading(cameraYaw));
        if(data.inMatch()&&canvas.mapVisible()&&MapView.access.sameDimension(mc.level.dimension())){
            var theme=BattlefieldUiTheme.current();var map=canvas.mapBounds(theme);var entity=mc.getCameraEntity();
            var pos=(entity==null?mc.player:entity).getPosition(event.getPartialTick());
            float camera=mc.gameRenderer.getMainCamera().getYRot();boolean locked=MapView.access.northLocked();
            var markers=BattlefieldMinimapLayout.markers(theme,map,BattlefieldMinimapSource.objectives(),data.match(),pos.x,pos.z,
                MapView.access.pixelsPerBlock(mc.getWindow().getGuiScale())/scale,camera,locked);
            BattlefieldMinimapLayout.render((BattlefieldDeploymentLayout.Canvas)canvas.module(theme,Module.MINIMAP),theme,map,markers,camera,locked,net.minecraft.Util.getMillis()/1000.0);
        }
        g.pose().popPose();
    }
    public static class GameCanvas implements BattlefieldDeploymentLayout.Canvas {
        protected final GuiGraphics g;protected final Theme theme;
        private final boolean precise;
        public GameCanvas(GuiGraphics g,Theme theme){this(g,theme,false);}
        public GameCanvas(GuiGraphics g,Theme theme,boolean precise){this.g=g;this.theme=theme;this.precise=precise;}
        public void beginSkew(float shear,float pivotX){g.pose().pushPose();BattlefieldHud.applyTilt(g,shear,pivotX);}
        public void endSkew(){g.pose().popPose();}
        public BattlefieldPovLayout.Canvas module(Theme value,Module module){
            boolean lower=module==Module.STATUS||module==Module.HEALTH||module==Module.SQUAD||module==Module.MINIMAP;
            var target=lower&&!precise?new GameCanvas(g,value,true):this;
            return new BattlefieldHudCanvas(target,value,module,BattlefieldHud.setting(value,module),module==Module.MINIMAP?null:BattlefieldHud.transform(value,module));
        }
        public boolean matchVisible(){return !queue&&(theme!=Theme.BF2042||!org.mods.gd656killicon.client.downed.DownedClient.active())&&(theme!=Theme.BF1||!BattlefieldCountdownOverlay.opening());}
        public boolean focusVisible(){return !BattlefieldCountdownOverlay.opening()&&!org.mods.gd656killicon.client.downed.DownedClient.active();}
        public boolean squadVisible(){return BattlefieldAccessibility.personalHud()&&!org.mods.gd656killicon.client.downed.DownedClient.active();}
        public boolean statusVisible(){return BattlefieldAccessibility.personalHud()&&!org.mods.gd656killicon.client.downed.DownedClient.active();}
        public boolean inventoryVisible(){return !ridingVehicle;}
        public String teamName(boolean friendly){return friendly?leftTeamName:rightTeamName;}
        public void hairline(Rect r,int color){BattlefieldRectStroke.hairline(g,r.x(),r.y(),r.w(),r.h(),color);}
        public void stroke(Rect r,int color,float screenPx){BattlefieldRectStroke.stroke(g,r.x(),r.y(),r.w(),r.h(),color,screenPx);}
        public float bleedX(){float scale=Math.min(g.guiWidth()/1920f,g.guiHeight()/1080f);return scale<=0?0:Math.max(0,(g.guiWidth()-1920*scale)/2/scale);}
        public float weaponUpperOffset(){return BattlefieldHud.weaponUpperOffset(theme);}
        public void rect(float x,float y,float w,float h,int color){
            quad(x+w,y,x,y,x,y+h,x+w,y+h,color);
        }
        public void quad(float ax,float ay,float bx,float by,float cx,float cy,float dx,float dy,int color){
            var v=g.bufferSource().getBuffer(net.minecraft.client.renderer.RenderType.gui());var m=g.pose().last().pose();
            int r=color>>16&255,green=color>>8&255,b=color&255,a=color>>>24;
            v.vertex(m,ax,ay,0).color(r,green,b,a).endVertex();v.vertex(m,bx,by,0).color(r,green,b,a).endVertex();v.vertex(m,cx,cy,0).color(r,green,b,a).endVertex();v.vertex(m,dx,dy,0).color(r,green,b,a).endVertex();
        }
        public void line(float x,float y,float x2,float y2,float thickness,int color){
            float dx=x2-x,dy=y2-y;
            float pixel=g.guiWidth()/((float)Minecraft.getInstance().getWindow().getWidth()*(float)Math.hypot(g.pose().last().pose().m00(),g.pose().last().pose().m01()));
            if(precise){
                thickness=Math.max(pixel,thickness);var m=g.pose().last().pose();
                if(Math.abs(m.m01())<.0001f&&Math.abs(m.m10())<.0001f&&(dx==0||dy==0)){
                    float guiPixel=(float)Minecraft.getInstance().getWindow().getWidth()/g.guiWidth();int n=Math.max(1,Math.round(thickness/pixel));thickness=n*pixel;float half=(n&1)*.5f;
                    if(dy==0){float py=(m.m11()*y+m.m31())*guiPixel;y=(Math.round(py-half)+half-guiPixel*m.m31())/(guiPixel*m.m11());y2=y;}
                    else{float px=(m.m00()*x+m.m30())*guiPixel;x=(Math.round(px-half)+half-guiPixel*m.m30())/(guiPixel*m.m00());x2=x;}
                }
            }
            g.pose().pushPose();g.pose().translate(x,y,0);g.pose().mulPose(com.mojang.math.Axis.ZP.rotation((float)Math.atan2(dy,dx)));
            rect(0,-thickness/2,(float)Math.hypot(dx,dy),Math.max(pixel,thickness),color);g.pose().popPose();
        }
        public float textWidth(String value,Face face,float size){return precise?BattlefieldTextRenderer.preciseWidth(g,theme,face,size,value):BattlefieldTextRenderer.width(g,theme,face,size,value);}
        public void text(String value,Face face,float size,float x,float y,int color,Align align){
            if(precise)BattlefieldTextRenderer.drawPrecise(g,theme,face,size,value,x,y,color,align);else BattlefieldTextRenderer.draw(g,theme,face,size,value,x,y,color,align);
        }
        public void shadowText(String value,Face face,float size,float x,float y,int color,Align align){
            if(precise)BattlefieldTextRenderer.shadowPrecise(g,theme,face,size,value,x,y,color,align);
            else{ text(value,face,size,x+1,y+1,(color&0xff000000)|0x091418,align);text(value,face,size,x,y,color,align); }
        }
        public void fitted(String value,Face face,float size,Rect box,int color,Align align){
            var fit=BattlefieldTextFit.fit(value,size,box.w(),(text,pixels)->textWidth(text,face,pixels));
            value=fit.value();float actual=fit.size();
            float x=align==Align.CENTER?box.x()+box.w()/2:align==Align.RIGHT?box.x()+box.w():box.x();
            float y=box.y()+(box.h()-(precise?BattlefieldTextRenderer.preciseHeight(g,theme,face,actual,value):BattlefieldTextRenderer.height(g,theme,face,actual,value)))/2;
            text(value,face,actual,x,y,color,align);
        }
        public void sprite(String name,Rect box,int color){
            boolean role=name.contains("class_");
            boolean custom=role||name.startsWith("honor_frame_")||name.startsWith("marker_")||name.startsWith("material_")||Set.of("health","armor","food","keycap").contains(name);
            int w=custom?(name.startsWith("marker_")||name.startsWith("material_")?256:128):name.equals("bf6_conquest")?344:name.equals("bf6_pax")?152:152;
            int h=custom?(name.startsWith("marker_")||name.startsWith("material_")?256:128):name.equals("bf6_conquest")?344:name.equals("bf6_pax")?136:144;
            var texture=ResourceLocation.fromNamespaceAndPath("gd656killicon","textures/"+(custom?"deployment/":"scoreboard/")+name+".png");
            if(precise){boolean trim=role||Set.of("health","armor","food","keycap").contains(name);var region=trim?BattlefieldHudSprites.region(texture,BattlefieldHudSpriteRegion.FULL):BattlefieldHudSpriteRegion.FULL;BattlefieldHudSprites.draw(g,texture,trim?region.fit(box):box,region,color);return;}
            g.flush();Minecraft.getInstance().getTextureManager().getTexture(texture).setFilter(true,false);
            com.mojang.blaze3d.systems.RenderSystem.enableBlend();
            com.mojang.blaze3d.systems.RenderSystem.setShaderColor(((color>>16)&255)/255f,((color>>8)&255)/255f,(color&255)/255f,((color>>>24)&255)/255f);
            g.blit(texture,Math.round(box.x()),Math.round(box.y()),Math.round(box.w()),Math.round(box.h()),0,0,w,h,w,h);
            com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1,1,1,1);
        }
        public void preview(Rect box){rect(box.x(),box.y(),box.w(),box.h(),0xee0c1921);}
        public boolean mapVisible(){return BattlefieldAccessibility.personalHud()&&XAERO&&mapRendered&&MapView.access!=null&&MapView.access.visible();}
        public Rect mapBounds(Theme value){
            if(!mapVisible())return BattlefieldPovLayout.map(value);
            var bounds=MapView.access.actualBounds(Minecraft.getInstance().getWindow().getGuiScale());
            if(bounds==null)return BattlefieldPovLayout.map(value);
            var viewport=BattlefieldHudViewport.of(g.guiWidth(),g.guiHeight());
            return new Rect(viewport.x(bounds.x()),viewport.y(bounds.y()),bounds.width()/viewport.scale(),bounds.height()/viewport.scale());
        }
        public void glowText(String value,Face face,float size,float x,float y,int color,Align align){if(precise)BattlefieldTextRenderer.glowPrecise(g,theme,face,size,value,x,y,color,align);else BattlefieldTextRenderer.glow(g,theme,face,size,value,x,y,color,align);}
        public void veil(Rect r,int tint,float feather){BattlefieldHudMaterial.feathered(g,r,tint,feather);}
        public void material(Rect r,int tint){if((tint>>>24)==0)return;BattlefieldHudMaterial.draw(g,r,tint);sprite("material_"+theme.name().toLowerCase(java.util.Locale.ROOT),r,(Math.min(37,tint>>>24)<<24)|0xffffff);}
        public void item(int slot,Rect r,int tint){
            var player=Minecraft.getInstance().player;if(player==null)return;
            var stack=player.getInventory().getItem(slot);
            itemStack(stack,r,tint);
            if(stack.isEmpty())return;
            // 原版物品冷却遮罩（GuiGraphics.renderItemDecorations）：0x7FFFFFFF 半透明白，高度按剩余比例从下往上收缩至消失。
            float cooldown=player.getCooldowns().getCooldownPercent(stack.getItem(),Minecraft.getInstance().getFrameTime());
            if(cooldown<=0f)return;
            int x=Math.round(r.x()),y=Math.round(r.y()),w=Math.round(r.w()),h=Math.round(r.h());
            int top=y+(int)Math.floor(h*(1f-cooldown)),bottom=top+(int)Math.ceil(h*cooldown);
            if(bottom>top)g.fill(x,top,x+w,bottom,0x7FFFFFFF);
        }
        public void itemStack(ItemStack stack,Rect r,int tint){
            if(stack.isEmpty())return;
            var side=TACZ?TaczHudAccess.sideView(stack):null;
            if(side!=null&&precise){var region=BattlefieldHudSprites.region(side,BattlefieldHudSpriteRegion.GUN);BattlefieldHudSprites.draw(g,side,region.fit(r),region,tint);return;}
            if(side!=null){Minecraft.getInstance().getTextureManager().getTexture(side).setFilter(true,false);float w=Math.min(r.w(),r.h()*3),h=w/3;
                com.mojang.blaze3d.systems.RenderSystem.enableBlend();com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();
                com.mojang.blaze3d.systems.RenderSystem.setShaderColor(((tint>>16)&255)/255f,((tint>>8)&255)/255f,(tint&255)/255f,(tint>>>24)/255f);
                g.blit(side,Math.round(r.x()+(r.w()-w)/2),Math.round(r.y()+(r.h()-h)/2),Math.round(w),Math.round(h),0,0,39,13,39,13);
                com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1,1,1,1);return;
            }
            if((tint>>>24)==0)return;float s=Math.min(r.w(),r.h())/16f;
            boolean faded=(tint>>>24)<255;
            if(faded){g.flush();com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1,1,1,(tint>>>24)/255f);}
            g.pose().pushPose();g.pose().translate(r.x()+(r.w()-16*s)/2,r.y()+(r.h()-16*s)/2,0);g.pose().scale(s,s,1);g.renderItem(stack,0,0);g.pose().popPose();
            if(faded){g.flush();com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1,1,1,1);}
        }
    }
    private static final class ConquestState {
        private static final Method FOCUS=find("hud.ClientHudDebugState","getCaptureFocus"),OPPOSITE_NAME=find("room.ClientRoomTeamMirror","getOppositeTeamDisplayNameForSelf"),SCORE_METHOD=find("hud.ClientHudDebugState","getScoreMethod"),DEPLOY=find("room.ClientDeathFlowState","shouldRenderDeployBoundaries"),TICKS=find("room.ClientDeathFlowState","currentDeployCountdownRemainingTicks"),ENABLED=find("config.ClientScreenHudConfig","isScreenHudEnabled");
        private static Method find(String type,String name){try{return Class.forName("org.mods.gd656conquest.client."+type).getMethod(name);}catch(ReflectiveOperationException e){throw new IllegalStateException("Conquest HUD API: "+type+"."+name,e);}}
        private static Object call(Method method){try{return method.invoke(null);}catch(ReflectiveOperationException e){throw new IllegalStateException("Conquest HUD state could not be read",e);}}
        static String focus(){String value=(String)call(FOCUS);return value==null||value.equals("-")?"":value.split(",",2)[0];}
        static boolean deploying(){return (Boolean)call(DEPLOY);}
        static int seconds(){int value=(Integer)call(TICKS);return value<0?-1:(value+19)/20;}
        static boolean hudEnabled(){return (Boolean)call(ENABLED);}
        static boolean queue(){return "QUEUE".equals(call(SCORE_METHOD));}
        static String oppositeTeamName(){return (String)call(OPPOSITE_NAME);}
    }
}
