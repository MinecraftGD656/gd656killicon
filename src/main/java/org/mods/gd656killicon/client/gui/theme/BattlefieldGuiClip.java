package org.mods.gd656killicon.client.gui.theme;

import net.minecraft.client.gui.GuiGraphics;
import org.joml.Vector3f;
import org.mods.gd656killicon.client.gui.theme.lobby.BattlefieldLobbyScreen;

/** Converts embedded page rectangles to the GUI coordinates consumed by Minecraft's scissor stack. */
public final class BattlefieldGuiClip {
    private BattlefieldGuiClip(){}
    public static void enable(GuiGraphics g,int x1,int y1,int x2,int y2){
        if(BattlefieldLobbyScreen.embedding())transformed(g,x1,y1,x2,y2);else g.enableScissor(x1,y1,x2,y2);
    }
    public static void transformed(GuiGraphics g,int x1,int y1,int x2,int y2){
        var matrix=g.pose().last().pose();float minX=Float.POSITIVE_INFINITY,minY=Float.POSITIVE_INFINITY,maxX=Float.NEGATIVE_INFINITY,maxY=Float.NEGATIVE_INFINITY;
        for(int x:new int[]{x1,x2})for(int y:new int[]{y1,y2}){var p=matrix.transformPosition(x,y,0,new Vector3f());minX=Math.min(minX,p.x);minY=Math.min(minY,p.y);maxX=Math.max(maxX,p.x);maxY=Math.max(maxY,p.y);}
        g.enableScissor((int)Math.floor(minX),(int)Math.floor(minY),(int)Math.ceil(maxX),(int)Math.ceil(maxY));
    }
}
