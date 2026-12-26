package org.mods.gd656killicon.client.killfeed;

import java.util.List;
import org.mods.gd656killicon.common.feed.KillFeedEvent;
import org.mods.gd656killicon.client.gui.theme.BattlefieldPovLayout;
import static org.mods.gd656killicon.client.gui.theme.BattlefieldPovLayout.Rect;
import static org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.*;

/** Right upper player-versus-player event rows, in the shared 1920 x 1080 HUD space. */
public final class KillFeedLayout {
    public interface Canvas extends BattlefieldPovLayout.Canvas {
        void weapon(String id,String fallback,Rect box,int color);
        void killIcon(KillFeedEvent.Kind kind,Rect box,int color);
        default int background(int color){return color;}
        default int frame(int color){return color;}
        default int content(int color){return color;}
    }
    public record Row(String attacker,String victim,String weaponId,String weaponName,KillFeedEvent.Kind kind,int attackerRelation,int victimRelation,long age) {}
    private KillFeedLayout() {}
    public static Rect bounds(Theme t){return switch(t){case BF1->new Rect(1274,138,610,216);case BF2042->new Rect(1224,136,660,240);case BF6->new Rect(1264,142,620,228);};}
    public static void render(Canvas c,Theme t,List<Row> rows){
        Rect r=bounds(t);int max=t==Theme.BF2042?6:7;
        for(int i=0;i<Math.min(max,rows.size());i++){
            Row row=rows.get(i);float opacity=Math.min(1,row.age()/100f)*Math.min(1,(KillFeedState.LIFETIME_MS-row.age())/700f);
            if(opacity<=0)continue;
            float size=t==Theme.BF1?16:t==Theme.BF2042?15.5f:15,pitch=t==Theme.BF2042?28:t==Theme.BF1?27:25,y=r.y()+i*pitch;
            int a=alpha(relation(t,row.attackerRelation()),opacity),v=alpha(relation(t,row.victimRelation()),opacity),ink=alpha(BattlefieldPovLayout.ink(t),opacity);
            var attacker=org.mods.gd656killicon.client.gui.theme.BattlefieldTextFit.fit(row.attacker(),size,210,(value,pixels)->c.textWidth(value,Face.TEXT,pixels));
            var victim=org.mods.gd656killicon.client.gui.theme.BattlefieldTextFit.fit(row.victim(),size,210,(value,pixels)->c.textWidth(value,Face.TEXT,pixels));
            float aw=c.textWidth(attacker.value(),Face.TEXT,attacker.size()),vw=c.textWidth(victim.value(),Face.TEXT,victim.size());
            boolean marker=row.kind()==KillFeedEvent.Kind.HEADSHOT||row.kind()==KillFeedEvent.Kind.EXPLOSION&&!row.weaponId().isEmpty();
            boolean sourceOnly=row.weaponId().isEmpty()&&row.weaponName().isEmpty()&&row.attacker().equals(kindLabel(row.kind()));
            String weapon=row.weaponName().isEmpty()?kindLabel(row.kind()):row.weaponName();
            String bracket="["+weapon+"]";float ww=sourceOnly?0:t==Theme.BF2042?Math.min(158,c.textWidth(bracket,Face.TEXT,14)):t==Theme.BF1?74:62;
            float gap=t==Theme.BF2042?9:8,mark=marker?20:0,width=aw+vw+ww+gap*(sourceOnly?1:2)+mark+16,x=r.x()+r.w()-width;
            int background=t==Theme.BF1?0x32151a1c:t==Theme.BF2042?0x1006242a:row.attackerRelation()==KillFeedEvent.SELF?0x2e263a32:0x180b141b;
            c.rect(x,y,width,pitch-2,c.background(alpha(background,opacity)));
            if(t==Theme.BF6&&row.attackerRelation()==KillFeedEvent.SELF){c.line(x-6,y+8,x-3,y+11,1.5f,c.frame(a));c.line(x-3,y+11,x-6,y+14,1.5f,c.frame(a));}
            c.shadowText(attacker.value(),Face.TEXT,attacker.size(),x+8,y+4,c.content(a),Align.LEFT);
            float wx=x+8+aw+gap;
            if(sourceOnly){}
            else if(t==Theme.BF2042)fit(c,bracket,Face.TEXT,14,new Rect(wx,y+5,ww,18),ink,Align.CENTER);
            else if(row.weaponId().isEmpty()&&row.kind()==KillFeedEvent.Kind.EXPLOSION)c.killIcon(row.kind(),new Rect(wx+(ww-19)/2,y+3,19,19),c.content(ink));
            else c.weapon(row.weaponId(),weapon,new Rect(wx,y+2,ww,pitch-5),c.content(t==Theme.BF6?a:ink));
            if(marker)c.killIcon(row.kind(),new Rect(wx+ww+3,y+5,15,15),c.content(ink));
            c.shadowText(victim.value(),Face.TEXT,victim.size(),r.x()+r.w()-8,y+4,c.content(v),Align.RIGHT);
        }
    }
    public static String kindLabel(KillFeedEvent.Kind kind){return switch(kind){case GUN->"枪械";case HEADSHOT->"爆头";case EXPLOSION->"爆炸";case MELEE->"近战";case FALL->"坠落";case FIRE->"火焰";case DROWN->"溺水";case SUICIDE->"自杀";case OTHER->"击杀";};}
    private static int relation(Theme t,int relation){return switch(relation){case KillFeedEvent.SELF->t==Theme.BF1?0xffa5e475:0xffc0f088;case KillFeedEvent.ALLY->BattlefieldPovLayout.ally(t);case KillFeedEvent.ENEMY->BattlefieldPovLayout.enemy(t);default->BattlefieldPovLayout.ink(t);};}
    private static int alpha(int color,float alpha){return Math.round((color>>>24)*Math.max(0,Math.min(1,alpha)))<<24|color&0xffffff;}
    private static void fit(Canvas c,String text,Face face,float size,Rect r,int color,Align align){
        var result=org.mods.gd656killicon.client.gui.theme.BattlefieldTextFit.fit(text,size,r.w(),(value,pixels)->c.textWidth(value,face,pixels));
        c.shadowText(result.value(),face,result.size(),align==Align.LEFT?r.x():align==Align.RIGHT?r.x()+r.w():r.x()+r.w()/2,r.y(),c.content(color),align);
    }
}
