package org.mods.gd656killicon.client.gui.scoreboard;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.mods.gd656killicon.client.gui.theme.BattlefieldTextRenderer;

import java.util.Map;

import static org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.*;

final class MinecraftScoreboardCanvas implements Canvas {
    private final GuiGraphics graphics;
    private final Minecraft minecraft;
    private final Theme theme;
    private final float scale, offsetX, offsetY;
    private static final Map<String, int[]> SPRITE_SIZE = Map.ofEntries(
        Map.entry("bf6_conquest", new int[]{344,344}), Map.entry("bf6_hourglass",new int[]{336,344}),
        Map.entry("bf6_pax",new int[]{152,136}), Map.entry("bf6_nato",new int[]{152,148}),
        Map.entry("bf6_flag",new int[]{96,120}), Map.entry("mouse",new int[]{100,148}),
        Map.entry("monitor",new int[]{88,88}), Map.entry("score",new int[]{100,116}),
        Map.entry("kill",new int[]{112,116}), Map.entry("death",new int[]{108,112}),
        Map.entry("assist",new int[]{112,116}), Map.entry("revive",new int[]{108,116}),
        Map.entry("supply",new int[]{152,120}), Map.entry("capture",new int[]{116,120}),
        Map.entry("bf2042_personal",new int[]{240,248}),
        Map.entry("ribbon_0",new int[]{568,240}), Map.entry("ribbon_1",new int[]{568,240}),
        Map.entry("ribbon_2",new int[]{568,240}), Map.entry("ribbon_3",new int[]{568,240}),
        Map.entry("ribbon_4",new int[]{568,240}), Map.entry("bf1_title",new int[]{2204,216}),
        Map.entry("bf1_friendly",new int[]{152,144}), Map.entry("bf1_enemy",new int[]{148,144}),
        Map.entry("latency",new int[]{68,56})
    );

    MinecraftScoreboardCanvas(GuiGraphics graphics, Theme theme, float scale, float offsetX, float offsetY) {
        this.graphics=graphics; this.minecraft=Minecraft.getInstance(); this.theme=theme;
        this.scale=scale; this.offsetX=offsetX; this.offsetY=offsetY;
    }

    public void rect(float x,float y,float w,float h,int color) {
        var vertices=graphics.bufferSource().getBuffer(net.minecraft.client.renderer.RenderType.gui());
        var matrix=graphics.pose().last().pose();int r=color>>16&255,g=color>>8&255,b=color&255,a=color>>>24;
        vertices.vertex(matrix,x+w,y,0).color(r,g,b,a).endVertex();vertices.vertex(matrix,x,y,0).color(r,g,b,a).endVertex();
        vertices.vertex(matrix,x,y+h,0).color(r,g,b,a).endVertex();vertices.vertex(matrix,x+w,y+h,0).color(r,g,b,a).endVertex();
    }
    /** Overlays such as the hover card need their own batch so they always sit above the board. */
    public void panel(float x,float y,float w,float h,int color) {
        graphics.fill(Math.round(x),Math.round(y),Math.round(x+w),Math.round(y+h),color);
    }
    public void avatar(Player player,float x,float y,float size){
        var id=java.util.UUID.fromString(player.id());
        org.mods.gd656killicon.client.profile.ProfileClient.avatar(graphics,
            org.mods.gd656killicon.client.profile.ProfileClient.identity(id,player.name()),
            new org.mods.gd656killicon.client.gui.theme.BattlefieldPovLayout.Rect(x,y,size,size));
    }
    public void text(String text,Face face,float size,float x,float y,int color,Align align) {
        BattlefieldTextRenderer.drawPrecise(graphics,theme,face,size,text,x,y,color,align);
    }
    public void cell(String value,Face face,float size,float x,float centerY,float width,int color,Align align) {
        float measured=BattlefieldTextRenderer.preciseWidth(graphics,theme,face,size,value);
        if(measured>width)size*=width/measured;
        float height=BattlefieldTextRenderer.preciseHeight(graphics,theme,face,size,value);
        text(value,face,size,x,centerY-height/2,color,align);
    }
    public void trackedText(String text,Face face,float size,float tracking,float x,float y,int color,Align align) {
        if(text==null || text.isEmpty())return;
        int[] points=text.codePoints().toArray();
        float width=0;
        for(int point:points)width+=BattlefieldTextRenderer.preciseWidth(graphics,theme,face,size,new String(Character.toChars(point)))+tracking;
        width-=tracking;
        float cursor=x-(align==Align.CENTER?width/2:align==Align.RIGHT?width:0);
        for(int point:points) {
            String glyph=new String(Character.toChars(point));
            text(glyph,face,size,cursor,y,color,Align.LEFT);
            cursor+=BattlefieldTextRenderer.preciseWidth(graphics,theme,face,size,glyph)+tracking;
        }
    }
    public void sprite(String name,float x,float y,float w,float h,int color) {
        int[] dimensions=SPRITE_SIZE.get(name);
        if(dimensions==null)throw new IllegalArgumentException("Unknown scoreboard sprite: "+name);
        graphics.pose().pushPose();
        graphics.pose().translate(x,y,0);
        graphics.pose().scale(w/dimensions[0],h/dimensions[1],1);
        RenderSystem.enableBlend();
        graphics.setColor(((color>>16)&255)/255f,((color>>8)&255)/255f,(color&255)/255f,((color>>>24)&255)/255f);
        graphics.blit(ResourceLocation.fromNamespaceAndPath("gd656killicon","textures/scoreboard/"+name+".png"),0,0,0,0,dimensions[0],dimensions[1],dimensions[0],dimensions[1]);
        graphics.setColor(1,1,1,1);
        graphics.pose().popPose();
    }
    public void clip(float x,float y,float w,float h) {
        // Floor/ceil instead of round so the scissor never eats the outer pixel of a row frame.
        graphics.enableScissor((int)Math.floor(offsetX+x*scale),(int)Math.floor(offsetY+y*scale),
            (int)Math.ceil(offsetX+(x+w)*scale),(int)Math.ceil(offsetY+(y+h)*scale));
    }
    public float pixel() {
        return 1f/Math.max(0.05f,scale*Math.max(1f,(float)minecraft.getWindow().getGuiScale()));
    }
    public void unclip(){graphics.disableScissor();}
}
