package org.mods.gd656killicon.client.downed;

import java.util.UUID;
import static org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.*;
import static org.mods.gd656killicon.client.gui.theme.BattlefieldPovLayout.*;
import static org.mods.gd656killicon.client.downed.DownedTimeline.*;

/** Three source-specific death compositions in the shared 1920 x 1080 reference space. */
public final class DownedLayout {
    public interface Canvas extends org.mods.gd656killicon.client.gui.theme.BattlefieldDeploymentLayout.Canvas {
        void weapon(String id, String name, Rect box, int tint);
        void avatar(UUID id, String name, Rect box, int tint);
        default int background(int color) { return color; }
        default int frame(int color) { return color; }
        default int content(int color) { return color; }
    }
    private DownedLayout() {}
    public static Rect bounds(Theme theme) {
        return switch (theme) {
            case BF1 -> new Rect(40,780,1840,276);
            case BF2042 -> new Rect(24,780,1872,276);
            case BF6 -> new Rect(520,700,1360,350);
        };
    }
    public static void render(Canvas c, Theme theme, Frame frame) {
        if (frame == null) return;
        switch (theme) {
            case BF1 -> bf1(c,frame);
            case BF2042 -> bf2042(c,frame);
            case BF6 -> bf6(c,frame);
        }
    }
    private static void bf1(Canvas c, Frame f) {
        Snapshot s=f.state();int white=ink(c,0xffeeeee7,f),muted=ink(c,0xffb7c0bf,f),red=ink(c,0xffdd6559,f);
        c.rect(40,902,1840,154,bg(c,0x9e151d20,f));c.line(40,902,1880,902,1,edge(c,0x99d3d6ce,f));
        var a=s.attacker();
        if(!a.name().isBlank()||!a.cause().isBlank()) {
            c.avatar(a.id(),a.name(),new Rect(66,933,74,74),white);
            label(c,a.name().isBlank()?"死因":s.rescuable()?"击倒者":"击杀者",Face.TEXT,15,166,921,muted);
            fit(c,a.name().isBlank()?a.cause():a.name(),Face.TEXT,27,new Rect(166,945,435,38),white,Align.LEFT);
            fit(c,a.name().isBlank()?"":attackerDetails(a),Face.TEXT,16,new Rect(166,994,435,26),red,Align.LEFT);
        } else label(c,status(s),Face.LIGHT,28,68,940,white);
        c.line(628,925,628,1029,1,edge(c,0x4ae4e4df,f));
        weapon(c,s,new Rect(666,935,454,69),new Rect(666,1005,454,28),white,f);
        c.line(1152,925,1152,1029,1,edge(c,0x4ae4e4df,f));
        label(c,status(s),Face.LIGHT,23,1191,929,white);
        label(c,f.seconds()<0?"准备重新部署":f.seconds()+" 秒",Face.TEXT,18,1191,969,muted);
        meter(c,1191,1006,645,3,s.rescuable()?s.remainingTicks()/600f:0,white,edge(c,0x44e8e8de,f));
        if(s.rescuable()) {
            label(c,"附近救援者",Face.TEXT,16,58,782,muted);
            rescuers(c,s,58,810,590,white,muted,true,f);
            control(c,s,1440,863,430,white,muted,f);
            label(c,s.phase()==Phase.GIVING_UP?"等待部署":s.callingForHelp()?"正在呼救":"鼠标左键  呼救",Face.TEXT,19,642,861,white);
        }
    }
    private static void bf2042(Canvas c, Frame f) {
        Snapshot s=f.state();int mint=ink(c,0xffb7f6ea,f),white=ink(c,0xffe2eee8,f),orange=ink(c,0xffff4938,f);
        // The bottom-edge action strip and orange centre timer follow the 2021-12-21 footage.
        c.rect(24,1015,1872,41,bg(c,0xbd091b20,f));
        c.rect(24,1015,364,41,bg(c,0x875d7478,f));c.rect(1488,1015,408,41,bg(c,0x875d7478,f));
        c.text(s.phase()==Phase.GIVING_UP?"等待部署":s.rescuable()?(s.callingForHelp()?"正在呼救":"鼠标左键  请求救援"):"等待重新部署",Face.TEXT,18,48,1027,mint,Align.LEFT);
        c.text(s.phase()==Phase.REVIVING?"正在被急救":s.phase()==Phase.GIVING_UP?"已放弃救援":s.rescuable()?s.giveUpKey()+"  长按跳过救援":f.seconds()<0?"准备重新部署":"重新部署  "+f.seconds()+" 秒",Face.TEXT,18,1874,1027,mint,Align.RIGHT);
        if(s.rescuable()) {
            ring(c,960,929,36,1,edge(c,0x665c6d6e,f),2.5f);
            ring(c,960,929,36,Math.max(0,s.remainingTicks()/600f),orange,3.5f);
            c.text(Integer.toString(f.seconds()),Face.NUMBER,28,960,915,orange,Align.CENTER);
            if(s.giveUpProgress()>0)ring(c,960,929,43,s.giveUpProgress(),white,2);
            label(c,status(s),Face.TEXT,16,960,983,mint,Align.CENTER);
            rescuers(c,s,1510,806,362,mint,ink(c,0xff99b9b0,f),false,f);
        }
        var a=s.attacker();
        if(!a.name().isBlank()||!a.cause().isBlank()) {
            c.rect(44,850,624,142,bg(c,0xb0071d22,f));
            c.rect(44,850,624,29,bg(c,0xb21d4547,f));
            label(c,a.name().isBlank()?"死因":s.rescuable()?"击倒者":"击杀者",Face.TEXT,15,59,856,orange);
            c.avatar(a.id(),a.name(),new Rect(60,895,58,58),white);
            fit(c,a.name().isBlank()?a.cause():a.name(),Face.TEXT,23,new Rect(132,894,258,33),white,Align.LEFT);
            fit(c,a.name().isBlank()?"":attackerDetails(a),Face.TEXT,14,new Rect(132,942,258,26),orange,Align.LEFT);
            weapon(c,s,new Rect(407,889,242,59),new Rect(407,955,242,25),mint,f);
        }
    }
    private static void bf6(Canvas c, Frame f) {
        Snapshot s=f.state();int white=ink(c,0xffdce7eb,f),muted=ink(c,0xffa5bcc7,f),blue=ink(c,0xff8adef8,f);
        if(s.rescuable()) {
            int heart=s.phase()==Phase.REVIVING?ink(c,0xffb5e690,f):white;
            ring(c,960,806,39,1,edge(c,0x8cdce7eb,f),1.5f);
            ring(c,960,806,39,1-s.giveUpProgress(),heart,2.2f);
            float[] xs={929,944,950,960,968,978,990},ys={806,806,789,821,798,806,806};
            for(int i=0;i<xs.length-1;i++)c.line(xs[i],ys[i],xs[i+1],ys[i+1],3.8f,heart);
            c.text(s.phase()==Phase.GIVING_UP?"等待部署":s.callingForHelp()?"正在呼救":"请求救援  鼠标左键",Face.TEXT,20,874,795,white,Align.RIGHT);
            label(c,s.phase()==Phase.REVIVING?"正在被急救":s.phase()==Phase.GIVING_UP?"已放弃救援":s.giveUpKey()+"  跳过（长按）",Face.TEXT,20,1042,795,white);
            c.text(s.phase()==Phase.REVIVING?"救援进行中":s.callingForHelp()?"＋ 已请求救援 ＋":"附近救援者",Face.TEXT,19,960,862,white,Align.CENTER);
            c.text(f.seconds()+" 秒",Face.NUMBER,16,960,1026,muted,Align.CENTER);
            rescuers(c,s,554,905,812,white,muted,true,f);
        } else {
            c.text("阵亡",Face.HEADING,34,960,826,white,Align.CENTER);
            c.text(f.seconds()<0?"准备重新部署":"重新部署  "+f.seconds()+" 秒",Face.NUMBER,19,960,877,muted,Align.CENTER);
        }
        var a=s.attacker();
        if(!a.name().isBlank()||!a.cause().isBlank()) {
            c.rect(1522,716,358,302,bg(c,0xa10b141b,f));c.line(1522,716,1880,716,4,edge(c,0xffd6e4e6,f));
            c.rect(1522,740,358,63,bg(c,0x91758a8d,f));
            c.avatar(a.id(),a.name(),new Rect(1536,750,42,42),white);
            fit(c,a.name().isBlank()?a.cause():a.name(),Face.TEXT,22,new Rect(1590,747,270,32),white,Align.LEFT);
            label(c,a.name().isBlank()?"死因":s.rescuable()?"击倒者":"击杀者",Face.TEXT,14,1590,781,muted);
            weapon(c,s,new Rect(1548,831,303,112),new Rect(1548,961,303,28),white,f);
            fit(c,a.name().isBlank()?"":attackerDetails(a),Face.TEXT,14,new Rect(1538,1027,326,22),blue,Align.RIGHT);
        }
    }
    private static void weapon(Canvas c,Snapshot s,Rect picture,Rect name,int color,Frame f) {
        var a=s.attacker();
        if(!a.weaponId().isBlank()) c.weapon(a.weaponId(),a.weaponName(),picture,color);
        if(!a.weaponName().isBlank())fit(c,a.weaponName(),Face.TEXT,19,name,color,Align.LEFT);
        if(a.weaponKills()>=0){
            String starCount=Integer.toString(org.mods.gd656killicon.profile.WeaponServiceStars.count(a.weaponKills()));
            float starWidth=Math.max(54,21+c.textWidth(starCount,Face.NUMBER,9.75f));
            Rect stars=new Rect(name.x(),name.y()+name.h(),starWidth,15);
            org.mods.gd656killicon.client.profile.ProfileLayout.serviceStars(c,a.weaponKills(),stars,color);
            fit(c,a.weaponKills()+" 次击杀",Face.TEXT,11,new Rect(stars.x()+starWidth+10,stars.y(),name.w()-starWidth-10,16),color,Align.LEFT);
        }
    }
    public static String attackerDetails(Attacker a){
        String value=a.cause();
        if(a.maximum()>0)value+=(value.isBlank()?"":" · ")+"生命 "+number(a.health())+"/"+number(a.maximum());
        if(a.level()>=0)value+=(value.isBlank()?"":" · ")+"LV "+a.level();return value;
    }
    private static String number(float value){return value==(int)value?Integer.toString((int)value):String.format(java.util.Locale.ROOT,"%.1f",value);}
    private static void rescuers(Canvas c,Snapshot s,float x,float y,float width,int white,int muted,boolean columns,Frame f) {
        if(!columns)label(c,"附近救援者",Face.TEXT,16,x,y,muted);
        if(s.rescuers().isEmpty()) { label(c,"30 米内暂无救援者",Face.TEXT,18,x,y+28,muted);return; }
        for(int i=0;i<s.rescuers().size();i++) {
            var r=s.rescuers().get(i);float col=columns?i%2:0,row=columns?i/2:i;
            float left=x+col*width/2,top=y+(columns?0:27)+row*33,w=columns?width/2-18:width;
            int color=ink(c,r.squadMate()?0xffb1dc80:0xff9bdcf3,f);
            fit(c,r.distance()+" 米  "+r.name(),Face.TEXT,18,new Rect(left,top,w,29),color,Align.LEFT);
            if(columns)c.line(left,top+30,left+w,top+30,1,edge(c,0x314f626b,f));
        }
    }
    private static void control(Canvas c,Snapshot s,float x,float y,float width,int white,int muted,Frame f) {
        String text=s.phase()==Phase.REVIVING?"正在被急救":s.phase()==Phase.GIVING_UP?"已放弃救援":s.giveUpKey()+"  长按放弃救援";
        c.text(text,Face.TEXT,19,x+width,y,white,Align.RIGHT);
        meter(c,x,y+29,width,2,s.giveUpProgress(),white,edge(c,0x66717676,f));
    }
    public static String status(Snapshot s) {
        return switch(s.phase()) {case REVIVING->"正在被急救";case GIVING_UP->"已放弃救援";case DEAD->"阵亡";default->"等待救援";};
    }
    private static void meter(Canvas c,float x,float y,float width,float height,float progress,int color,int track) {c.rect(x,y,width,height,track);c.rect(x,y,width*clamp(progress),height,color);}
    private static void ring(Canvas c,float x,float y,float radius,float fraction,int color,float thickness) {
        int count=64;float end=count*clamp(fraction);
        for(int i=0;i<end;i++) {double a=-Math.PI/2+i*2*Math.PI/count,b=-Math.PI/2+Math.min(i+1,end)*2*Math.PI/count;c.line(x+(float)Math.cos(a)*radius,y+(float)Math.sin(a)*radius,x+(float)Math.cos(b)*radius,y+(float)Math.sin(b)*radius,thickness,color);}
    }
    private static void fit(Canvas c,String value,Face face,float size,Rect r,int color,Align align) {
        var fit=org.mods.gd656killicon.client.gui.theme.BattlefieldTextFit.fit(value,size,r.w(),(text,pixels)->c.textWidth(text,face,pixels));
        c.text(fit.value(),face,fit.size(),align==Align.RIGHT?r.x()+r.w():align==Align.CENTER?r.x()+r.w()/2:r.x(),r.y()+(r.h()-fit.size())*.5f,color,align);
    }
    private static void label(Canvas c,String text,Face face,float size,float x,float y,int color) {label(c,text,face,size,x,y,color,Align.LEFT);}
    private static void label(Canvas c,String text,Face face,float size,float x,float y,int color,Align align) {c.text(text,face,size,x,y,color,align);}
    private static int alpha(int color,float a) {return ((Math.round((color>>>24)*clamp(a)))<<24)|(color&0xffffff);}
    private static int ink(Canvas c,int color,Frame f) {return alpha(c.content(color),f.entrance());}
    private static int edge(Canvas c,int color,Frame f) {return alpha(c.frame(color),f.entrance());}
    private static int bg(Canvas c,int color,Frame f) {return alpha(c.background(color),f.entrance());}
}
