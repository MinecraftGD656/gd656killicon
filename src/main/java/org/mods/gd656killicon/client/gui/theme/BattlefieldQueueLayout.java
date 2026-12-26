package org.mods.gd656killicon.client.gui.theme;

import static org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.*;
import static org.mods.gd656killicon.client.gui.theme.BattlefieldPovLayout.Rect;

/** Pre-match room status supplied by the existing Conquest QUEUE packet. */
public final class BattlefieldQueueLayout {
    public record Data(String room,String status,int campA,int maxA,int campB,int maxB,int seconds,boolean guide) {}
    public interface Canvas extends BattlefieldPovLayout.Canvas {
        default int background(int color){return color;}
        default int frame(int color){return color;}
        default int content(int color){return color;}
    }
    private BattlefieldQueueLayout() {}
    public static boolean visible(String room,String scoreMethod){return room!=null&&!room.isBlank()&&!room.equals("-")&&"QUEUE".equalsIgnoreCase(scoreMethod);}
    public static Rect bounds(Theme t){return switch(t){case BF1->new Rect(670,24,580,138);case BF2042->new Rect(610,24,700,110);case BF6->new Rect(640,24,640,112);};}
    public static void render(Canvas c,Theme t,Data d){
        Rect r=bounds(t);int ink=BattlefieldPovLayout.ink(t),ally=BattlefieldPovLayout.ally(t),enemy=BattlefieldPovLayout.enemy(t);
        String status=d.status()==null||d.status().isBlank()||d.status().equals("-")?"等待匹配":d.status();
        String seconds=d.seconds()>0?Integer.toString(d.seconds()):"—";
        if(t==Theme.BF1){
            c.rect(r.x(),r.y(),r.w(),r.h(),c.background(0x5a101519));
            fit(c,status,Face.LIGHT,24,new Rect(r.x()+18,r.y()+10,r.w()-36,28),ink,Align.CENTER);
            c.line(r.x()+40,r.y()+48,r.x()+r.w()/2-58,r.y()+48,1,c.frame(0x90dfdfd5));
            c.line(r.x()+r.w()/2+58,r.y()+48,r.x()+r.w()-40,r.y()+48,1,c.frame(0x90dfdfd5));
            c.text(seconds,Face.NUMBER,35,r.x()+r.w()/2,r.y()+41,c.content(ink),Align.CENTER);
            fit(c,"阵营 A  "+d.campA()+" / "+d.maxA(),Face.TEXT,16,new Rect(r.x()+24,r.y()+87,220,22),ally,Align.LEFT);
            fit(c,"阵营 B  "+d.campB()+" / "+d.maxB(),Face.TEXT,16,new Rect(r.x()+336,r.y()+87,220,22),enemy,Align.RIGHT);
            if(d.guide())c.text("1  配装指南 · 右键打开",Face.TEXT,14,r.x()+r.w()/2,r.y()+116,c.content(0xffc8ccc5),Align.CENTER);
        }else if(t==Theme.BF2042){
            c.rect(r.x(),r.y(),r.w(),r.h(),c.background(0x9006242a));c.rect(r.x(),r.y(),4,r.h(),c.frame(0xff34ffe1));
            fit(c,status,Face.TEXT,24,new Rect(r.x()+20,r.y()+13,505,30),ink,Align.LEFT);
            fit(c,d.room(),Face.NUMBER,13,new Rect(r.x()+20,r.y()+49,305,18),0xffa4cbc9,Align.LEFT);
            c.text(seconds,Face.NUMBER,48,r.x()+r.w()-20,r.y()+10,c.content(ink),Align.RIGHT);
            c.line(r.x()+20,r.y()+77,r.x()+r.w()-20,r.y()+77,1,c.frame(0x6058d8c3));
            c.text("A  "+d.campA()+" / "+d.maxA(),Face.NUMBER,16,r.x()+20,r.y()+88,c.content(ally),Align.LEFT);
            c.text("B  "+d.campB()+" / "+d.maxB(),Face.NUMBER,16,r.x()+200,r.y()+88,c.content(enemy),Align.LEFT);
            if(d.guide())c.text("1  配装指南 · 右键打开",Face.TEXT,14,r.x()+r.w()-20,r.y()+89,c.content(0xffcae8df),Align.RIGHT);
        }else{
            c.rect(r.x(),r.y(),r.w(),r.h(),c.background(0xa1101a21));
            c.rect(r.x()+r.w()-110,r.y(),110,r.h(),c.background(0x8b34424a));
            fit(c,status,Face.HEADING,23,new Rect(r.x()+20,r.y()+12,490,29),ink,Align.LEFT);
            c.text(seconds,Face.NUMBER,43,r.x()+r.w()-55,r.y()+24,c.content(ink),Align.CENTER);
            c.line(r.x()+20,r.y()+51,r.x()+510,r.y()+51,1,c.frame(0x708ea4b0));
            c.text("A  "+d.campA()+" / "+d.maxA(),Face.NUMBER,17,r.x()+20,r.y()+64,c.content(ally),Align.LEFT);
            c.text("B  "+d.campB()+" / "+d.maxB(),Face.NUMBER,17,r.x()+208,r.y()+64,c.content(enemy),Align.LEFT);
            if(d.guide())c.text("1  配装指南 · 右键打开",Face.TEXT,13,r.x()+20,r.y()+92,c.content(0xffb9c5cc),Align.LEFT);
        }
    }
    private static void fit(Canvas c,String text,Face face,float size,Rect r,int color,Align align){
        var result=BattlefieldTextFit.fit(text,size,r.w(),(value,pixels)->c.textWidth(value,face,pixels));
        c.text(result.value(),face,result.size(),align==Align.LEFT?r.x():align==Align.RIGHT?r.x()+r.w():r.x()+r.w()/2,r.y(),c.content(color),align);
    }
}
