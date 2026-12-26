package org.mods.gd656killicon.client.hud;

import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import static org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.Theme;
import static org.mods.gd656killicon.client.gui.theme.BattlefieldPovLayout.Rect;
import static org.mods.gd656killicon.client.hud.BattlefieldHudConfig.*;
import org.mods.gd656killicon.client.hud.BattlefieldHudConfig.Module;

/** Render getters read memory only. Player binding happens on the client tick or opening the editor. */
public final class BattlefieldHud {
    private static UUID player;
    private static BattlefieldHudStore store;
    private static BattlefieldHudConfig saved=new BattlefieldHudConfig(),draft;
    private static String error="";
    private static long revision;
    private static BattlefieldHudViewport viewport=BattlefieldHudViewport.REFERENCE;
    private record Cached(long revision,Rect base,Transform transform){}
    private static final Cached[][] transforms=new Cached[Theme.values().length][Module.values().length];
    private BattlefieldHud(){}
    public static void bind(UUID id){
        if(id.equals(player))return;player=id;draft=null;
        store=new BattlefieldHudStore(Minecraft.getInstance().gameDirectory.toPath().resolve("config/gd656killicon/hud"),id);
        try{saved=store.read();error="";}
        catch(IOException e){saved=new BattlefieldHudConfig();error=e.getMessage();LogUtils.getLogger().warn("Could not load local HUD layout",e);}
        saved.viewport(viewport);
        revision++;
    }
    public static void bindCurrent(){var mc=Minecraft.getInstance();bind(mc.player==null?(player==null?mc.getUser().getProfileId():player):mc.player.getUUID());}
    public static Setting setting(Theme theme,Module module){return (draft==null?saved:draft).get(theme,module);}
    public static Rect bounds(Theme theme,Module module){return (draft==null?saved:draft).layoutBounds(theme,module);}
    public static Transform transform(Theme theme,Module module,Rect base){
        Cached cached=transforms[theme.ordinal()][module.ordinal()];
        if(cached==null||cached.revision()!=revision||!cached.base().equals(base)){
            var config=draft==null?saved:draft;
            Transform value=base.equals(BattlefieldHudConfig.bounds(theme,module))?config.transform(theme,module):BattlefieldHudTilt.clamp(theme,module,config.transformInViewport(setting(theme,module),base,BattlefieldHudConfig.inset(module)),viewport.bounds());
            cached=new Cached(revision,base,value);transforms[theme.ordinal()][module.ordinal()]=cached;
        }
        return cached.transform();
    }
    public static Transform transform(Theme theme,Module module){return transform(theme,module,BattlefieldHudConfig.bounds(theme,module));}
    public static long revision(){return revision;}
    public static float weaponUpperOffset(Theme theme){return (draft==null?saved:draft).weaponUpperOffset(theme);}
    public static Setting move(Theme theme,Module module,float x,float y,boolean snap){return (draft==null?saved:draft).move(theme,module,x,y,snap);}
    public static BattlefieldHudViewport viewport(int width,int height){
        var value=BattlefieldHudViewport.of(width,height);
        if(!viewport.equals(value)){viewport=value;saved.viewport(value);if(draft!=null)draft.viewport(value);revision++;}
        return value;
    }
    public static String error(){return error;}
    public static void beginEdit(){
        bindCurrent();
        if(!error.isBlank())try{saved=store.read();error="";}catch(IOException e){error=e.getMessage();}
        saved.viewport(viewport);draft=saved.copy();revision++;
    }
    public static void set(Theme theme,Module module,Setting value){
        if(draft==null)throw new IllegalStateException("Open the HUD editor first");
        draft.set(theme,module,value);revision++;
    }
    public static void reset(Theme theme){draft.reset(theme);revision++;}
    public static void cancel(){draft=null;revision++;}
    public static void save()throws IOException{
        if(draft==null)return;
        if(!error.isBlank())throw new IOException(error+"；请先修复或移走该配置文件");
        store.save(draft);saved=draft;draft=null;revision++;
    }
    public static void begin(GuiGraphics g,Theme theme,Module module,Rect base){
        Transform t=transform(theme,module,base);g.pose().pushPose();applyTilt(g,BattlefieldHudTilt.shear(theme,module),t.rect().x()+t.rect().w()/2);g.pose().translate(t.rect().x(),t.rect().y(),0);g.pose().scale(t.scale(),t.scale(),1);g.pose().translate(-base.x(),-base.y(),0);
    }
    private static final org.joml.Matrix4f LEFT_TILT=new org.joml.Matrix4f().m01(BattlefieldHudTilt.BF2042_SHEAR);
    public static void applyTilt(GuiGraphics g,float slope,float pivotX){if(slope==0)return;g.pose().translate(pivotX,0,0);g.pose().mulPoseMatrix(LEFT_TILT);g.pose().translate(-pivotX,0,0);}
    public static void end(GuiGraphics g){g.pose().popPose();}
    public static int frame(Theme theme,Module module,int color){return setting(theme,module).frame(color);}
    public static int background(Theme theme,Module module,int color){return setting(theme,module).background(color);}
    public static int content(Theme theme,Module module,int color){return setting(theme,module).content(color);}
}
