package org.mods.gd656killicon.client.gui.theme;
import static org.mods.gd656killicon.client.gui.theme.BattlefieldPovLayout.*;
import static org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.*;

/** World-anchored plates have their own proportions and labels, separate from the top objective strip. */
public final class BattlefieldWorldMarkerLayout {
    public record Marker(String code,String name,double distance,boolean friendly,boolean neutral,boolean focus,float progress) {}
    private BattlefieldWorldMarkerLayout() {}
    public static float radius(Theme theme){return switch(theme){case BF1->18;case BF2042->24;case BF6->23;};}
    public static void render(BattlefieldDeploymentLayout.Canvas c,Theme theme,Marker marker,float alpha){
        float r=radius(theme),pad=r*1.67f;String relation=marker.neutral()?"neutral":marker.friendly()?"friendly":"enemy";
        int tone=marker.neutral()?0xffc2cac8:marker.friendly()?ally(theme):enemy(theme),color=opacity(tone,alpha);
        String focus=theme==Theme.BF1&&marker.focus()?"focus_":"";
        c.sprite("marker_world_"+theme.name().toLowerCase(java.util.Locale.ROOT)+"_"+focus+relation,new Rect(-pad,-pad,pad*2,pad*2),opacity(0xffffffff,alpha));
        int glyph=theme==Theme.BF1?opacity(0xffeeeeea,alpha):color;
        float glyphSize=switch(theme){case BF1->12;case BF2042->15.5f;case BF6->16;};
        c.fitted(marker.code(),theme==Theme.BF6?Face.HEADING:Face.TEXT,glyphSize,new Rect(-r+3,-r+1,r*2-6,r*2-2),glyph,Align.CENTER);
        if(theme==Theme.BF2042&&Double.isFinite(marker.distance())){
            String distance=marker.distance()>=1000?String.format(java.util.Locale.ROOT,"%.1f km",marker.distance()/1000):Math.round(marker.distance())+" m";
            c.fitted(distance,Face.TEXT,12.5f,new Rect(-65,-r-23,130,19),color,Align.CENTER);
        }
        if(theme==Theme.BF1&&marker.focus()&&!marker.name().isBlank())c.fitted(marker.name(),Face.TEXT,11,new Rect(-150,r+7,300,26),opacity(0xffe0e3df,alpha),Align.CENTER);
        float bar=progressBar(marker.progress());
        if(marker.focus()&&bar>0&&bar<1){c.rect(-r,r+5,r*2,2,opacity(0x60202a30,alpha));c.rect(-r,r+5,r*2*bar,2,opacity(progressTint(marker.progress(),ally(theme),enemy(theme)),alpha));}
    }
    private static int opacity(int color,float alpha){return Math.round((color>>>24)*Math.max(0,Math.min(1,alpha)))<<24|(color&0xffffff);}
}
