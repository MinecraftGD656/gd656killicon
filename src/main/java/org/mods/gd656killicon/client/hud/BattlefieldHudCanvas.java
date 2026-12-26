package org.mods.gd656killicon.client.hud;

import org.mods.gd656killicon.client.gui.theme.BattlefieldDeploymentLayout;
import org.mods.gd656killicon.client.gui.theme.BattlefieldPovLayout;
import static org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.*;
import static org.mods.gd656killicon.client.gui.theme.BattlefieldPovLayout.Rect;
import static org.mods.gd656killicon.client.hud.BattlefieldHudConfig.*;
import org.mods.gd656killicon.client.hud.BattlefieldHudConfig.Module;

/** Applies each module's visibility, transform and style to the authored theme layout. */
public final class BattlefieldHudCanvas implements BattlefieldDeploymentLayout.Canvas {
    private final BattlefieldDeploymentLayout.Canvas target;
    private final Setting setting;
    private final Transform transform;
    private final float shear,pivot;
    private final boolean visible;
    public BattlefieldHudCanvas(BattlefieldDeploymentLayout.Canvas target,Theme theme,Module module,Setting setting,boolean move){
        this(target,theme,module,setting,move?BattlefieldHudTilt.clamp(theme,module,BattlefieldHudConfig.transform(setting,BattlefieldHudConfig.bounds(theme,module),BattlefieldHudConfig.inset(module))):null);
    }
    public BattlefieldHudCanvas(BattlefieldDeploymentLayout.Canvas target,Theme theme,Module module,Setting setting,Transform applied){
        this.target=target;this.setting=setting;Rect base=BattlefieldHudConfig.bounds(theme,module);
        visible=module!=Module.STATUS||target.inventoryVisible();
        transform=applied==null?new Transform(base,base,1):applied;
        Rect displayed=module==Module.MINIMAP?target.mapBounds(theme):transform.rect();shear=BattlefieldHudTilt.shear(theme,module);pivot=displayed.x()+displayed.w()/2;
        if(module!=Module.MINIMAP&&setting.frameColor()>=0){
            Rect r=transform.rect();int color=setting.frame(0xb0ffffff);float x=r.x()-2,y=r.y()-2,w=r.w()+4,h=r.h()+4;
            paint(()->{target.rect(x,y,w,1,color);target.rect(x,y+h-1,w,1,color);target.rect(x,y,1,h,color);target.rect(x+w-1,y,1,h,color);});
        }
    }
    private void paint(Runnable action){if(!visible)return;if(shear==0){action.run();return;}target.beginSkew(shear,pivot);try{action.run();}finally{target.endSkew();}}
    private Rect box(Rect r){return new Rect(transform.x(r.x()),transform.y(r.y()),r.w()*transform.scale(),r.h()*transform.scale());}
    public void rect(float x,float y,float w,float h,int color){Rect r=box(new Rect(x,y,w,h));paint(()->target.rect(r.x(),r.y(),r.w(),r.h(),setting.content(color)));}
    public void quad(float ax,float ay,float bx,float by,float cx,float cy,float dx,float dy,int color){paint(()->target.quad(transform.x(ax),transform.y(ay),transform.x(bx),transform.y(by),transform.x(cx),transform.y(cy),transform.x(dx),transform.y(dy),setting.content(color)));}
    public void panel(float x,float y,float w,float h,int color){Rect r=box(new Rect(x,y,w,h));paint(()->target.rect(r.x(),r.y(),r.w(),r.h(),setting.background(color)));}
    public void frame(float x,float y,float w,float h,int color){Rect r=box(new Rect(x,y,w,h));paint(()->target.rect(r.x(),r.y(),r.w(),r.h(),setting.frame(color)));}
    public void line(float x,float y,float x2,float y2,float thickness,int color){paint(()->target.line(transform.x(x),transform.y(y),transform.x(x2),transform.y(y2),thickness*transform.scale(),setting.content(color)));}
    public void rule(float x,float y,float x2,float y2,float thickness,int color){paint(()->target.line(transform.x(x),transform.y(y),transform.x(x2),transform.y(y2),thickness*transform.scale(),setting.frame(color)));}
    public void text(String value,Face face,float size,float x,float y,int color,Align align){paint(()->target.text(value,face,size*transform.scale(),transform.x(x),transform.y(y),setting.content(color),align));}
    public void shadowText(String value,Face face,float size,float x,float y,int color,Align align){paint(()->target.shadowText(value,face,size*transform.scale(),transform.x(x),transform.y(y),setting.content(color),align));}
    public void glowText(String value,Face face,float size,float x,float y,int color,Align align){paint(()->target.glowText(value,face,size*transform.scale(),transform.x(x),transform.y(y),setting.content(color),align));}
    public float textWidth(String value,Face face,float size){return target.textWidth(value,face,size*transform.scale())/transform.scale();}
    public void fitted(String value,Face face,float size,Rect r,int color,Align align){paint(()->target.fitted(value,face,size*transform.scale(),box(r),setting.content(color),align));}
    public void sprite(String name,Rect r,int color){paint(()->target.sprite(name,box(r),setting.content(color)));}
    public void item(int slot,Rect r,int tint){paint(()->target.item(slot,box(r),setting.content(tint)));}
    public void preview(Rect r){paint(()->target.preview(box(r)));}
    public void veil(Rect r,int tint,float feather){paint(()->target.veil(box(r),setting.background(tint),feather*transform.scale()));}
    public void material(Rect r,int tint){paint(()->target.material(box(r),setting.background(tint)));}
    public boolean mapVisible(){return target.mapVisible();}
    public boolean inventoryVisible(){return target.inventoryVisible();}
    public Rect mapBounds(Theme theme){return target.mapBounds(theme);}
    public String teamName(boolean friendly){return target.teamName(friendly);}
    public void hairline(Rect r,int color){paint(()->target.hairline(box(r),setting.frame(color)));}
    public void stroke(Rect r,int color,float screenPx){paint(()->target.stroke(box(r),setting.frame(color),screenPx));}
    public float bleedX(){return target.bleedX()/transform.scale();}
    public float weaponUpperOffset(){return target.weaponUpperOffset();}
    public BattlefieldPovLayout.Canvas module(Theme theme,Module module){return target.module(theme,module);}
}
