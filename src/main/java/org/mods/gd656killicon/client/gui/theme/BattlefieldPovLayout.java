package org.mods.gd656killicon.client.gui.theme;

import java.util.List;
import org.mods.gd656killicon.client.hud.BattlefieldHudConfig.Module;
import java.util.Locale;
import static org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.*;

/** Three original POV compositions, with real MC slots and status extensions. 1920x1080 reference space. */
public final class BattlefieldPovLayout {
    private static String focusCode;
    private static Objective focusObjective;
    private static float focusReveal;
    private static long focusFrame;
    public record Rect(float x,float y,float w,float h) {}
    public record Slot(int index,String name,int count,boolean empty,boolean selected,String ammo) { public Slot(int index,String name,int count,boolean empty,boolean selected){this(index,name,count,empty,selected,"");} }
    public record Weapon(String name,String loaded,String reserve,String fireMode,boolean overheated) {}
    public record Member(String name,String role,Float health,Float maximum,boolean self,Boolean alive) {
        public Member(String name,String role,Float health,Float maximum,boolean self){this(name,role,health,maximum,self,null);}
    }
    public record Data(String player,float health,float maximum,int food,int armor,List<Slot> slots,Weapon weapon,
                       Match match,boolean inMatch,String focus,List<Member> squad,String squadName,boolean deploying,int deploySeconds) {}
    public interface Canvas {
        void rect(float x,float y,float w,float h,int color);
        void line(float x,float y,float x2,float y2,float thickness,int color);
        void text(String value,Face face,float size,float x,float y,int color,Align align);
        void item(int slot,Rect bounds,int tint);
        default void panel(float x,float y,float w,float h,int color){rect(x,y,w,h,color);}
        default void frame(float x,float y,float w,float h,int color){rect(x,y,w,h,color);}
        default void rule(float x,float y,float x2,float y2,float thickness,int color){line(x,y,x2,y2,thickness,color);}
        default Canvas module(Theme theme,Module module){return this;}
        default void beginSkew(float shear,float pivotX){}
        default void endSkew(){}
        default String teamName(boolean friendly){return "";}
        default float weaponUpperOffset(){return 0;}
        default void quad(float ax,float ay,float bx,float by,float cx,float cy,float dx,float dy,int color){
            float[] xs={ax,bx,cx,dx},ys={ay,by,cy,dy};float min=Math.min(Math.min(ay,by),Math.min(cy,dy)),max=Math.max(Math.max(ay,by),Math.max(cy,dy));
            for(float y=(float)Math.ceil(min);y<max;y++){
                float left=Float.POSITIVE_INFINITY,right=Float.NEGATIVE_INFINITY;
                for(int i=0;i<4;i++){int j=(i+1)%4;if((ys[i]<=y+.5f&&ys[j]>y+.5f)||(ys[j]<=y+.5f&&ys[i]>y+.5f)){float x=xs[i]+(y+.5f-ys[i])*(xs[j]-xs[i])/(ys[j]-ys[i]);left=Math.min(left,x);right=Math.max(right,x);}}
                if(left<=right)rect(left,y,right-left,1,color);
            }
        }
        default float textWidth(String value,Face face,float size){return value.length()*size*.6f;}
        default void glowText(String value,Face face,float size,float x,float y,int color,Align align){text(value,face,size,x,y,color,align);}
        default void shadowText(String value,Face face,float size,float x,float y,int color,Align align){text(value,face,size,x+1,y+1,(color&0xff000000)|0x091418,align);text(value,face,size,x,y,color,align);}
        default void veil(Rect r,int tint,float feather){rect(r.x(),r.y(),r.w(),r.h(),tint);}
        default void hairline(Rect r,int color){stroke(r,color,1);}
        default void stroke(Rect r,int color,float screenPx){
            frame(r.x(),r.y(),r.w(),screenPx,color);frame(r.x(),r.y()+r.h()-screenPx,r.w(),screenPx,color);
            frame(r.x(),r.y(),screenPx,r.h(),color);frame(r.x()+r.w()-screenPx,r.y(),screenPx,r.h(),color);
        }
        default float bleedX(){return 0;}
        default void material(Rect r,int tint){}
        default boolean mapVisible(){return true;}
        default boolean matchVisible(){return true;}
        default boolean focusVisible(){return true;}
        default boolean squadVisible(){return true;}
        default boolean statusVisible(){return true;}
        default boolean inventoryVisible(){return true;}
        default Rect mapBounds(Theme theme){return map(theme);}
    }
    private BattlefieldPovLayout() {}
    public static int ally(Theme theme){return theme==Theme.BF2042?0xff26ffe4:theme==Theme.BF1?0xff5b92c7:0xff71ecfc;}
    public static int enemy(Theme theme){return theme==Theme.BF2042?0xffff6a4c:theme==Theme.BF1?0xffbc514b:0xffff8365;}
    public static int ink(Theme theme){return theme==Theme.BF2042?0xff34ffe1:theme==Theme.BF6?0xffc3d1d8:0xffe7e8e1;}
    public static Rect map(Theme theme){return switch(theme){case BF6->new Rect(32,792,255,255);case BF2042->new Rect(45,809,221,221);case BF1->new Rect(42,835,195,195);};}

