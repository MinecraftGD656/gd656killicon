package org.mods.gd656killicon.client.gui.theme;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import static org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.*;

/** Native font measurement and rendering, including the installed Modern UI text engine. */
public final class BattlefieldTextRenderer {
    private static final ResourceLocation FONT=ResourceLocation.fromNamespaceAndPath("gd656killicon","theme");
    private static final ResourceLocation PIXEL=ResourceLocation.fromNamespaceAndPath("gd656killicon","pixel");
    private BattlefieldTextRenderer() {}
    public static String family(Theme theme,Face face){return "theme";}
    public static Component styled(Component text){
        ResourceLocation font=switch(BattlefieldAccessibility.fontMode()){case MODERN->Minecraft.DEFAULT_FONT;case PIXEL->PIXEL;case RESOURCE->BattlefieldFontResources.available()?BattlefieldFontResources.FONT:Minecraft.DEFAULT_FONT;};
        return text.copy().withStyle(style->style.withFont(font));
    }
    private static Component value(String text){return styled(Component.literal(text==null?"":text));}
    private static float scale(float size){return size*BattlefieldAccessibility.textScale()/9f;}
    public static float width(GuiGraphics g,Theme theme,Face face,float size,String text){return advanceWidth(g,theme,face,size,text);}
    public static float advanceWidth(GuiGraphics g,Theme theme,Face face,float size,String text){return Minecraft.getInstance().font.width(value(text))*scale(size);}
    public static float height(GuiGraphics g,Theme theme,Face face,float size,String text){return text==null||text.isEmpty()?0:Minecraft.getInstance().font.lineHeight*scale(size);}
    public static float preciseWidth(GuiGraphics g,Theme theme,Face face,float size,String text){return width(g,theme,face,size,text);}
    public static float preciseHeight(GuiGraphics g,Theme theme,Face face,float size,String text){return height(g,theme,face,size,text);}
    public static void draw(GuiGraphics g,Theme theme,Face face,float size,String text,float x,float y,int color,Align align){paint(g,size,text,x,y,color,align,false,false);}
    public static void centered(GuiGraphics g,Theme theme,Face face,float size,String text,float x,float y,int color){paint(g,size,text,x,y,color,Align.CENTER,true,false);}
    public static void drawPrecise(GuiGraphics g,Theme theme,Face face,float size,String text,float x,float y,int color,Align align){paint(g,size,text,x,y,color,align,false,false);}
    public static void glow(GuiGraphics g,Theme theme,Face face,float size,String text,float x,float y,int color,Align align){paint(g,size,text,x,y,color,align,false,true);}
    public static void glowPrecise(GuiGraphics g,Theme theme,Face face,float size,String text,float x,float y,int color,Align align){paint(g,size,text,x,y,color,align,false,true);}
    public static void shadowPrecise(GuiGraphics g,Theme theme,Face face,float size,String text,float x,float y,int color,Align align){paint(g,size,text,x,y,color,align,false,true);}
    public static void drawFlow(GuiGraphics g,Theme theme,Face face,float size,String text,float x,float y,int color){paint(g,size,text,x,y,color,Align.LEFT,false,false);}
    public static void softFlow(GuiGraphics g,Theme theme,Face face,float size,String text,float x,float y,int color){paint(g,size,text,x,y,color,Align.LEFT,false,false);}
    private static void paint(GuiGraphics g,float size,String text,float x,float y,int color,Align align,boolean centered,boolean shadow){
        if(text==null||text.isEmpty()||(color>>>24)<4)return;
        var font=Minecraft.getInstance().font;var content=value(text);float s=scale(size),w=font.width(content)*s;
        x-=align==Align.RIGHT?w:align==Align.CENTER?w/2:0;if(centered)y-=font.lineHeight*s/2;
        g.pose().pushPose();g.pose().translate(x,y,0);g.pose().scale(s,s,1);
        g.drawString(font,content,0,0,color,shadow);g.pose().popPose();
    }
}
