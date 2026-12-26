package org.mods.gd656killicon.client.gui.theme;

import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.Theme;
import org.mods.gd656killicon.client.gui.scoreboard.ScoreboardThemeSettings;
import org.mods.gd656killicon.client.config.ClientConfigManager;
import java.io.IOException;

/** Shared visual contract for both 656 client menus and the Tab scoreboard. */
public final class BattlefieldUiTheme {
    public record Palette(int background, int panel, int header, int line, int text,
                          int muted, int accent, int selection, int onSelection) {}
    private static final Palette BF6 = new Palette(0xe50c1014, 0xc9181f24, 0xef10161b,
        0x405d7079, 0xffc3cdd2, 0xffa9b5bc, 0xffc3cdd2, 0xff384348, 0xffe2ebef);
    private static final Palette BF2042 = new Palette(0xe6061518, 0xc90a252b, 0xef062027,
        0x5065c5be, 0xffdcfff8, 0xff9ec6c3, 0xff50f5d6, 0xff50f5d6, 0xff042326);
    private static final Palette BF1 = new Palette(0xd916191d, 0x70191b20, 0xc415171b,
        0x507f8285, 0xfff6f3ee, 0xffb9b8b4, 0xfff6f3ee, 0xfff6f3ee, 0xff1c2024);
    private static float textScale(){return BattlefieldAccessibility.textScale();}
    private static Theme paletteTheme;
    private static String palettePrimary;
    private static Palette resolvedPalette;
    private BattlefieldUiTheme() {}
    public static Theme current() { return ScoreboardThemeSettings.load(); }
    public static Palette basePalette(Theme theme) { return switch(theme) { case BF6 -> BF6; case BF2042 -> BF2042; case BF1 -> BF1; }; }
    public static Palette palette() {
        if(BattlefieldAccessibility.classic())return new Palette(0x99000000,0x99000000,0xcc000000,0xffcc8400,0xffffffff,0xffaaaaaa,0xffffb840,0xffffb840,0xff000000);
        Theme theme=current();
        String primary=ClientConfigManager.getGuiThemeColorPrimary();
        if(resolvedPalette!=null && theme==paletteTheme && java.util.Objects.equals(primary,palettePrimary)) return resolvedPalette;
        Palette base=basePalette(theme);
        // This getter returns the native validated draft value during editing, so save/cancel
        // keep their existing semantics. The original default selects the game's own palette.
        if(primary!=null && !primary.equalsIgnoreCase("#FFB840") && primary.matches("#[0-9a-fA-F]{6}")) {
            int color=0xff000000 | Integer.parseInt(primary.substring(1),16);
            int luminance=((color>>16)&255)*299+((color>>8)&255)*587+(color&255)*114;
            base=new Palette(base.background(),base.panel(),base.header(),base.line(),base.text(),base.muted(),
                color,color,luminance>145000?0xff071318:0xfff8fcff);
        }
        paletteTheme=theme;palettePrimary=primary;resolvedPalette=base;
        return base;
    }
    public static String label() { return switch(current()) { case BF6 -> "BF6"; case BF2042 -> "BF2042"; case BF1 -> "BF1"; }; }
    public static void select(Theme theme) {
        try { ScoreboardThemeSettings.save(theme); }
        catch (IOException e) {
            LogUtils.getLogger().warn("Could not persist the shared 656 UI theme", e);
            var player = Minecraft.getInstance().player;
            if (player != null) player.displayClientMessage(Component.literal("主题已切换；保存失败，请检查配置目录权限。"), false);
        }
        BattlefieldCombatTheme.select(theme);
    }
    public static void cycle() { select(Theme.values()[(current().ordinal()+1)%Theme.values().length]); }
    public static Component styled(String text) { return styled(Component.literal(text == null ? "" : text)); }
    public static Component styled(Component text) {
        return BattlefieldAccessibility.classic()?text.copy():BattlefieldTextRenderer.styled(text);
    }
    public static int textWidth(String text) { return textWidth(Component.literal(text == null ? "" : text)); }
    public static int textHeight() { return Math.max(1,(int)Math.ceil(Minecraft.getInstance().font.lineHeight*textScale())); }
    public static int textWidth(Component text) { var g=org.mods.gd656killicon.client.gui.theme.lobby.BattlefieldLobbyScreen.embeddedGraphics();if(g!=null)return (int)Math.ceil(BattlefieldTextRenderer.advanceWidth(g,current(),org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.Face.TEXT,9,text.getString())); return (int)Math.ceil(Minecraft.getInstance().font.width(styled(text))*textScale()); }
    public static Component heading(String text) {
        return styled(Component.literal(text));
    }
    public static void drawHeading(GuiGraphics g,String text,float x,float y,float scale,int color,boolean centered) {
        Component value=heading(text);
        float fontScale=textScale()*scale;
        float offset=centered?Minecraft.getInstance().font.width(value)*fontScale/2:0;
        g.pose().pushPose();g.pose().translate(x-offset,y,0);g.pose().scale(fontScale,fontScale,1);
        g.drawString(Minecraft.getInstance().font,value,0,0,color,false);g.pose().popPose();
    }
    public static String truncate(String text, int width) {
        if (textWidth(text) <= width) return text;
        int end = 0;
        while(end < text.length()) {
            int next = text.offsetByCodePoints(end, 1);
            if(textWidth(text.substring(0,next)) > width) break;
            end=next;
        }
        return text.substring(0,end);
    }
    public static int textColor(int color) {
        int rgb=color & 0xffffff;
        int mapped=switch(rgb) {
            case 0xffd700,0xffa500,0xcc8400,0xffb840,0xf29b3d,0xe49a1c,0xc3cdd2,0x50f5d6,0xf6f3ee -> palette().accent();
            case 0xaaaaaa,0x666666 -> palette().muted();
            case 0xffffff -> palette().text();
            default -> color;
        };
        return (color & 0xff000000) | (mapped & 0xffffff);
    }
    public static int drawText(GuiGraphics g, String text, int x, int y, int color) {
        return drawText(g, Component.literal(text == null ? "" : text), x, y, color);
    }
    public static int drawText(GuiGraphics g, Component text, int x, int y, int color) {
        if(org.mods.gd656killicon.client.gui.theme.lobby.BattlefieldLobbyScreen.embedding()){
            int ink=textColor(color);if((ink&0xfc000000)==0)ink|=0xff000000;
            BattlefieldTextRenderer.drawFlow(g,current(),org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.Face.TEXT,9,text.getString(),x,y,ink);return x+textWidth(text);
        }
        g.pose().pushPose();
        g.pose().translate(x,y,0); g.pose().scale(textScale(),textScale(),1);
        g.drawString(Minecraft.getInstance().font, styled(text), 0, 0, textColor(color), false);
        g.pose().popPose();
        return x+textWidth(text);
    }
    public static void centered(GuiGraphics g, Component text, int x, int y, int color) { drawText(g,text,x-textWidth(text)/2,y,color); }
    public static void centered(GuiGraphics g, String text, int x, int y, int color) { drawText(g,text,x-textWidth(text)/2,y,color); }
    public static void background(GuiGraphics g,int width,int height) {
        Palette p=palette(); if(org.mods.gd656killicon.client.gui.theme.lobby.BattlefieldLobbyScreen.embedding()){g.fill(0,0,width,height,0x65071218);return;} g.fill(0,0,width,height,p.background());
        g.fillGradient(0,0,width,height,0x00000000,0x60000000);
    }
    public static void button(GuiGraphics g,int x,int y,int width,int height,boolean hovered,boolean active) {
        Palette p=palette();
        g.fill(x,y,x+width,y+height,hovered&&active?p.selection():p.panel());
        int rule=hovered&&active?p.accent():p.line();
        if(current()==Theme.BF1) g.fill(x,y+height-1,x+width,y+height,rule);
        else BattlefieldRectStroke.hairline(g,x,y,width,height,rule);
    }
    public static void tab(GuiGraphics g,int x,int y,int width,int height,boolean selected,boolean hovered) {
        Palette p=palette();
        if(selected) {
            if(current()==Theme.BF6) { g.fill(x,y,x+width,y+height,0x283e5059); g.fill(x,y+height-2,x+width,y+height,p.accent()); }
            else g.fill(x,y,x+width,y+height,p.selection());
        } else if(hovered) g.fill(x,y,x+width,y+height,p.panel());
    }
    public static int rowBackground(int original, boolean header) {
        int rgb=original & 0xffffff;
        if(rgb==(palette().accent() & 0xffffff) || rgb==0x444444 || rgb==0x333333 || rgb==0x222222 || rgb==0x000000 || rgb==0xffd700 || rgb==0xffa500 || rgb==0xcc8400)
            return header ? palette().header() : palette().panel();
        return original;
    }
}
