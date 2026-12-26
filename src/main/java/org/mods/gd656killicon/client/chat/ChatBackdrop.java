package org.mods.gd656killicon.client.chat;

import static org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.Theme;
import static org.mods.gd656killicon.client.gui.theme.BattlefieldPovLayout.Rect;

/** One continuous frosted surface for the native visible chat lines. */
public final class ChatBackdrop {
    private ChatBackdrop() {}
    public static float nativeFade(int age,boolean focused){if(focused)return 1;float value=Math.max(0,Math.min(1,(1-age/200f)*10));return value*value;}
    public static Rect bounds(Theme theme,float visibleHeight,boolean focused){
        return bounds(ChatLayout.bounds(theme),visibleHeight,focused);
    }
    public static Rect bounds(Rect base,float visibleHeight,boolean focused){
        float bottom=base.y()+base.h()-(focused?0:18),height=Math.min(base.h(),visibleHeight+(focused?28:8));
        return new Rect(base.x(),bottom-height,base.w(),height);
    }
    public static int glass(Theme theme,float nativeBackground,float fade){return alpha(switch(theme){case BF1->0xd4a8b0b5;case BF2042->0xe087b1b1;case BF6->0xe8a4b2bc;},nativeBackground*fade);}
    public static int shade(Theme theme,float nativeBackground,float fade){return alpha(switch(theme){case BF1->0x6f151a1c;case BF2042->0x98061b21;case BF6->0xb20c141a;},nativeBackground*fade);}
    public static float feather(Theme theme){return theme==Theme.BF1?2:theme==Theme.BF2042?1:3;}
    private static int alpha(int value,float scale){return Math.round((value>>>24)*Math.max(0,Math.min(1,scale)))<<24|value&0xffffff;}
}
