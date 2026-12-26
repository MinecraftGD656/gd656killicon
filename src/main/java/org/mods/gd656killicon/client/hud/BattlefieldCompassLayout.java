package org.mods.gd656killicon.client.hud;

import java.util.Locale;
import org.mods.gd656killicon.client.gui.theme.BattlefieldPovLayout;
import static org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.*;
import static org.mods.gd656killicon.client.gui.theme.BattlefieldPovLayout.Rect;

/** Continuous headings from the render camera. Static labels and tick geometry serve every frame. */
public final class BattlefieldCompassLayout {
    private static final String[] DIRECTIONS={"N","NE","E","SE","S","SW","W","NW"};
    private static final String[] DEGREES=new String[360],HEADINGS=new String[360];
    static{for(int i=0;i<360;i++){DEGREES[i]=Integer.toString(i);HEADINGS[i]=i+" "+direction(i);}}
    private BattlefieldCompassLayout(){}
    public static float heading(float minecraftYaw){return wrap(minecraftYaw+180);}
    public static float wrap(float degrees){float value=degrees%360;return value<0?value+360:value;}
    public static float delta(float from,float to){return wrap(to-from+180)-180;}
    public static float interpolate(float from,float to,float partial){return wrap(from+delta(from,to)*Math.max(0,Math.min(1,partial)));}
    public static float tickOffset(float heading,float tick){return delta(heading,tick);}
    private static String direction(int degree){return DIRECTIONS[(degree+22)/45%8];}
    public static Rect bounds(Theme theme){return switch(theme){case BF1->new Rect(734,81,460,28);case BF2042->new Rect(660,10,600,58);case BF6->new Rect(780,0,360,46);};}
    public static void render(BattlefieldPovLayout.Canvas c,Theme theme,float heading){
        Rect r=bounds(theme);float center=r.x()+r.w()/2,pixelsPerDegree=theme==Theme.BF1?2.1f:theme==Theme.BF6?2.7f:2.6f;
        float baseline=theme==Theme.BF2042?r.y()+30:r.y()+r.h()-4;
        int ink=BattlefieldPovLayout.ink(theme),nearest=Math.round(wrap(heading))%360;
        int count=(int)Math.ceil(r.w()/pixelsPerDegree/10)+1,first=(int)Math.floor(heading/5)-count;
        for(int index=first;index<=first+count*2;index++){
            float offset=tickOffset(heading,index*5),x=center+offset*pixelsPerDegree;if(x<r.x()+1||x>r.x()+r.w()-2)continue;
            int degree=Math.floorMod(index*5,360);boolean major=degree%30==0,ten=degree%10==0;
            float fade=theme==Theme.BF6?Math.max(0,Math.min(1,(76-Math.abs(offset))/30)):Math.max(.15f,1-Math.abs(offset)/(r.w()/pixelsPerDegree));int color=BattlefieldHudConfig.alpha(ink,fade*(major?.95f:.44f));
            float tick=theme==Theme.BF1?(major?4:2):(major?6:ten?4:2);c.rect(x,baseline-tick,1,tick,color);
            if(major&&x>r.x()+12&&x<r.x()+r.w()-12){
                String label=degree%90==0?direction(degree):DEGREES[degree];
                c.shadowText(label,theme==Theme.BF6?Face.HEADING:Face.TEXT,theme==Theme.BF1?10:theme==Theme.BF6?12.5f:degree%90==0?15:14,x,theme==Theme.BF6?r.y()+19:r.y()+2,color,Align.CENTER);
            }
        }
        if(theme==Theme.BF6)for(float x=r.x();x<r.x()+r.w();x+=9){float fade=1-Math.abs(x-center)/(r.w()/2);c.frame(x,baseline+1,5,1,BattlefieldHudConfig.alpha(ink,.45f*Math.max(0,fade)));}
        if(theme==Theme.BF2042)c.shadowText(HEADINGS[nearest],Face.NUMBER,18,center,r.y()+38,ink,Align.CENTER);
        else if(theme==Theme.BF6)c.quad(center-4,r.y(),center+4,r.y(),center,r.y()+6,center,r.y()+6,0xffe2e5e5);
        else{c.rule(center-3,baseline+1,center,baseline+3,1,ink);c.rule(center,baseline+3,center+3,baseline+1,1,ink);}
    }
}
