package org.mods.gd656killicon.client.gui.theme;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;

/** Restored from the author's 261107 artifact: outlines retain their physical pixel width. */
public final class BattlefieldRectStroke {
    public static final float HAIRLINE_SCREEN_PX=1;
    public static final int EDGE_TOP=1,EDGE_BOTTOM=2,EDGE_LEFT=4,EDGE_RIGHT=8,EDGE_ALL=15;
    private BattlefieldRectStroke() {}
    public static void hairline(GuiGraphics g,float x,float y,float w,float h,int color){stroke(g,x,y,w,h,color,1);}
    public static void stroke(GuiGraphics g,float x,float y,float w,float h,int color,float screenPx){stroke(g,x,y,w,h,color,screenPx,EDGE_ALL);}
    public static void stroke(GuiGraphics g,float x,float y,float w,float h,int color,float screenPx,int edges){stroke(g,x,y,w,h,color,screenPx,edges,0);}
    public static void stroke(GuiGraphics g,float x,float y,float w,float h,int color,float screenPx,int edges,float z){
        if(g==null||w<=0||h<=0||(color>>>24)==0)return;
        Matrix4f matrix=g.pose().last().pose();float guiScale=Math.max(.5f,(float)Minecraft.getInstance().getWindow().getGuiScale());
        float pxX=1/(guiScale*Math.max(1.0E-4f,axisLength(matrix,true))),pxY=1/(guiScale*Math.max(1.0E-4f,axisLength(matrix,false)));
        float requested=Math.max(.05f,screenPx),alpha=requested>=1?1:Math.max(.35f,requested);
        float thickX=Math.min(Math.max(pxX,requested*pxX),w*.5f),thickY=Math.min(Math.max(pxY,requested*pxY),h*.5f);
        float left=x,right=x+w,top=y,bottom=y+h;
        float[][] quads={{left,top,right,top+thickY},{left,bottom-thickY,right,bottom},{left,top+thickY,left+thickX,bottom-thickY},{right-thickX,top+thickY,right,bottom-thickY}};
        int[] edgeBits={EDGE_TOP,EDGE_BOTTOM,EDGE_LEFT,EDGE_RIGHT};float[][] selected=new float[quads.length][];int count=0;
        for(int i=0;i<quads.length;i++)if((edges&edgeBits[i])!=0)selected[count++]=quads[i];
        if(count==0)return;draw(g,matrix,Arrays.copyOf(selected,count),fade(color,alpha),z);
    }
    private static float axisLength(Matrix4f matrix,boolean xAxis){float a=xAxis?matrix.m00():matrix.m01(),b=xAxis?matrix.m10():matrix.m11();return (float)Math.sqrt(a*a+b*b);}
    private static int fade(int color,float alpha){return Math.round((color>>>24&255)*Math.min(1,Math.max(0,alpha)))<<24|color&0xffffff;}
    private static void draw(GuiGraphics g,Matrix4f matrix,float[][] quads,int color,float z){
        g.flush();RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.setShader(GameRenderer::getPositionColorShader);
        int r=color>>16&255,green=color>>8&255,blue=color&255,alpha=color>>>24&255;
        BufferBuilder buffer=Tesselator.getInstance().getBuilder();buffer.begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_COLOR);
        for(float[] quad:quads){
            if(quad[2]<=quad[0]||quad[3]<=quad[1])continue;
            buffer.vertex(matrix,quad[0],quad[1],z).color(r,green,blue,alpha).endVertex();
            buffer.vertex(matrix,quad[0],quad[3],z).color(r,green,blue,alpha).endVertex();
            buffer.vertex(matrix,quad[2],quad[3],z).color(r,green,blue,alpha).endVertex();
            buffer.vertex(matrix,quad[2],quad[1],z).color(r,green,blue,alpha).endVertex();
        }
        BufferUploader.drawWithShader(buffer.end());RenderSystem.disableBlend();
    }
}
