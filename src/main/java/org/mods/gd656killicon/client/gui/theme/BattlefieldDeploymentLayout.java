package org.mods.gd656killicon.client.gui.theme;

import java.util.List;
import static org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.*;
import static org.mods.gd656killicon.client.gui.theme.BattlefieldPovLayout.*;

/** Deployment-only composition in 1920x1080 space, measured against the three archived game frames. */
public final class BattlefieldDeploymentLayout {
    public record Equipment(int index,String label,String name) {}
    public record State(Match match,String team,String player,String classKey,String className,
                        List<Equipment> equipment,String selected,int remaining,boolean ready,boolean switchVisible,
                        String switchLabel,boolean switchEnabled,int hovered,int fov) {}
    public enum Action { LOADOUT, VEHICLE, TEAM, DEPLOY }
    public interface Canvas extends BattlefieldPovLayout.Canvas {
        void sprite(String name,Rect r,int color);
        void preview(Rect r);
        void fitted(String text,Face face,float size,Rect bounds,int color,Align align);
    }
    private BattlefieldDeploymentLayout() {}
    public static Rect action(Theme t,Action a) {
        return switch(t) {
            case BF6 -> switch(a) {case LOADOUT->new Rect(64,970,272,74);case VEHICLE->new Rect(1510,493,340,40);case TEAM->new Rect(1540,165,310,40);case DEPLOY->new Rect(1508,952,344,96);};
            case BF2042 -> switch(a) {case LOADOUT->new Rect(256,960,240,120);case VEHICLE->new Rect(1410,960,246,54);case TEAM->new Rect(1410,1024,246,56);case DEPLOY->new Rect(1680,960,240,120);};
            case BF1 -> switch(a) {case LOADOUT->new Rect(191,932,180,38);case VEHICLE->new Rect(74,932,110,38);case TEAM->new Rect(76,175,320,34);case DEPLOY->new Rect(1670,934,170,38);};
        };
    }
    public static Rect equipmentRect(Theme t,int index,int count){
        Rect strip=switch(t){case BF6->new Rect(610,970,800,82);case BF2042->new Rect(510,970,850,98);case BF1->new Rect(514,984,892,57);};
        if(count<=0)return strip;
        float sum=count+(count>1?.25f:0)+(t==Theme.BF1?.6f:1f),offset=0;
        for(int i=0;i<index;i++)offset+=i==0?(t==Theme.BF1?1.6f:2f):i==1?1.25f:1;
        float weight=index==0?(t==Theme.BF1?1.6f:2f):index==1?1.25f:1;
        return new Rect(strip.x()+strip.w()*offset/sum,strip.y(),strip.w()*weight/sum-5,strip.h());
    }
    public static Rect classChoice(Theme t,String active,int index){
        Rect all=classRect(t);float x=all.x();String[] keys={"assault","support","engineer","scout"};
        for(int i=0;i<index;i++)x+=(t==Theme.BF6?64:keys[i].equals(active)?176:53)+5;
        return new Rect(x,all.y(),t==Theme.BF6?64:keys[index].equals(active)?176:53,t==Theme.BF6?54:42);
    }
    public static Rect classRect(Theme t){return switch(t){case BF6->new Rect(820,872,355,44);case BF2042->new Rect(20,978,228,80);case BF1->new Rect(790,926,355,44);};}
    public static Rect preview(Theme t){return new Rect(1508,577,344,350);}
    public static void render(Canvas c,Theme t,State d) {
        int ink=t==Theme.BF2042?0xffb9efea:0xffd8dedf,accent=ally(t);
        c.veil(new Rect(0,930,1920,150),t==Theme.BF2042?0x99172e31:t==Theme.BF1?0x79464851:0x971a2934,22);
        if(t!=Theme.BF6)c.veil(new Rect(0,0,1920,140),t==Theme.BF2042?0x82142c2f:0x70484d56,18);
        switch(t) {case BF6->bf6(c,d,ink,accent);case BF2042->bf2042(c,d,ink,accent);case BF1->bf1(c,d,ink,accent);}
        for(Action a:Action.values()) {
            if(a==Action.TEAM&&!d.switchVisible)continue;
            boolean active=a==Action.DEPLOY?d.ready:a==Action.TEAM?d.switchEnabled:true;
            Rect r=action(t,a);boolean hover=active&&d.hovered==a.ordinal();
            int bg=a==Action.DEPLOY&&t==Theme.BF2042?active?0xff26ffe4:0xff557f7b:hover?0xddcbd6d8:0xb0182229;
            if(t==Theme.BF1)bg=hover?0xffecece6:0xba18191d;
            c.rect(r.x(),r.y(),r.w(),r.h(),bg);
            int fg=hover||a==Action.DEPLOY&&t==Theme.BF2042?0xff0c2225:active?ink:0xff7c898a;
            if(t==Theme.BF1)c.rect(r.x(),r.y()+r.h()-2,r.w(),2,active?0xffe7e8e1:0xff748184);
            else outline(c,r,active?0x907f9b9e:0x405f767c,1);
            if(t==Theme.BF6&&a==Action.DEPLOY){outline(c,new Rect(r.x()+7,r.y()+7,r.w()-14,r.h()-14),0x607f9b9e,1);}
            String label=switch(a){case LOADOUT->"自定义配装";case VEHICLE->"载具部署";case TEAM->d.switchLabel;case DEPLOY->d.remaining>0?"部署准备  "+d.remaining+"s":d.selected.isBlank()?"选择出生点":"部署";};
            float size=a==Action.DEPLOY&&t!=Theme.BF1?29:18;
            c.fitted(label,Face.HEADING,size,new Rect(r.x()+10,r.y(),r.w()-20,r.h()),fg,Align.CENTER);
        }
    }
    private static void bf6(Canvas c,State d,int ink,int accent) {
        c.sprite("bf6_conquest",new Rect(72,94,64,64),ink);
        c.fitted(d.match.mode(),Face.HEADING,28,new Rect(153,92,500,34),ink,Align.LEFT);
        c.fitted(d.match.map(),Face.TEXT,21,new Rect(153,130,500,28),ink,Align.LEFT);
        c.fitted(d.team,Face.HEADING,28,new Rect(1435,94,326,36),ink,Align.RIGHT);
        factionBadge(c,d.team,new Rect(1780,92,72,70),ink);
        c.fitted(d.player,Face.TEXT,18,new Rect(1500,132,260,25),ink,Align.RIGHT);
        scores(c,Theme.BF6,d,54);objectives(c,Theme.BF6,d,99,false);
        help(c,72,205,ink);
        for(int i=0;i<82;i++){float y=70+i*10;c.rect(36,y,i%5==0?8:4,1,i%5==0?0xa0c3d1d8:0x504a778a);}
        c.fitted("FOV "+d.fov+"°",Face.NUMBER,17,new Rect(68,915,200,27),ink,Align.LEFT);
        for(float x:new float[]{36,1884}){c.line(x-4,51,x+4,51,1,ink);c.line(x,47,x,55,1,ink);}
        outline(c,new Rect(1776,89,80,77),0x808b9fa9,1);
        c.rect(1508,542,344,35,0xf0080e13);
        c.fitted(d.selected.isBlank()?"选择出生点":d.selected,Face.TEXT,19,new Rect(1520,542,320,35),accent,Align.CENTER);
        c.preview(preview(Theme.BF6));corners(c,preview(Theme.BF6),ink);
        c.rect(0,952,1470,128,0xc0081118);
        c.fitted(d.className,Face.HEADING,26,new Rect(395,974,205,32),ink,Align.LEFT);
        c.fitted(d.player,Face.TEXT,17,new Rect(395,1011,205,26),ink,Align.LEFT);
        equipment(c,Theme.BF6,d,610,970,800,82);
        classRow(c,Theme.BF6,d,820,872,ink);
    }
    private static void bf2042(Canvas c,State d,int ink,int accent) {
        c.rect(0,0,1920,60,0xd008161c);c.rect(0,60,1920,60,0xb5061319);
        c.fitted(d.team+"  /  "+d.match.mode(),Face.HEADING,21,new Rect(22,14,505,34),ink,Align.LEFT);
        c.fitted(d.match.map(),Face.TEXT,19,new Rect(1440,14,455,34),ink,Align.RIGHT);
        scores(c,Theme.BF2042,d,16);objectives(c,Theme.BF2042,d,73,true);
        c.rect(0,960,1385,120,0xe0081920);
        c.sprite("class_"+d.classKey,new Rect(24,981,56,56),accent);
        c.fitted(d.className,Face.HEADING,24,new Rect(100,986,145,32),ink,Align.LEFT);
        c.fitted(d.player,Face.TEXT,16,new Rect(100,1020,145,28),ink,Align.LEFT);
        equipment(c,Theme.BF2042,d,510,970,850,98);
        c.fitted(d.selected.isBlank()?"选择可用出生点":d.selected,Face.HEADING,21,new Rect(45,887,570,38),accent,Align.LEFT);
        c.fitted("双击部署   ·   左 Alt 切换目标   ·   滚轮缩放",Face.TEXT,16,new Rect(45,925,700,24),ink,Align.LEFT);
    }
    private static void bf1(Canvas c,State d,int ink,int accent) {
        c.rect(0,0,1920,115,0xaf30323c);
        c.fitted("友军",Face.TEXT,19,new Rect(83,42,264,24),ink,Align.LEFT);
        c.fitted(d.team,Face.TEXT,19,new Rect(83,69,339,28),ink,Align.LEFT);
        c.fitted(d.match.map()+"  |  "+d.match.mode(),Face.TEXT,18,new Rect(1410,46,430,35),ink,Align.RIGHT);
        scores(c,Theme.BF1,d,45);objectives(c,Theme.BF1,d,96,false);
        String goals=d.match.leftGauge().goal()>0&&d.match.rightGauge().goal()>0?(d.match.leftGauge().goal()==d.match.rightGauge().goal()?Integer.toString(d.match.leftGauge().goal()):d.match.leftGauge().goal()+" / "+d.match.rightGauge().goal()):"—";
        c.fitted("目标  "+goals,Face.TEXT,14,new Rect(774,75,372,18),0xffbdc3c7,Align.CENTER);
        c.rect(0,971,1920,109,0xb22b2e38);c.rect(0,970,1920,1,0x807c8289);
        equipment(c,Theme.BF1,d,514,984,892,57);classRow(c,Theme.BF1,d,790,926,ink);
        c.fitted(d.selected.isBlank()?"选择出生点":d.selected,Face.TEXT,20,new Rect(1450,888,390,32),ink,Align.RIGHT);
        c.fitted("双击部署  ·  左 Alt 切换目标  ·  滚轮缩放",Face.TEXT,15,new Rect(600,1050,720,22),ink,Align.CENTER);
    }
    private static void scores(Canvas c,Theme t,State d,float y) {
        Match m=d.match;int a=ally(t),b=enemy(t);
        String time=m.time().replace("剩余 ","").replace("已用 ","");
        if(t==Theme.BF6){
            float leftWidth=Math.max(84,c.textWidth(m.leftTickets(),Face.HEADING,22)+16),rightWidth=Math.max(84,c.textWidth(m.rightTickets(),Face.HEADING,22)+16);
            c.rect(759-leftWidth,y,leftWidth,35,0xe01b333e);c.rect(1161,y,rightWidth,35,0xe0341e1b);
            fitValue(c,m.leftTickets(),Face.HEADING,22,new Rect(759-leftWidth,y,leftWidth,35),a,Align.CENTER);
            fitValue(c,m.rightTickets(),Face.HEADING,22,new Rect(1161,y,rightWidth,35),b,Align.CENTER);
            gauge(c,m.leftGauge(),767,y+12,189,11,a);reverseGauge(c,m.rightGauge(),964,y+12,189,11,b);
            fitValue(c,time,Face.TEXT,17,new Rect(894,23,132,23),0xffc5d3d9,Align.CENTER);
        }else if(t==Theme.BF2042){
            gauge(c,m.leftGauge(),697,40,261,7,a);reverseGauge(c,m.rightGauge(),965,40,261,7,b);
            fitValue(c,m.leftTickets(),Face.HEADING,20,new Rect(697,10,190,28),a,Align.LEFT);
            fitValue(c,m.rightTickets(),Face.HEADING,20,new Rect(1036,10,190,28),b,Align.RIGHT);
            fitValue(c,time,Face.TEXT,20,new Rect(896,10,128,28),0xffdde4e1,Align.CENTER);
        }else{
            reverseGauge(c,m.leftGauge(),745,46,163,23,0xdf477db4);gauge(c,m.rightGauge(),1012,46,170,23,0xdfc24a47);
            fitValue(c,m.leftTickets(),Face.TEXT,24,new Rect(757,44,143,28),0xfff0f1e9,Align.RIGHT);
            fitValue(c,m.rightTickets(),Face.TEXT,24,new Rect(1020,44,152,28),0xfff0f1e9,Align.LEFT);
            fitValue(c,time,Face.TEXT,24,new Rect(912,44,96,28),0xfff0f1e9,Align.CENTER);
        }
    }
    private static void fitValue(Canvas c,String value,Face face,float size,Rect box,int color,Align align){
        float actual=size;
        while(actual>8&&c.textWidth(value,face,actual)>box.w()-4)actual-=.5f;
        c.fitted(value,face,actual,box,color,align);
    }
    private static void reverseGauge(Canvas c,Gauge g,float x,float y,float w,float h,int color){
        c.rect(x,y,w,h,0x35000000|(color&0xffffff));float f=g.fraction();if(f>=0)c.rect(x+w*(1-f),y,w*f,h,color);
    }
    public static void teamFlag(Canvas c,String team,Rect r){
        teamFlag(c,team,r,1);
    }
    public static void teamFlag(Canvas c,String team,Rect r,float alpha){
        int a=Math.round(255*Math.max(0,Math.min(1,alpha)))<<24;
        String name=team==null?"":team.toLowerCase(java.util.Locale.ROOT);
        if(name.contains("德")||name.contains("german")){c.sprite("bf1_enemy",r,a|0xffffff);return;}
        if(name.contains("法")||name.contains("franc")||name.contains("french")){
            c.rect(r.x(),r.y(),r.w()/3,r.h(),a|0x244f86);c.rect(r.x()+r.w()/3,r.y(),r.w()/3,r.h(),a|0xeeeee7);c.rect(r.x()+r.w()*2/3,r.y(),r.w()/3,r.h(),a|0xb83d38);
        }else if(name.contains("美")||name.contains("united states")||name.equals("us")){c.sprite("bf1_friendly",r,a|0xffffff);return;}
        else{c.rect(r.x(),r.y(),r.w(),r.h(),(Math.round((a>>>24)*.376f)<<24)|0x5d7380);c.line(r.x()+r.w()*.28f,r.y()+r.h()*.2f,r.x()+r.w()*.28f,r.y()+r.h()*.8f,1,a|0xd8e3e5);}
        outline(c,r,(Math.round((a>>>24)*.596f)<<24)|0xd4d7d4,1);
    }
    private static void factionBadge(Canvas c,String team,Rect r,int ink){
        String name=team==null?"":team.toLowerCase(java.util.Locale.ROOT);
        if(name.contains("pax")||name.contains("帕克斯")){c.sprite("bf6_pax",r,ink);return;}
        if(name.contains("德")||name.contains("german")||name.contains("法")||name.contains("fran")||name.contains("美")||name.equals("us")){teamFlag(c,team,new Rect(r.x()+5,r.y()+15,r.w()-10,r.h()-30));return;}
        c.line(r.x()+r.w()/2,r.y()+8,r.x()+r.w()-8,r.y()+r.h()/2,2,ink);c.line(r.x()+r.w()-8,r.y()+r.h()/2,r.x()+r.w()/2,r.y()+r.h()-8,2,ink);c.line(r.x()+r.w()/2,r.y()+r.h()-8,r.x()+8,r.y()+r.h()/2,2,ink);c.line(r.x()+8,r.y()+r.h()/2,r.x()+r.w()/2,r.y()+8,2,ink);
    }
    private static void objectives(Canvas c,Theme t,State d,float y,boolean names) {
        var points=d.match.objectives();if(points.isEmpty())return;
        float maxWidth=names?1024:500,cell=Math.min(names?250:43,maxWidth/points.size()),x=960-cell*points.size()/2;
        if(!names)x+=(cell-(t==Theme.BF1?22:32))/2;
        for(int i=0;i<points.size();i++) {
            Objective o=points.get(i);boolean friend=o.owner()==(d.match.leftIsCampB()?Camp.B:Camp.A);
            int col=o.owner()==Camp.NEUTRAL?0xffc9d0cf:friend?ally(t):enemy(t);
            float size=names?33:t==Theme.BF1?22:32;
            String state=o.owner()==Camp.NEUTRAL?"neutral":friend?"friendly":"enemy";
            if(names){
                c.rect(x+i*cell,y,size,size,col);c.fitted(o.code(),Face.HEADING,20,new Rect(x+i*cell,y,size,size),0xff0b272a,Align.CENTER);
                c.fitted(o.name(),Face.HEADING,17,new Rect(x+i*cell+42,y,cell-52,size),0xffc4d8d6,Align.LEFT);
            }else{
                float plate=size*1.67f;c.sprite("marker_"+t.name().toLowerCase(java.util.Locale.ROOT)+"_"+state,new Rect(x+i*cell-(plate-size)/2,y-(plate-size)/2,plate,plate),-1);
                c.fitted(o.code(),t==Theme.BF6?Face.HEADING:Face.TEXT,t==Theme.BF1?12:14,new Rect(x+i*cell,y,size,size),col,Align.CENTER);
            }
        }
    }
    private static void equipment(Canvas c,Theme t,State d,float x,float y,float width,float h) {
        int count=d.equipment.size();if(count==0)return;float w=width/count;
        for(int i=0;i<count;i++){Equipment e=d.equipment.get(i);Rect r=equipmentRect(t,i,count);
            c.rect(r.x(),r.y(),r.w(),r.h(),0x43121c24);c.rect(r.x(),r.y()+r.h()-1,r.w(),1,0x887f9297);
            if(t==Theme.BF2042)c.fitted(e.label,Face.TEXT,15,new Rect(r.x()+7,y+1,r.w()-14,22),0xff98b4ba,Align.LEFT);
            c.item(e.index,new Rect(r.x()+9,y+(t==Theme.BF2042?23:6),r.w()-18,t==Theme.BF1?36:42),0xffc6d4d6);
            if(t!=Theme.BF1)c.fitted(e.name,Face.TEXT,15,new Rect(r.x()+7,y+h-26,r.w()-14,23),0xffd1d9da,Align.CENTER);
        }
    }
    private static void classRow(Canvas c,Theme t,State d,float x,float y,int color){
        String[] keys={"assault","support","engineer","scout"};
        for(int i=0;i<4;i++){boolean active=keys[i].equals(d.classKey);Rect r=classChoice(t,d.classKey,i);float w=r.w(),h=r.h();
            String icon=(t==Theme.BF6?"bf6_class_":t==Theme.BF1&&!keys[i].equals("engineer")?"bf1_class_":"class_")+keys[i];
            c.rect(r.x(),r.y(),w,h,active?0xffd4dee0:0xb00c151b);c.sprite(icon,new Rect(r.x()+(t==Theme.BF6?16:10),r.y()+h/2-14,28,28),active?0xff102329:color);
            if(active&&t!=Theme.BF6)c.fitted(d.className,Face.HEADING,20,new Rect(r.x()+44,r.y(),w-49,h),0xff102329,Align.LEFT);
            c.rect(r.x(),r.y()+h,w,1,color);}
    }
    private static void help(Canvas c,float x,float y,int color){String[] keys={"滚轮","左键","双击","Alt"},rows={"缩放战场","选择出生点","确认部署","切换目标"};for(int i=0;i<rows.length;i++){Rect key=new Rect(x,y+i*43+3,34,27);c.rect(key.x(),key.y(),key.w(),key.h(),0xb1bacbd3);c.fitted(keys[i],Face.HEADING,14,key,0xff122633,Align.CENTER);c.fitted(rows[i],Face.TEXT,20,new Rect(x+48,y+i*43,320,33),color,Align.LEFT);}}
    private static void gauge(Canvas c,Gauge g,float x,float y,float w,float h,int color){c.rect(x,y,w,h,0x35000000|(color&0xffffff));if(g.fraction()>=0)c.rect(x,y,w*g.fraction(),h,color);}
    private static void outline(Canvas c,Rect r,int color,float size){c.rect(r.x(),r.y(),r.w(),size,color);c.rect(r.x(),r.y()+r.h()-size,r.w(),size,color);c.rect(r.x(),r.y(),size,r.h(),color);c.rect(r.x()+r.w()-size,r.y(),size,r.h(),color);}
    private static void corners(Canvas c,Rect r,int color){for(int dx:new int[]{0,1})for(int dy:new int[]{0,1}){float x=r.x()+dx*r.w(),y=r.y()+dy*r.h();c.line(x,y,x+(dx==0?22:-22),y,1,color);c.line(x,y,x,y+(dy==0?22:-22),1,color);}}
}
