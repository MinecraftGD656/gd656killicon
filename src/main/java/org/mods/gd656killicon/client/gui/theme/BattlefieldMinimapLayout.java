package org.mods.gd656killicon.client.gui.theme;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import static org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.*;
import static org.mods.gd656killicon.client.gui.theme.BattlefieldPovLayout.*;

/** Theme-owned map labels over Xaero terrain. All positions use the final terrain viewport. */
public final class BattlefieldMinimapLayout {
    public record Point(float x,float y,boolean edge) {}
    public record Marker(String code,float x,float y,boolean edge,int color,boolean friendly,boolean contested) {}
    private BattlefieldMinimapLayout() {}

    /** Xaero rotates with the render entity: north locked, or camera forward at the top. */
    public static Point project(Rect bounds,boolean round,double dx,double dz,double pixelsPerBlock,double yaw,boolean northLocked,float inset) {
        double x=dx*pixelsPerBlock,y=dz*pixelsPerBlock;
        if(!northLocked){double angle=Math.toRadians(yaw),cos=Math.cos(angle),sin=Math.sin(angle);double rotated=-cos*x-sin*y;y=sin*x-cos*y;x=rotated;}
        double rx=Math.max(1,bounds.w()/2-inset),ry=Math.max(1,bounds.h()/2-inset);
        double distance=round?Math.hypot(x/rx,y/ry):Math.max(Math.abs(x/rx),Math.abs(y/ry));
        boolean edge=distance>1;if(edge){x/=distance;y/=distance;}
        return new Point(bounds.x()+bounds.w()/2+(float)x,bounds.y()+bounds.h()/2+(float)y,edge);
    }

    public static List<Marker> markers(Theme theme,Rect map,List<BattlefieldMinimapSource.Objective> anchors,Match match,
            double playerX,double playerZ,double pixelsPerBlock,double yaw,boolean northLocked) {
        var result=new ArrayList<Marker>();float inset=theme==Theme.BF1?20:18;
        for(var anchor:anchors){
            Objective state=match.objectives().stream().filter(o->o.code().equals(anchor.code())).findFirst().orElse(null);
            if(state==null)continue;
            boolean friendly=state.owner()==(match.leftIsCampB()?Camp.B:Camp.A);
            int color=state.owner()==Camp.NEUTRAL||state.owner()==Camp.UNKNOWN?0xffd0d7d2:friendly?ally(theme):enemy(theme);
            var p=project(map,theme==Theme.BF1,anchor.x()-playerX,anchor.z()-playerZ,pixelsPerBlock,yaw,northLocked,inset);
            result.add(new Marker(anchor.code(),p.x(),p.y(),p.edge(),color,friendly,state.bothPresent()));
        }
        result.sort(Comparator.comparing(Marker::code));
        // Screen-edge targets share a rail. Move only those labels, keeping interior world positions exact.
        for(int i=0;i<result.size();i++){
            var marker=result.get(i);if(!marker.edge())continue;
            for(int attempt=0;attempt<16;attempt++){
                boolean crowded=false;for(int j=0;j<i;j++){var other=result.get(j);if(Math.hypot(marker.x()-other.x(),marker.y()-other.y())<25){crowded=true;break;}}
                if(!crowded)break;
                double angle=Math.atan2(marker.y()-map.y()-map.h()/2,marker.x()-map.x()-map.w()/2)+.24;
                var p=project(map,theme==Theme.BF1,Math.cos(angle)*10000,Math.sin(angle)*10000,1,0,true,inset);
                marker=new Marker(marker.code(),p.x(),p.y(),true,marker.color(),marker.friendly(),marker.contested());
            }
            result.set(i,marker);
        }
        return List.copyOf(result);
    }

    public static void render(BattlefieldDeploymentLayout.Canvas c,Theme theme,Rect map,List<Marker> markers,double yaw,boolean northLocked,double elapsedSeconds) {
        int tint=ink(theme);
        // Cardinal labels occupy the outside rail; objective icons remain inside the terrain viewport.
        for(int i=0;i<4;i++){
            double dx=i==1?1:i==3?-1:0,dz=i==2?1:i==0?-1:0;
            var p=project(map,theme==Theme.BF1,dx*10000,dz*10000,1,yaw,northLocked,-9);
            String label=new String[]{"N","E","S","W"}[i];
            c.fitted(label,Face.TEXT,11,new Rect(p.x()-7,p.y()-7,14,14),i==0?tint:0xb9b7c9cb,Align.CENTER);
        }
        for(var marker:markers){
            float r=theme==Theme.BF1?10:11;
            if(marker.contested()){
                float alpha=.55f+.20f*(float)Math.sin(elapsedSeconds*4);
                int warning=(Math.round(alpha*255)<<24)|0xffd06a;
                c.line(marker.x()-r,marker.y()+r+4,marker.x()+r,marker.y()+r+4,2,warning);
            }
            if(theme==Theme.BF2042){
                c.rect(marker.x()-r,marker.y()-r,r*2,r*2,marker.color());
                c.fitted(marker.code(),Face.NUMBER,14,new Rect(marker.x()-r,marker.y()-r,r*2,r*2),0xff06282b,Align.CENTER);
            }else{
                BattlefieldPovLayout.marker(c,theme,marker.x(),marker.y(),r,marker.code(),marker.color(),marker.friendly(),1);
            }
            if(marker.edge())c.rect(marker.x()-2,marker.y()+r+2,4,2,marker.color());
        }
    }
}
