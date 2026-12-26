package org.mods.gd656killicon.client.hud;

import static org.mods.gd656killicon.client.gui.theme.BattlefieldPovLayout.Rect;

/** Keeps authored HUD proportions while exposing every part of the actual screen. */
public record BattlefieldHudViewport(float scale,float offsetX,float offsetY,Rect bounds) {
    public static final BattlefieldHudViewport REFERENCE=of(1920,1080);
    public static BattlefieldHudViewport of(int width,int height){
        float scale=Math.min(width/1920f,height/1080f);
        if(!(scale>0))throw new IllegalArgumentException("HUD viewport requires positive dimensions");
        float x=(width-1920*scale)/2,y=(height-1080*scale)/2;
        return new BattlefieldHudViewport(scale,x,y,new Rect(-x/scale,-y/scale,width/scale,height/scale));
    }
    public float x(double screenX){return ((float)screenX-offsetX)/scale;}
    public float y(double screenY){return ((float)screenY-offsetY)/scale;}
    public float screenX(float x){return offsetX+x*scale;}
    public float screenY(float y){return offsetY+y*scale;}
    public float anchorX(float anchor){return bounds.x()+(bounds.w()-1920)*anchor;}
    public float anchorY(float anchor){return bounds.y()+(bounds.h()-1080)*anchor;}
}