    public static void render(Canvas c,Theme t,Data d) {
        int color=ink(t);
        if(d.inMatch){if(c.matchVisible())match(d.deploying?c:c.module(t,Module.MATCH),t,d);if(!d.deploying&&c.focusVisible())focus(c.module(t,Module.FOCUS),t,d);}
        if(d.deploying){deployment(c,t,d);return;}
        Rect map=c.mapBounds(t);
        if(d.inMatch&&c.mapVisible()){
            Canvas skin=c.module(t,Module.MINIMAP);
            if(t==Theme.BF1){for(int i=0;i<64;i++){double a=i*Math.PI/32,b=(i+1)*Math.PI/32;float radius=map.w/2; skin.rule(map.x+radius+(float)Math.cos(a)*radius,map.y+radius+(float)Math.sin(a)*radius,map.x+radius+(float)Math.cos(b)*radius,map.y+radius+(float)Math.sin(b)*radius,1,0x68d5d9cc);}}
            else {skin.hairline(map,t==Theme.BF2042?0x9948f5d3:0x709db2bb);skin.frame(map.x,map.y,map.w,1.5f,t==Theme.BF2042?0xa548f5d3:0x90c3d2da);}
        }
        if(c.squadVisible())squad(c.module(t,Module.SQUAD),t,d,map(t));
        if(c.statusVisible())switch(t){case BF6->bf6(c,d);case BF2042->bf2042(c,d);case BF1->bf1(c,d);}
    }

