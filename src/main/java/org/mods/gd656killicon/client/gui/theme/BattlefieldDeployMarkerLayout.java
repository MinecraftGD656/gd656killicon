package org.mods.gd656killicon.client.gui.theme;

import static org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.*;
import static org.mods.gd656killicon.client.gui.theme.BattlefieldPovLayout.*;

/** Deployment-only composition around the original projected and clickable anchor. */
public final class BattlefieldDeployMarkerLayout {
    private BattlefieldDeployMarkerLayout() {}
    public static boolean contains(Theme theme,boolean headquarters,boolean friendly,boolean neutral,double dx,double dy,double radius){
        dx=Math.abs(dx);dy=Math.abs(dy);
        if(theme==Theme.BF2042&&!headquarters)return dx<=radius&&dy<=radius;
        if(friendly||headquarters&&theme==Theme.BF1)return dx*dx+dy*dy<=radius*radius;
        if(neutral)return dx<=radius*.9&&dy<=radius*.9;
        return dx+dy<=radius;
    }
    public static void render(BattlefieldDeploymentLayout.Canvas c,Theme theme,String code,String teamName,
            boolean headquarters,boolean friendly,boolean neutral,boolean selected,boolean hovered,
            float progress,float alpha) {
        alpha=Math.max(0,Math.min(1,alpha));
        if(alpha==0)return;
        String state=neutral?"neutral":friendly?"friendly":"enemy";
        boolean progressive=!headquarters&&Float.isFinite(progress)&&progress>=0;
        int tone=progressive?progressTint(progress,ally(theme),enemy(theme)):neutral?0xffd0dcd9:friendly?ally(theme):enemy(theme);
        int accent=withAlpha(tone,alpha);
        float plate=18*256f/154f;
        c.sprite("marker_"+(headquarters?"spawn_":"")+theme.name().toLowerCase(java.util.Locale.ROOT)+"_"+state,
            new Rect(-plate,-plate,plate*2,plate*2),withAlpha(progressive?tone:0xffffffff,alpha));
        if(headquarters&&theme==Theme.BF1){
            BattlefieldDeploymentLayout.teamFlag(c,teamName,new Rect(-11,-7.5f,22,15),alpha);
        }else{
            String label=headquarters?"HQ":code;
            int text=headquarters?withAlpha(0xff071b21,alpha):accent;
            c.fitted(label,theme==Theme.BF6?Face.HEADING:Face.TEXT,headquarters?11:15,new Rect(-15,-13,30,26),text,Align.CENTER);
        }
        if(selected||hovered){
            int line=withAlpha(selected?ink(theme):accent,alpha*(selected?1:.62f));float edge=selected?24:22,length=7,thick=selected?1.2f:.75f;
            for(int sx=-1;sx<=1;sx+=2)for(int sy=-1;sy<=1;sy+=2){
                c.line(sx*edge,sy*edge,sx*(edge-length),sy*edge,thick,line);
                c.line(sx*edge,sy*edge,sx*edge,sy*(edge-length),thick,line);
            }
        }
        if(progressive){
            float bar=progressBar(progress);
            if(bar>0&&bar<1){
                c.rect(-16,22,32,1.6f,withAlpha(0xff071b21,alpha*.75f));
                c.rect(-16,22,32*bar,1.6f,accent);
            }
        }
    }
    private static int withAlpha(int color,float alpha){return Math.round((color>>>24)*alpha)<<24|color&0xffffff;}
}
