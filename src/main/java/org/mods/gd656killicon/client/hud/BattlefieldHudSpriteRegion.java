package org.mods.gd656killicon.client.hud;

import java.util.function.IntBinaryOperator;
import org.mods.gd656killicon.client.gui.theme.BattlefieldPovLayout.Rect;

/** Alpha ink bounds preserve the icon's shape while removing atlas padding. */
public record BattlefieldHudSpriteRegion(float u0,float v0,float u1,float v1,float aspect) {
    public static final BattlefieldHudSpriteRegion FULL=new BattlefieldHudSpriteRegion(0,0,1,1,1);
    public static final BattlefieldHudSpriteRegion GUN=new BattlefieldHudSpriteRegion(0,0,1,1,3);
    public static BattlefieldHudSpriteRegion scan(int width,int height,IntBinaryOperator alpha){
        int left=width,top=height,right=0,bottom=0;
        for(int y=0;y<height;y++)for(int x=0;x<width;x++)if(alpha.applyAsInt(x,y)>8){left=Math.min(left,x);top=Math.min(top,y);right=Math.max(right,x+1);bottom=Math.max(bottom,y+1);}
        if(right<=left||bottom<=top)return new BattlefieldHudSpriteRegion(0,0,1,1,(float)width/height);
        left=Math.max(0,left-1);top=Math.max(0,top-1);right=Math.min(width,right+1);bottom=Math.min(height,bottom+1);
        return new BattlefieldHudSpriteRegion((float)left/width,(float)top/height,(float)right/width,(float)bottom/height,(float)(right-left)/(bottom-top));
    }
    public Rect fit(Rect box){float w=Math.min(box.w(),box.h()*aspect),h=w/aspect;return new Rect(box.x()+(box.w()-w)/2,box.y()+(box.h()-h)/2,w,h);}
}
