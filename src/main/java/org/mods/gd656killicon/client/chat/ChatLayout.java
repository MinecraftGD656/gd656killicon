package org.mods.gd656killicon.client.chat;

import org.mods.gd656killicon.client.gui.theme.BattlefieldPovLayout;
import static org.mods.gd656killicon.client.gui.theme.BattlefieldPovLayout.Rect;
import static org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.*;

/** Themed surroundings for the native rich-chat lines and input. */
public final class ChatLayout {
    public interface Canvas extends BattlefieldPovLayout.Canvas {
        default int background(int color){return color;}
        default int frame(int color){return color;}
        default int content(int color){return color;}
    }
    public record NativeTransform(float x,float y,float scale,int capacity) {
        public double inverseX(double value){return (value-x)/scale;}
        public double inverseY(double value){return (value-y)/scale;}
    }
    private ChatLayout() {}
    public static Rect bounds(Theme t){return switch(t){case BF1->new Rect(36,148,650,248);case BF2042->new Rect(34,146,700,282);case BF6->new Rect(36,150,620,266);};}
    public static NativeTransform transform(Theme t,int guiHeight,int nativeWidth,double nativeScale,int lineHeight){
        return transform(t,bounds(t),1,guiHeight,nativeWidth,nativeScale,lineHeight);
    }
    public static NativeTransform transform(Theme t,Rect r,float fontScale,int guiHeight,int nativeWidth,double nativeScale,int lineHeight){
        float s=(float)Math.max(.01,nativeScale),factor=Math.min(2.2f,(bounds(t).w()-32)/(nativeWidth+12*s))*fontScale;
        float baseline=(float)Math.floor((guiHeight-40)/s)*s;
        return new NativeTransform(r.x()+16-4*s*factor,r.y()+r.h()-22-baseline*factor,factor,Math.max(1,(int)((r.h()-68)/(lineHeight*s*factor))));
    }
    public static void frame(Canvas c,Theme t,boolean focused,float visibleHeight){
        frame(c,t,bounds(t),focused,visibleHeight);
    }
    public static void frame(Canvas c,Theme t,Rect base,boolean focused,float visibleHeight){
        if(!focused)return;float height=Math.min(base.h(),Math.max(48,visibleHeight+28));Rect r=new Rect(base.x(),base.y()+base.h()-height,base.w(),height);int ink=BattlefieldPovLayout.ink(t);
        if(t==Theme.BF1){
            c.line(r.x()+8,r.y()+r.h()-19,r.x()+r.w()-8,r.y()+r.h()-19,1,c.frame(0x38e7e8e1));
            c.text("Enter  发送    Esc  关闭",Face.TEXT,12,r.x()+12,r.y()+r.h()-15,c.content(ink),Align.LEFT);
        }else if(t==Theme.BF2042){
            c.line(r.x()+8,r.y()+r.h()-19,r.x()+r.w()-8,r.y()+r.h()-19,1,c.frame(0x4434ffe1));
            c.text("Enter  发送    Esc  关闭",Face.TEXT,12,r.x()+12,r.y()+r.h()-15,c.content(ink),Align.LEFT);
        }else{
            c.text("Enter  发送    Esc  关闭",Face.TEXT,13,r.x()+12,r.y()+r.h()-16,c.content(ink),Align.LEFT);
        }
    }
    /** Coordinates are the native chat row coordinates, already inside its original pose. */
    public static void row(Canvas c,Theme t,float x,float y,float w,float h,int nativeColor){
        int alpha=nativeColor>>>24;
        if(t==Theme.BF2042)c.rect(x,y,.5f,h,c.frame((alpha<<24)|0x34ffe1));
        else if(t==Theme.BF6)c.line(x,y+1,x,y+h-1,.7f,c.frame((Math.min(230,alpha+70)<<24)|0xdbe5eb));
    }
    public static String channel(String text,boolean conquest){
        if(text.startsWith("/"))return "命令";
        if(!conquest)return "聊天";
        String value=text.toLowerCase(java.util.Locale.ROOT);
        if(value.startsWith("@t"))return "组队";
        if(value.startsWith("@r")||value.startsWith("!")||value.startsWith("！"))return "房间";
        if(value.startsWith("@"))return "全服";
        return "默认频道";
    }
}
