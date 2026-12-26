package org.mods.gd656killicon.client.profile;

import java.util.Locale;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import org.mods.gd656killicon.client.gui.theme.*;
import org.mods.gd656killicon.profile.BattlefieldProfile;
import org.mods.gd656killicon.profile.WeaponServiceStars;
import static org.mods.gd656killicon.profile.BattlefieldProfile.*;
import static org.mods.gd656killicon.client.gui.theme.BattlefieldPovLayout.*;
import static org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.*;

/** Independent theme compositions in the lobby's 960 x 450 logical viewport. */
public final class ProfileLayout {
    public enum Section { OVERVIEW("概览"),STATS("生涯统计"),WEAPONS("武器表现"),HONORS("荣誉"),BATTLES("最近对局"); public final String label;Section(String label){this.label=label;} }
    public interface Canvas extends BattlefieldDeploymentLayout.Canvas {
        void avatar(Identity id,Rect r);void soldier(Rect r);void weapon(String id,Rect r);void honor(String id,Rect r);
        String weaponName(String id);String honorName(String id);
    }
    private static final int WHITE=0xffecece3,MUTED=0xffa5b9bd,TEAL=0xff34ffe1;
    private static final DateTimeFormatter DATE=DateTimeFormatter.ofPattern("MM.dd  HH:mm").withZone(ZoneId.systemDefault());
    private ProfileLayout() {}
    /** Shared native/preview button pixels; the caller supplies the current custom-color palette. */
    public static void button(BattlefieldDeploymentLayout.Canvas c,Theme theme,BattlefieldUiTheme.Palette p,String label,Rect r,boolean active,boolean highlighted,boolean selected){
        boolean lit=active&&(highlighted||selected);int rule=lit?p.accent():p.line();
        c.rect(r.x(),r.y(),r.w(),r.h(),lit?p.selection():p.panel());
        c.rect(r.x(),r.y()+r.h()-1,r.w(),1,rule);
        if(theme!=Theme.BF1){c.rect(r.x(),r.y(),r.w(),1,rule);c.rect(r.x(),r.y(),1,r.h(),rule);c.rect(r.x()+r.w()-1,r.y(),1,r.h(),rule);}
        c.fitted(label,Face.TEXT,11,new Rect(r.x()+5,r.y(),r.w()-10,r.h()),!active?p.muted():lit?p.onSelection():p.text(),Align.CENTER);
        if(selected)c.rect(r.x(),r.y()+r.h()-2,r.w(),2,p.accent());
    }
    public static Rect sectionBox(Theme t,Section s){return t==Theme.BF1?new Rect(32,254+s.ordinal()*29,174,25):new Rect(t==Theme.BF6?310+s.ordinal()*120:32+s.ordinal()*132,65,t==Theme.BF6?112:124,27);}
    public static int pages(Section s,History h){int n=s==Section.WEAPONS?h.weapons().size():s==Section.HONORS?h.honors().size():s==Section.BATTLES?h.battles().size():0;return Math.max(1,(n+5)/6);}
    public static void render(Canvas c,Theme t,Identity id,Career d,History h,Section section,int page,boolean editing,String state){
        int accent=t==Theme.BF2042?TEAL:WHITE;
        c.rect(16,5,928,432,t==Theme.BF2042?0xc7071b21:t==Theme.BF1?0x8f161d20:0x98080e12);
        c.text(t==Theme.BF2042?"玩家资料":"服役档案",t==Theme.BF1?Face.LIGHT:Face.HEADING,27,32,14,accent,Align.LEFT);c.line(32,53,928,53,.6f,0x7093a3a7);
        if(editing)editor(c,t,id,d);
        else {
            if(t==Theme.BF1){c.avatar(id,new Rect(32,77,48,48));c.fitted(id==null?"":id.accountName(),Face.TEXT,11,new Rect(91,88,116,25),MUTED,Align.LEFT);c.fitted(id==null?"读取玩家资料":id.label(),Face.HEADING,17,new Rect(32,132,174,26),WHITE,Align.LEFT);c.line(223,75,223,397,.6f,0x7093a3a7);
                if(d!=null){rank(c,d.level(),new Rect(39,169,36,45));c.text(BattlefieldProfile.rank(d.level()),Face.LIGHT,22,95,178,WHITE,Align.LEFT);progress(c,d,new Rect(32,226,174,3),WHITE);}
            }else if(t==Theme.BF6)identity(c,id,new Rect(32,72,42,42),new Rect(86,70,214,30),20,WHITE);
            if(section==Section.OVERVIEW){switch(t){case BF1->bf1(c,d,h);case BF2042->bf2042(c,id,d,h);case BF6->bf6(c,d,h);}}
            else detail(c,t,d,h,section,page);
        }
        String message=state==null?"":state;if(message.isBlank()&&!h.issue().isBlank())message=h.issue();
        if(!message.isBlank())c.fitted(message,Face.TEXT,11,new Rect(33,415,890,20),WHITE,Align.LEFT);
    }
    private static void identity(Canvas c,Identity id,Rect avatar,Rect name,float size,int color){
        c.avatar(id,avatar);c.fitted(id==null?"读取玩家资料":id.label(),Face.HEADING,size,name,color,Align.LEFT);
        c.fitted(id==null?"":id.accountName(),Face.TEXT,10,new Rect(name.x(),name.y()+name.h(),name.w(),18),MUTED,Align.LEFT);
    }
    private static void bf1(Canvas c,Career d,History h){
        c.soldier(new Rect(240,100,208,288));c.text("服役表现",Face.TEXT,11,475,79,MUTED,Align.LEFT);
        if(d!=null){float size=groupSize(c,31,new float[]{132,132,132},number(d.kills()),ratio(d),wins(d));metric(c,"击杀",number(d.kills()),475,104,132,size,WHITE);metric(c,"击杀 / 死亡",ratio(d),621,104,132,size,WHITE);metric(c,"胜率",wins(d),767,104,132,size,WHITE);}
        featureWeapon(c,h,new Rect(475,176,426,113),WHITE);featureHonors(c,h,new Rect(475,305,426,77),WHITE);c.text("656  /  服役记录",Face.TEXT,10,240,393,MUTED,Align.LEFT);
    }
    private static void bf2042(Canvas c,Identity id,Career d,History h){
        c.rect(720,112,208,285,0xc005252c);identity(c,id,new Rect(734,125,38,38),new Rect(782,122,134,28),17,TEAL);
        c.soldier(new Rect(745,175,156,175));c.line(734,351,914,351,1,TEAL);
        if(d!=null)c.text("LV "+number(d.level())+"   "+BattlefieldProfile.rank(d.level()),Face.TEXT,13,734,365,TEAL,Align.LEFT);
        c.text("军衔进度",Face.TEXT,12,32,114,TEAL,Align.LEFT);
        if(d!=null){rank(c,d.level(),new Rect(37,150,47,62));c.fitted(number(d.totalXp()),Face.NUMBER,41,new Rect(106,139,232,48),TEAL,Align.LEFT);c.text("累计经验",Face.TEXT,10,108,193,MUTED,Align.LEFT);progress(c,d,new Rect(32,229,306,4),TEAL);}
        featureWeapon(c,h,new Rect(374,114,314,130),TEAL);c.line(32,274,688,274,.6f,0x806b9c9c);
        if(d!=null){float size=groupSize(c,29,new float[]{88,88,82},number(d.kills()),wins(d),number(d.revives()));metric(c,"击杀",number(d.kills()),32,293,88,size,TEAL);metric(c,"胜率",wins(d),148,293,88,size,TEAL);metric(c,"救援",number(d.revives()),264,293,82,size,TEAL);}
        featureHonors(c,h,new Rect(374,294,314,88),TEAL);
    }
    private static void bf6(Canvas c,Career d,History h){
        c.line(302,121,302,397,.6f,0x7093a3a7);c.line(612,121,612,397,.6f,0x7093a3a7);
        if(d!=null){float size=groupSize(c,27,new float[]{130,114,130,114},number(Math.round(d.score())),number(d.kills()),ratio(d),number(d.revives()));c.text("生涯累计",Face.TEXT,10,32,143,MUTED,Align.LEFT);metric(c,"得分",number(Math.round(d.score())),32,166,130,size,WHITE);metric(c,"击杀",number(d.kills()),177,166,114,size,WHITE);metric(c,"击杀 / 死亡",ratio(d),32,230,130,size,WHITE);metric(c,"救援",number(d.revives()),177,230,114,size,WHITE);rank(c,d.level(),new Rect(35,314,39,51));c.text(BattlefieldProfile.rank(d.level()),Face.TEXT,16,88,321,WHITE,Align.LEFT);progress(c,d,new Rect(88,354,198,3),WHITE);}
        c.soldier(new Rect(324,118,266,278));featureWeapon(c,h,new Rect(635,123,277,120),WHITE);c.text("最近战局",Face.TEXT,11,635,270,MUTED,Align.LEFT);
        if(h.battles().isEmpty())empty(c,"完成对局后显示战绩",new Rect(635,303,277,56));
        else for(int i=0;i<Math.min(2,h.battles().size());i++){var b=h.battles().get(i);float y=299+i*46;c.fitted(b.map(),Face.TEXT,13,new Rect(635,y,185,22),WHITE,Align.LEFT);c.text(outcome(b.outcome()),Face.TEXT,11,911,y+3,b.outcome().equals("VICTORY")?0xff9ce6bb:MUTED,Align.RIGHT);c.text(b.kills()+" K  /  "+b.deaths()+" D",Face.NUMBER,11,635,y+24,MUTED,Align.LEFT);}
    }
    private static void detail(Canvas c,Theme t,Career d,History h,Section section,int page){
        float x=t==Theme.BF1?250:32,w=t==Theme.BF1?665:880;int accent=t==Theme.BF2042?TEAL:WHITE;c.text(section.label,Face.HEADING,20,x,119,accent,Align.LEFT);
        if(section==Section.STATS){
            if(d==null)return;String[][] m={{"累计得分",number(Math.round(d.score()))},{"击杀",number(d.kills())},{"击杀 / 死亡",ratio(d)},{"死亡",number(d.deaths())},{"助攻",number(d.assists())},{"救援",number(d.revives())},{"完成对局",number(d.matches())},{"胜率",wins(d)},{"有效游玩",d.activeMinutes()<0?"—":String.format(Locale.ROOT,"%.1f h",d.activeMinutes()/60)}};
            float size=29;for(String[] metric:m)size=Math.min(size,fitNumber(c,metric[1],29,w/3-22));
            for(int i=0;i<m.length;i++){float px=x+i%3*w/3,py=165+i/3*70;metric(c,m[i][0],m[i][1],px,py,w/3-22,size,accent);c.line(px,py+64,px+w/3-22,py+64,.5f,0x455e787d);}c.text("胜  "+number(d.wins())+"     负  "+number(d.losses())+"     平  "+number(d.draws()),Face.TEXT,12,x,390,accent,Align.LEFT);return;
        }
        if(section==Section.WEAPONS||section==Section.HONORS){
            if(section==Section.WEAPONS)c.fitted("每100击杀1星 · 上限100星",Face.TEXT,10,new Rect(x+w-270,118,270,24),MUTED,Align.RIGHT);
            var values=section==Section.WEAPONS?h.weapons():h.honors();
            if(values.isEmpty()){empty(c,section==Section.WEAPONS?"在战场中完成枪械击杀后积累武器表现":"获得荣誉后在这里收藏",new Rect(x,184,w,76));return;}
            for(int i=0;i<6&&page*6+i<values.size();i++){var v=values.get(page*6+i);float y=155+i*39;c.line(x,y+36,x+w,y+36,.5f,0x455e787d);c.text(String.format(Locale.ROOT,"%02d",page*6+i+1),Face.NUMBER,12,x,y+11,MUTED,Align.LEFT);
                if(section==Section.WEAPONS)c.weapon(v.id(),new Rect(x+30,y,86,33));else c.honor(v.id(),new Rect(x+40,y,48,33));
                c.fitted(section==Section.WEAPONS?c.weaponName(v.id()):c.honorName(v.id()),Face.TEXT,15,new Rect(x+132,y,w-(section==Section.WEAPONS?384:258),34),accent,Align.LEFT);
                if(section==Section.WEAPONS)serviceStars(c,v.count(),new Rect(x+w-240,y+8,72,22),accent);
                c.fitted(v.count()+(section==Section.WEAPONS?" 击杀":" 次"),Face.NUMBER,16,new Rect(x+w-156,y,156,34),accent,Align.RIGHT);}
        }else{
            if(h.battles().isEmpty()){empty(c,"完成对局后显示最近 20 场战绩",new Rect(x,184,w,76));return;}
            c.text("地图 / 时间",Face.TEXT,10,x,149,MUTED,Align.LEFT);c.text("结果",Face.TEXT,10,x+w*.48f,149,MUTED,Align.LEFT);c.text("击杀 / 死亡 / 助攻 / 救援",Face.TEXT,10,x+w*.59f,149,MUTED,Align.LEFT);c.text("得分",Face.TEXT,10,x+w,149,MUTED,Align.RIGHT);
            for(int i=0;i<6&&page*6+i<h.battles().size();i++){var b=h.battles().get(page*6+i);float y=171+i*36;c.fitted(b.map(),Face.TEXT,13,new Rect(x,y,w*.45f,19),accent,Align.LEFT);c.text(DATE.format(Instant.ofEpochMilli(b.time()))+" · "+b.seconds()/60+" 分钟",Face.TEXT,9,x,y+19,MUTED,Align.LEFT);c.text(outcome(b.outcome()),Face.TEXT,12,x+w*.48f,y+6,accent,Align.LEFT);c.text(b.kills()+" / "+b.deaths()+" / "+b.assists()+" / "+b.revives(),Face.NUMBER,13,x+w*.59f,y+6,accent,Align.LEFT);c.text(number(Math.round(b.score())),Face.NUMBER,14,x+w,y+6,accent,Align.RIGHT);c.line(x,y+34,x+w,y+34,.5f,0x455e787d);}
        }
        c.text((page+1)+" / "+pages(section,h),Face.NUMBER,10,x,398,MUTED,Align.LEFT);
    }
    private static void featureWeapon(Canvas c,History h,Rect r,int color){
        c.rect(r.x(),r.y(),r.w(),r.h(),0x5d031116);c.text("常用武器",Face.TEXT,10,r.x()+10,r.y()+8,MUTED,Align.LEFT);
        if(h.weapons().isEmpty()){empty(c,"枪械击杀后积累表现",new Rect(r.x()+10,r.y()+40,r.w()-20,32));return;}
        var v=h.weapons().get(0);serviceStars(c,v.count(),new Rect(r.x()+r.w()-77,r.y()+3,67,22),color);c.weapon(v.id(),new Rect(r.x()+12,r.y()+28,r.w()-24,r.h()-66));c.fitted(c.weaponName(v.id()),Face.TEXT,15,new Rect(r.x()+10,r.y()+r.h()-30,r.w()-126,24),color,Align.LEFT);c.fitted(v.count()+" 击杀",Face.NUMBER,12,new Rect(r.x()+r.w()-110,r.y()+r.h()-30,100,24),color,Align.RIGHT);
    }
    public static void serviceStars(BattlefieldDeploymentLayout.Canvas c,long kills,Rect box,int color){
        float size=Math.min(15,box.h()),cx=box.x()+size/2,cy=box.y()+box.h()/2;
        for(int i=0;i<10;i++){double a=Math.toRadians(-90+i*36),b=Math.toRadians(-90+(i+1)*36);float r=i%2==0?size/2:size*.21f,s=(i+1)%2==0?size/2:size*.21f;c.line(cx+(float)Math.cos(a)*r,cy+(float)Math.sin(a)*r,cx+(float)Math.cos(b)*s,cy+(float)Math.sin(b)*s,1,color);}
        c.fitted(Integer.toString(WeaponServiceStars.count(kills)),Face.NUMBER,box.h()*.65f,new Rect(box.x()+size+4,box.y(),box.w()-size-4,box.h()),color,Align.LEFT);
    }
    private static void featureHonors(Canvas c,History h,Rect r,int color){
        c.text("已获荣誉",Face.TEXT,10,r.x(),r.y(),MUTED,Align.LEFT);if(h.honors().isEmpty()){empty(c,"在战场中赢得你的第一项荣誉",new Rect(r.x(),r.y()+23,r.w(),40));return;}
        float w=r.w()/Math.min(3,h.honors().size());for(int i=0;i<Math.min(3,h.honors().size());i++){var v=h.honors().get(i);float x=r.x()+i*w;c.honor(v.id(),new Rect(x+3,r.y()+18,40,37));c.fitted(c.honorName(v.id()),Face.TEXT,10,new Rect(x+50,r.y()+19,w-55,27),color,Align.LEFT);c.text("× "+v.count(),Face.NUMBER,11,x+50,r.y()+49,MUTED,Align.LEFT);}
    }
    private static void editor(Canvas c,Theme t,Identity id,Career d){
        identity(c,id,new Rect(40,94,80,80),new Rect(40,190,262,44),25,t==Theme.BF2042?TEAL:WHITE);if(d!=null){rank(c,d.level(),new Rect(43,282,45,58));c.text(BattlefieldProfile.rank(d.level()),Face.TEXT,18,104,291,WHITE,Align.LEFT);}
        c.line(330,83,330,391,.6f,0x7093a3a7);c.text("显示 ID",Face.HEADING,15,370,176,WHITE,Align.LEFT);c.rect(370,203,510,28,0xe209151a);c.line(370,231,880,231,1,t==Theme.BF2042?TEAL:WHITE);c.text("当前服务器禁用显示ID",Face.TEXT,11,370,241,MUTED,Align.LEFT);c.text("头像",Face.HEADING,15,370,275,WHITE,Align.LEFT);c.text("图床图片直链 · 审核后公开显示",Face.TEXT,11,370,331,MUTED,Align.LEFT);
    }
    private static void empty(Canvas c,String text,Rect r){c.fitted(text,Face.TEXT,13,r,MUTED,Align.LEFT);}
    private static float fitNumber(org.mods.gd656killicon.client.gui.theme.BattlefieldPovLayout.Canvas c,String value,float size,float width){return Math.min(size,size*width/Math.max(1,c.textWidth(value,Face.NUMBER,size)));}
    private static float groupSize(Canvas c,float size,float[] widths,String... values){float result=size;for(int i=0;i<values.length;i++)result=Math.min(result,fitNumber(c,values[i],size,widths[i]));return result;}
    private static void metric(Canvas c,String title,String value,float x,float y,float w,float size,int color){c.text(title,Face.TEXT,11,x,y,MUTED,Align.LEFT);c.text(value,Face.NUMBER,size,x,y+18+(42-size)/2,color,Align.LEFT);}
    private static String ratio(Career d){return d.deaths()<0?"—":d.deaths()==0?number(d.kills()):String.format(Locale.ROOT,"%.2f",d.kills()/(double)d.deaths());}
    private static String wins(Career d){return d.matches()<=0?"—":String.format(Locale.ROOT,"%.1f%%",100.0*d.wins()/d.matches());}
    private static String outcome(String key){return switch(key){case "VICTORY"->"胜利";case "DEFEAT"->"落败";case "DRAW"->"平局";default->"已结束";};}
    private static void progress(BattlefieldDeploymentLayout.Canvas c,Career d,Rect bar,int color){
        if(d.level()<0)return;c.rect(bar.x(),bar.y(),bar.w(),bar.h(),0xff354447);float value=d.nextLevelXp()==0?1:Math.max(0,Math.min(1,d.levelXp()/(float)d.nextLevelXp()));c.rect(bar.x(),bar.y(),bar.w()*value,bar.h(),color);c.text(d.nextLevelXp()==0?"已达等级上限":d.levelXp()+" / "+d.nextLevelXp()+" XP",Face.NUMBER,11,bar.x(),bar.y()+11,color,Align.LEFT);
    }
    /** One neutral rank insignia across all themes. */
    public static void rank(BattlefieldDeploymentLayout.Canvas c,int level,Rect r){
        int color=0xffe5e6d7;float x=r.x(),y=r.y(),w=r.w(),h=r.h();c.line(x,y+8,x+w/2,y,1.5f,color);c.line(x+w/2,y,x+w,y+8,1.5f,color);c.line(x,y+8,x,y+h*.75f,1.5f,color);c.line(x+w,y+8,x+w,y+h*.75f,1.5f,color);c.line(x,y+h*.75f,x+w/2,y+h,1.5f,color);c.line(x+w,y+h*.75f,x+w/2,y+h,1.5f,color);
        int chevrons=level<0?0:1+(Math.max(0,level)/10)%3;for(int i=0;i<chevrons;i++){float cy=y+h*.17f+i*h*.075f;c.line(x+w*.13f,cy+h*.06f,x+w/2,cy,2,color);c.line(x+w/2,cy,x+w*.87f,cy+h*.06f,2,color);}String number=number(level);float size=fitNumber(c,number,w*.33f,w-8);c.text(number,Face.NUMBER,size,x+w/2,y+h*.48f+(h*.36f-size)/2,color,Align.CENTER);
    }
    private static String number(long value){return value<0?"—":Long.toString(value);}
}