    private static void match(Canvas c,Theme t,Data d) {
        org.mods.gd656killicon.client.hud.BattlefieldMatchHudLayout.render(c,t,d.match,d.deploying);
    }
    private static void focus(Canvas c,Theme t,Data d){
        Match m=d.match;Objective target=null;
        if(d.focus!=null&&!d.focus.isBlank())for(Objective o:m.objectives())if(o.code().equals(d.focus)){target=o;break;}
        float reveal=advanceFocusReveal(target);Objective o=target!=null?target:focusObjective;
        if(o==null||reveal<=.002f)return;
        Camp self=m.leftIsCampB()?Camp.B:Camp.A;
        float amount=Math.max(0,Math.min(1,o.fraction()));
        float y=(t==Theme.BF2042?147:t==Theme.BF6?186:148)-(1-reveal)*16;
        int white=withAlpha(ink(t),reveal);
        var shape=BattlefieldObjectiveIcon.shape(amount>=.999f,o.progressCamp()==self,false);
        BattlefieldObjectiveIcon.render(c,shape,960,y,48,o.code(),amount,org.mods.gd656killicon.client.hud.BattlefieldMatchHudLayout.pushColor(o,m,t),reveal);
        if(c instanceof BattlefieldDeploymentLayout.Canvas fit)fit.fitted(o.name(),Face.HEADING,21,new Rect(820,y+33,280,33),white,Align.CENTER);
        else c.shadowText(o.name(),Face.HEADING,21,960,y+37,white,Align.CENTER);
        c.shadowText(focusStatus(o,self),Face.TEXT,17,960,y+66,white,Align.CENTER);
        if(showsCounts(o,self))countBar(c,t,o,self,960,y+85,reveal);
    }
    private static void countBar(Canvas c,Theme t,Objective o,Camp self,float cx,float top,float reveal){
        int mine=self==Camp.B?o.campBCount():o.campACount(),theirs=self==Camp.B?o.campACount():o.campBCount(),total=Math.max(1,mine+theirs);
        float width=168,height=5,left=cx-width/2,mineW=width*Math.max(0,Math.min(total,mine))/total;
        c.rect(left,top,width,height,withAlpha(1427117080,reveal));
        if(mineW>0)c.rect(left,top,mineW,height,withAlpha(ally(t),reveal));
        if(mineW<width)c.rect(left+mineW,top,width-mineW,height,withAlpha(enemy(t),reveal));
        if(mine>0&&theirs>0)c.rect(left+mineW-.5f,top,1,height,withAlpha(-871690220,reveal));
    }
    private static String focusStatus(Objective o,Camp self){
        Camp owner=o.owner();int mine=self==Camp.B?o.campBCount():o.campACount(),theirs=self==Camp.B?o.campACount():o.campBCount();
        if(mine>=0&&theirs>=0){
            if(mine==theirs)return "持平中";
            if(o.fraction()>=1&&owner==self&&theirs<=0)return "已控制";
            return mine>theirs?"占领中":"丢失中";
        }
        if((owner==Camp.A||owner==Camp.B)&&o.fraction()>=1)return owner==self?"已控制":"丢失中";
        if(o.driving()==self)return "占领中";
        return o.driving()==Camp.A||o.driving()==Camp.B?"丢失中":"持平中";
    }
    private static boolean showsCounts(Objective o,Camp self){return o.campACount()>=0&&o.campBCount()>=0&&(self==Camp.B?o.campACount():o.campBCount())>0;}
    private static float advanceFocusReveal(Objective target){
        long now=System.nanoTime();float step=focusFrame==0?0:(now-focusFrame)/3.0e8f;focusFrame=now;
        if(target!=null){focusCode=target.code();focusObjective=target;}
        float delta=Math.min(1,Math.max(0,step));focusReveal=Math.max(0,Math.min(1,focusReveal+(target!=null?delta:-delta)));
        float inverted=1-focusReveal;return 1-inverted*inverted*inverted;
    }
    private static int withAlpha(int color,float alpha){return Math.round((color>>>24)*Math.max(0,Math.min(1,alpha)))<<24|color&0xffffff;}
    private static int objectiveColor(Objective o,Match m,Theme t){
        if(o.owner()==Camp.A)return m.leftIsCampB()?enemy(t):ally(t);
        if(o.owner()==Camp.B)return m.leftIsCampB()?ally(t):enemy(t);
        return 0xffc2cac8;
    }
    public static void marker(Canvas c,Theme t,float x,float y,float radius,String code,int color,boolean friendly,float progress) {
        marker(c,t,x,y,radius,code,color,friendly,progress,false);
    }
    public static void marker(Canvas c,Theme t,float x,float y,float radius,String code,int color,boolean friendly,float progress,boolean deployment) {
        if(c instanceof BattlefieldDeploymentLayout.Canvas skin){
            int red=color>>16&255,green=color>>8&255,blue=color&255;
            String state=Math.abs(red-green)<30&&Math.abs(green-blue)<30?"neutral":friendly?"friendly":"enemy";
            float pad=radius*1.67f;skin.sprite((deployment?"marker_":"marker_world_")+t.name().toLowerCase(Locale.ROOT)+"_"+state,new Rect(x-pad,y-pad,pad*2,pad*2),(color&0xff000000)|0xffffff);
        }else if(t==Theme.BF6&&friendly){
            for(int i=0;i<32;i++){double a=i*Math.PI/16,b=(i+1)*Math.PI/16;c.line(x+(float)Math.cos(a)*radius,y+(float)Math.sin(a)*radius,x+(float)Math.cos(b)*radius,y+(float)Math.sin(b)*radius,1.5f,color);}
        }else{c.line(x,y-radius,x+radius,y,1.5f,color);c.line(x+radius,y,x,y+radius,1.5f,color);c.line(x,y+radius,x-radius,y,1.5f,color);c.line(x-radius,y,x,y-radius,1.5f,color);}
        if(code!=null&&!code.isBlank()&&c instanceof BattlefieldDeploymentLayout.Canvas crisp)crisp.fitted(code,t==Theme.BF6?Face.HEADING:t==Theme.BF2042?Face.NUMBER:Face.TEXT,Math.max(14,radius*.94f),new Rect(x-radius,y-radius,radius*2,radius*2),color,Align.CENTER);
        else if(code!=null&&!code.isBlank())c.text(code,Face.TEXT,Math.max(12,radius),x,y-radius*.65f,color,Align.CENTER);
        if(progress>=0&&progress<1)c.rect(x-radius,y+radius+4,2*radius*progress,2,color);
    }

