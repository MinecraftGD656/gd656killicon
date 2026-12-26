package org.mods.gd656killicon.client.hud;

import org.mods.gd656killicon.client.gui.theme.BattlefieldDeploymentLayout;
import static org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.Theme;
import static org.mods.gd656killicon.client.gui.theme.BattlefieldPovLayout.Rect;
import static org.mods.gd656killicon.client.hud.BattlefieldHudConfig.*;
import org.mods.gd656killicon.client.hud.BattlefieldHudConfig.Module;

/** BF2042's left HUD has vertical sides and a gently rising horizontal baseline. */
public final class BattlefieldHudTilt {
    public static final float BF2042_SHEAR=-.035f;
    private BattlefieldHudTilt(){}
    public static float shear(Theme theme,Module module){return theme==Theme.BF2042&&(module==Module.MINIMAP||module==Module.SQUAD||module==Module.MATCH)?BF2042_SHEAR:0;}
    public static float y(float shear,Rect rect,float x,float y){return y+shear*(x-rect.x()-rect.w()/2);}
    public static float inverseY(float shear,Rect rect,float x,float y){return y-shear*(x-rect.x()-rect.w()/2);}
    public static Transform clamp(Theme theme,Module module,Transform t){
        return clamp(theme,module,t,BattlefieldHudViewport.REFERENCE.bounds());
    }
    public static Transform clamp(Theme theme,Module module,Transform t,Rect viewport){
        float slope=shear(theme,module);if(slope==0)return t;
        float inset=module==Module.MINIMAP?22:SAFE,extra=Math.abs(slope)*t.rect().w()/2;
        Rect r=t.rect();float top=Math.max(viewport.y()+inset+extra,Math.min(viewport.y()+viewport.h()-inset-r.h()-extra,r.y()));
        return new Transform(t.base(),new Rect(r.x(),top,r.w(),r.h()),t.scale());
    }
    public static boolean inside(Theme theme,Module module,Rect rect,float x,float y){return BattlefieldHudEditorLayout.inside(rect,x,inverseY(shear(theme,module),rect,x,y));}
    public static void outline(BattlefieldDeploymentLayout.Canvas c,Theme theme,Module module,Rect r,int color,float thickness){
        float s=shear(theme,module),left=r.x(),right=r.x()+r.w(),top=r.y(),bottom=r.y()+r.h();
        c.line(left,y(s,r,left,top),right,y(s,r,right,top),thickness,color);
        c.line(right,y(s,r,right,top),right,y(s,r,right,bottom),thickness,color);
        c.line(right,y(s,r,right,bottom),left,y(s,r,left,bottom),thickness,color);
        c.line(left,y(s,r,left,bottom),left,y(s,r,left,top),thickness,color);
    }
}