    private static void bf6(Canvas c,Data d) {
        int white=ink(Theme.BF6);
        Canvas health=c.module(Theme.BF6,Module.HEALTH);
        float playerX=311,playerY=1008;
        health.veil(new Rect(298,995,296,77),0x52121c22,24);
        label(health,d.player,Face.HEADING,20,new Rect(playerX,playerY,275,25),white);
        int hp=d.health<=d.maximum*.25f?0xffff705e:0xffd8e4c3;
        health.panel(playerX,1040,191,5,0x60091114);health.rect(playerX,1040,191*ratio(d.health,d.maximum),5,hp);
        health.shadowText(number(d.health)+" / "+number(d.maximum),Face.TEXT,13,586,1034,hp,Align.RIGHT);
        health.shadowText("饱食 "+d.food+" / 20",Face.TEXT,12,playerX,1055,white,Align.LEFT);
        health.shadowText("护甲 "+d.armor,Face.TEXT,12,586,1055,white,Align.RIGHT);
        c=c.module(Theme.BF6,Module.STATUS);
        float right=1885,y=948;
        Weapon gun=d.weapon;
        if(c.inventoryVisible())for(int i=2;i<5;i++)slot(c,d.slots.get(i),new Rect(1443+(i-2)*65,y+1,61,64),Theme.BF6,false);
        c.panel(1665,y,224,64,0xa809080e);
        weaponBrackets(c,new Rect(1665,y,224,64),white,9);
        int primary=d.slots.get(1).selected()?1:0;
        Slot active=d.slots.stream().filter(Slot::selected).findFirst().orElse(d.slots.get(primary));
        c.item(active.index(),new Rect(1681,y+17,82,34),white);
        text(c,Integer.toString(active.index()+1),Face.TEXT,10,1670,y+4,0x9fc3d1d8);
        numberIn(c,gun==null?"—":gun.loaded,Face.HEADING,32,new Rect(1768,y+9,61,43),white);
        numberIn(c,gun==null?"—":"/"+gun.reserve,Face.TEXT,14,new Rect(1833,y+7,49,22),white);
        if(c.inventoryVisible()){
            slot(c,d.slots.get(1-primary),new Rect(1665,1014,224,29),Theme.BF6,true);
            for(int i=5;i<9;i++)slot(c,d.slots.get(i),new Rect(1432+(i-5)*58,1047,53,25),Theme.BF6,true);
        }
        if(gun!=null)c.shadowText(gun.fireMode,Face.TEXT,12,1885,924,0xdcc3d1d8,Align.RIGHT);
    }
    private static void bf2042(Canvas c,Data d) {
        int teal=ink(Theme.BF2042),green=0xff70ed47;
        Canvas health=c.module(Theme.BF2042,Module.HEALTH);
        c=c.module(Theme.BF2042,Module.STATUS);
        float upper=c.weaponUpperOffset();
        c.veil(new Rect(1408,821+upper,477,122-upper),0x4516413f,54);
        float x=1433,y=943;
        Weapon gun=d.weapon;String ammo=gun==null?"—":padAmmo(gun.loaded);
        int zeros=0;while(zeros<ammo.length()-1&&ammo.charAt(zeros)=='0')zeros++;
        if(zeros>0){float w=c.textWidth(ammo,Face.LIGHT,40);c.glowText(ammo.substring(0,zeros),Face.LIGHT,40,1778-w,860+upper,0x9034ffe1,Align.LEFT);c.glowText(ammo.substring(zeros),Face.LIGHT,40,1778,860+upper,teal,Align.RIGHT);}
        else c.glowText(ammo,Face.LIGHT,40,1778,860+upper,teal,Align.RIGHT);
        c.line(1793,864+upper,1793,910+upper,1,0x8055ddc3);
        c.glowText(gun==null?"—":gun.reserve,Face.TEXT,20,1860,881+upper,teal,Align.RIGHT);
        if(gun!=null){c.shadowText(gun.name,Face.TEXT,14,1861,833+upper,teal,Align.RIGHT);c.shadowText(gun.fireMode,Face.TEXT,15,1500,881+upper,teal,Align.LEFT);}
        symbol(health,"armor",new Rect(1627,920,14,16),0xff6eabd8);health.shadowText(Integer.toString(d.armor),Face.NUMBER,15,1647,920,0xff6eabd8,Align.LEFT);
        symbol(health,"health",new Rect(1724,920,14,16),green);health.shadowText(number(d.health)+" / "+number(d.maximum),Face.NUMBER,16,1862,920,green,Align.RIGHT);
        if(d.armor>0)health.rect(x,936,430*Math.min(1,d.armor/20f),2,0xff6eabd8);
        health.panel(x,939,430,4,0x5040c7ba);health.rect(x,939,430*ratio(d.health,d.maximum),4,green);
        float[] widths={118,124,62,62,64};float cursor=x;
        if(c.inventoryVisible()){
            for(int i=0;i<5;i++){slot(c,d.slots.get(i),new Rect(cursor,y,widths[i]-3,62),Theme.BF2042,false);cursor+=widths[i];}
            for(int i=5;i<9;i++)slot(c,d.slots.get(i),new Rect(x+(i-5)*66,1044,61,23),Theme.BF2042,true);
        }
        c.shadowText("饱食 "+d.food+" / 20",Face.TEXT,14,1862,1048,teal,Align.RIGHT);
    }
    private static void bf1(Canvas c,Data d) {
        int white=ink(Theme.BF1);
        Canvas health=c.module(Theme.BF1,Module.HEALTH);
        c=c.module(Theme.BF1,Module.STATUS);
        float upper=c.weaponUpperOffset();
        c.veil(new Rect(1628,920+upper,280,56),0x45171713,30);
        health.veil(new Rect(1650,972,244,69),0x45171713,28);
        if(c.inventoryVisible())for(int i=0;i<4;i++)slot(c,d.slots.get(i),new Rect(1776,740+i*46+upper,110,41),Theme.BF1,true);
        Weapon gun=d.weapon;
        c.text(gun==null?"—":gun.loaded,Face.TEXT,34,1782,932+upper,white,Align.RIGHT);
        c.text("/ "+(gun==null?"—":gun.reserve),Face.TEXT,23,1884,941+upper,white,Align.RIGHT);
        if(gun!=null)c.text(gun.fireMode,Face.TEXT,12,1668,942+upper,white,Align.LEFT);
        status(health,d,1668,988,216,Theme.BF1);
        if(c.inventoryVisible())for(int i=4;i<9;i++)slot(c,d.slots.get(i),new Rect(1640+(i-4)*50,1045,45,27),Theme.BF1,true);
    }
    private static void status(Canvas c,Data d,float x,float y,float width,Theme t) {
        int white=ink(t),health=d.health<=d.maximum*.25f?0xffff705e:t==Theme.BF1?0xffe7e8e1:0xffd8e4c3;
        text(c,"+",Face.TEXT,18,x,y-13,health);
        c.text(number(d.health)+" / "+number(d.maximum),Face.NUMBER,18,x+width,y-15,health,Align.RIGHT);
        c.panel(x,y+11,width,5,0x6b0a1315);c.rect(x,y+11,width*ratio(d.health,d.maximum),5,health);
        text(c,"饱食 "+d.food+" / 20",Face.TEXT,14,x,y+23,white);
        c.text("护甲 "+d.armor,Face.TEXT,14,x+width,y+23,white,Align.RIGHT);
    }
    private static void slot(Canvas c,Slot s,Rect r,Theme t,boolean compact) {
        int ink=ink(t),selected=t==Theme.BF2042?0xef34ffe1:t==Theme.BF1?0xa0e0ded3:0xb009080e;
        c.panel(r.x,r.y,r.w,r.h,s.selected?selected:t==Theme.BF2042?0x87034443:t==Theme.BF1?0x261a1714:0x9c09080e);
        int color=s.selected?(t==Theme.BF2042?0xff063334:t==Theme.BF1?0xff231b17:ink):ink;
        if(t==Theme.BF6&&!compact){for(int corner=0;corner<4;corner++){float px=r.x+(corner%2==0?7:r.w-7),py=r.y+(corner<2?7:r.h-7);c.line(px-2,py-2,px+2,py+2,1,0x354b4e59);c.line(px-2,py+2,px+2,py-2,1,0x354b4e59);}}
        Rect itemBox=t==Theme.BF6&&compact&&r.w>100?new Rect(r.x+43,r.y+3,51,r.h-6):t==Theme.BF1&&r.w<60?new Rect(r.x+14,r.y+3,r.w-17,r.h-6):new Rect(r.x+(compact?18:7),r.y+5,r.w-(compact?35:14),r.h-(compact?10:24));
        c.item(s.index,itemBox,color);
        if(t==Theme.BF6&&r.y<1040){
            Rect key=new Rect(compact?r.x-25:r.x+r.w/2-10,compact?r.y+3:r.y+r.h+6,19,21);symbol(c,"keycap",key,0xffd9e4e8);
            if(c instanceof BattlefieldDeploymentLayout.Canvas fit)fit.fitted(Integer.toString(s.index+1),Face.TEXT,14,key,0xff14242c,Align.CENTER);
        }else if(t==Theme.BF1&&r.y<1000){Rect key=new Rect(r.x+r.w-19,r.y+11,15,18);c.hairline(key,color);if(c instanceof BattlefieldDeploymentLayout.Canvas fit)fit.fitted(Integer.toString(s.index+1),Face.TEXT,13,key,color,Align.CENTER);}
        else if(t==Theme.BF2042&&!compact)c.shadowText(Integer.toString(s.index+1),Face.TEXT,16,r.x+r.w/2,r.y+r.h+3,ink,Align.CENTER);
        else text(c,Integer.toString(s.index+1),Face.NUMBER,compact?12:14,r.x+4,r.y+(compact?4:r.h-19),color);
        String amount=!s.ammo.isBlank()?s.ammo:s.count>1?Integer.toString(s.count):"";
        if(!amount.isBlank()&&t!=Theme.BF1)numberIn(c,amount,t==Theme.BF6?Face.HEADING:Face.NUMBER,compact?13:12,new Rect(r.x+r.w*.46f,r.y+(t==Theme.BF6&&!compact?3:r.h-19),r.w*.54f-5,17),color);
        if(t==Theme.BF6){if(s.selected)corners(c,r,ink,6);}
        else if(t==Theme.BF2042)c.frame(r.x,r.y,r.w,1,s.selected?ink:0x546caaab);
    }
    private static void squad(Canvas c,Theme t,Data d,Rect map) {
        if(d.squad.isEmpty())return;
        var members=d.squad.stream().filter(m->t!=Theme.BF6||!m.self).toList();
        if(members.isEmpty())return;
        int visible=Math.min(members.size(),t==Theme.BF6?3:t==Theme.BF1?5:4);
        float x=t==Theme.BF1?map.x:map.x+map.w+24;
        float row=t==Theme.BF1?27:t==Theme.BF2042?45:60;
        float y=t==Theme.BF1?map.y-19-visible*row:map.y+(t==Theme.BF6?40:18);
        int green=t==Theme.BF2042?0xff71f746:0xffc2e59a;
        if(!d.squadName.isBlank())c.shadowText("小队 "+d.squadName+(members.size()>visible?"  +"+(members.size()-visible):""),Face.TEXT,11,x,y-19,0xccd1dec7,Align.LEFT);
        for(int index=0;index<visible;index++) {
            Member member=members.get(index);boolean dead=Boolean.FALSE.equals(member.alive);
            int color=dead?0xff8d9b9e:member.self?ink(t):green;
            String role=switch(member.role.toLowerCase(Locale.ROOT)){case "assault"->"assault";case "engineer"->"engineer";case "recon","scout"->"scout";case "support","medic"->"support";default->"";};
            float icon=t==Theme.BF2042?32:20,nameX=x+icon+8,nameWidth=t==Theme.BF1?204:213;
            if(t==Theme.BF2042)c.panel(x,y,icon,icon,0xb0092728);
            String roleIcon=t==Theme.BF6?"bf6_class_"+role:t==Theme.BF1&&!role.equals("engineer")?"bf1_class_"+(member.role.equalsIgnoreCase("medic")?"medic":role):"class_"+role;
            if(!role.isEmpty())symbol(c,roleIcon,new Rect(x+1,y+2,icon-2,icon-2),color);
            label(c,member.name,Face.TEXT,16,new Rect(nameX,y,nameWidth,22),color);
            if(dead)c.shadowText("阵亡",Face.TEXT,11,t==Theme.BF1?nameX+nameWidth+8:nameX,t==Theme.BF1?y+5:y+24,color,Align.LEFT);
            else if(member.health!=null&&member.maximum!=null){
                float barX=t==Theme.BF2042?x:nameX,barY=y+(t==Theme.BF1?22:t==Theme.BF2042?34:27),barWidth=t==Theme.BF2042?icon:t==Theme.BF1?90:105;
                c.panel(barX,barY,barWidth,2,0x70081112);c.rect(barX,barY,barWidth*ratio(member.health,member.maximum),2,green);
            }else if(t!=Theme.BF1)c.shadowText("—",Face.TEXT,11,nameX,y+24,0xabb9c8bc,Align.LEFT);
            y+=row;
        }
    }
    private static void deployment(Canvas c,Theme t,Data d) {
        int ink=ink(t);String name=t==Theme.BF1?"DEPLOY":t==Theme.BF2042?"部署":"DEPLOYMENT";
        if(t==Theme.BF1)c.text(name,Face.LIGHT,49,960,67,ink,Align.CENTER);
        else {text(c,name,Face.HEADING,32,38,44,ink);text(c,d.match.mode(),Face.TEXT,17,40,89,ink);}
        if(t==Theme.BF6)c.rect(0,1009,1180,71,0xc00a1115);else fullBleed(c,1009,71,t==Theme.BF2042?0xe005252c:0xc00a1115);
        text(c,d.deploySeconds>0?"部署准备  "+d.deploySeconds+"s":"选择出生点",Face.HEADING,22,40,1025,ink);
        text(c,"左键选择 · 双击部署 · 左 Alt 切换目标",Face.TEXT,16,430,1031,ink);
    }
    private static void gauge(Canvas c,Gauge g,float x,float y,float w,float h,int color){c.panel(x,y,w,h,0x586b787c);if(g.fraction()>=0)c.rect(x,y,w*g.fraction(),h,color);}
    public static void fullBleed(Canvas c,float y,float h,int color){float bleed=c.bleedX();c.rect(-bleed,y,1920+2*bleed,h,color);}
    private static String padAmmo(String value){return value.matches("[0-9]{1,2}")?"0".repeat(3-value.length())+value:value;}
    private static void symbol(Canvas c,String name,Rect r,int color){if(c instanceof BattlefieldDeploymentLayout.Canvas skin)skin.sprite(name,r,color);}
    private static void corners(Canvas c,Rect r,int color,float arm){float w=1.5f;for(int dx:new int[]{0,1})for(int dy:new int[]{0,1}){float x=r.x+(dx==0?0:r.w-arm),y=r.y+(dy==0?0:r.h-w);c.frame(x,y,arm,w,color);c.frame(r.x+(dx==0?0:r.w-w),r.y+(dy==0?w:r.h-arm),w,arm-w,color);}}
    private static void weaponBrackets(Canvas c,Rect r,int color,float arm){float w=1.5f;c.frame(r.x,r.y,w,r.h,color);c.frame(r.x+r.w-w,r.y,w,r.h,color);for(int side=0;side<2;side++)for(int end=0;end<2;end++)c.frame(r.x+(side==0?w:r.w-arm),r.y+(end==0?0:r.h-w),arm-w,w,color);}
    private static void numberIn(Canvas c,String value,Face face,float size,Rect r,int color){float width=c.textWidth(value,face,size),actual=size*Math.min(1,r.w()/Math.max(1,width));c.text(value,face,actual,r.x()+r.w(),r.y()+(r.h()-actual)/2,color,Align.RIGHT);}
    private static void label(Canvas c,String value,Face face,float size,Rect r,int color){var fit=BattlefieldTextFit.fit(value,size,r.w(),(text,pixels)->c.textWidth(text,face,pixels));c.shadowText(fit.value(),face,fit.size(),r.x(),r.y()+(r.h()-fit.size())/2,color,Align.LEFT);}
    private static void outline(Canvas c,Rect r,int color,float line){c.frame(r.x,r.y,r.w,line,color);c.frame(r.x,r.y+r.h-line,r.w,line,color);c.frame(r.x,r.y,line,r.h,color);c.frame(r.x+r.w-line,r.y,line,r.h,color);}
    private static void text(Canvas c,String text,Face face,float size,float x,float y,int color){c.text(text,face,size,x,y,color,Align.LEFT);}
    private static String number(float n){return Math.abs(n-Math.round(n))<.01?Integer.toString(Math.round(n)):String.format(Locale.ROOT,"%.1f",n);}
    private static float ratio(float n,float maximum){return maximum>0?Math.max(0,Math.min(1,n/maximum)):0;}
}
