package org.mods.gd656killicon.client.gui.theme;

import com.mojang.blaze3d.pipeline.*;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.opengl.GL30;
import static org.mods.gd656killicon.client.gui.theme.BattlefieldPovLayout.*;

/** One GPU downsample per frame supplies a soft live-scene underlay to the equipment masks. */
@Mod.EventBusSubscriber(modid="gd656killicon",value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class BattlefieldHudMaterial {
    private static RenderTarget soft,raw,horizontal;
    @SubscribeEvent(priority=net.minecraftforge.eventbus.api.EventPriority.HIGHEST) public static void capture(RenderGuiEvent.Pre event){
        Minecraft mc=Minecraft.getInstance();
        if(!BattlefieldPovOverlay.visible()||org.mods.gd656killicon.client.downed.DownedClient.active()){
            if(mc.level==null&&soft!=null){soft.destroyBuffers();raw.destroyBuffers();horizontal.destroyBuffers();soft=null;raw=null;horizontal=null;}return;
        }
        captureFrame(mc.getMainRenderTarget(),()->event.getGuiGraphics().flush());
    }
    public static void captureFrame(RenderTarget source,Runnable flush){
        boolean depth=GL30.glIsEnabled(GL30.GL_DEPTH_TEST),blend=GL30.glIsEnabled(GL30.GL_BLEND),depthWrite=GL30.glGetBoolean(GL30.GL_DEPTH_WRITEMASK);
        int srcRgb=GL30.glGetInteger(GL30.GL_BLEND_SRC_RGB),dstRgb=GL30.glGetInteger(GL30.GL_BLEND_DST_RGB);
        int srcAlpha=GL30.glGetInteger(GL30.GL_BLEND_SRC_ALPHA),dstAlpha=GL30.glGetInteger(GL30.GL_BLEND_DST_ALPHA),equation=GL30.glGetInteger(GL30.GL_BLEND_EQUATION_RGB);
        var shader=RenderSystem.getShader();int texture=RenderSystem.getShaderTexture(0);
        var appliedBlend=BattlefieldBlendState.capture();
        try {
        int w=640,h=Math.max(1,Math.round(w*(float)source.height/source.width));
        if(soft==null){soft=new TextureTarget(w,h,false,Minecraft.ON_OSX);raw=new TextureTarget(w,h,false,Minecraft.ON_OSX);horizontal=new TextureTarget(w,h,false,Minecraft.ON_OSX);}
        else if(soft.width!=w||soft.height!=h){soft.resize(w,h,Minecraft.ON_OSX);raw.resize(w,h,Minecraft.ON_OSX);horizontal.resize(w,h,Minecraft.ON_OSX);}
        soft.setFilterMode(GL30.GL_LINEAR);raw.setFilterMode(GL30.GL_LINEAR);horizontal.setFilterMode(GL30.GL_LINEAR);
        flush.run();GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,source.frameBufferId);GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,raw.frameBufferId);
        GL30.glBlitFramebuffer(0,0,source.width,source.height,0,0,w,h,GL30.GL_COLOR_BUFFER_BIT,GL30.GL_LINEAR);if(BattlefieldShaders.hudBlur!=null){blur(raw,horizontal,1f/w,0);blur(horizontal,soft,0,1f/h);}else{GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,raw.frameBufferId);GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,soft.frameBufferId);GL30.glBlitFramebuffer(0,0,w,h,0,0,w,h,GL30.GL_COLOR_BUFFER_BIT,GL30.GL_LINEAR);}
        } finally {
            source.bindWrite(true);RenderSystem.depthMask(depthWrite);RenderSystem.setShaderTexture(0,texture);
            RenderSystem.setShader(()->shader);
            BattlefieldBlendState.restore(appliedBlend);
            if(depth)RenderSystem.enableDepthTest();else RenderSystem.disableDepthTest();
            if(blend)RenderSystem.enableBlend();else RenderSystem.disableBlend();
            RenderSystem.blendFuncSeparate(srcRgb,dstRgb,srcAlpha,dstAlpha);RenderSystem.blendEquation(equation);
        }
    }
    private static void blur(RenderTarget input,RenderTarget output,float dx,float dy){
        output.bindWrite(true);RenderSystem.disableDepthTest();RenderSystem.disableBlend();RenderSystem.setShader(()->BattlefieldShaders.hudBlur);RenderSystem.setShaderTexture(0,input.getColorTextureId());BattlefieldShaders.hudBlur.getUniform("BlurStep").set(dx,dy);
        var b=Tesselator.getInstance().getBuilder();b.begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX);b.vertex(-1,-1,0).uv(0,0).endVertex();b.vertex(1,-1,0).uv(1,0).endVertex();b.vertex(1,1,0).uv(1,1).endVertex();b.vertex(-1,1,0).uv(0,1).endVertex();BufferUploader.drawWithShader(b.end());
    }
    public static void feathered(GuiGraphics g,Rect r,int tint,float feather){
        if(soft==null)return;
        float scale=Math.min(g.guiWidth()/1920f,g.guiHeight()/1080f),ox=(g.guiWidth()-1920*scale)/2,oy=(g.guiHeight()-1080*scale)/2;
        float u0=(ox+r.x()*scale)/g.guiWidth(),u1=(ox+(r.x()+r.w())*scale)/g.guiWidth(),v0=1-(oy+(r.y()+r.h())*scale)/g.guiHeight(),v1=1-(oy+r.y()*scale)/g.guiHeight();
        g.flush();RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.setShaderColor(1,1,1,1);
        if(BattlefieldShaders.hudGlass!=null){RenderSystem.setShader(()->BattlefieldShaders.hudGlass);BattlefieldShaders.hudGlass.getUniform("PanelUv").set(u0,v0,u1,v1);BattlefieldShaders.hudGlass.getUniform("EdgeFade").set(Math.min(.5f,feather/r.w()),Math.min(.5f,feather/r.h()));}
        else RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0,soft.getColorTextureId());var b=Tesselator.getInstance().getBuilder();var m=g.pose().last().pose();b.begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX_COLOR);
        float[][] points={{r.x(),r.y()+r.h(),u0,v0},{r.x()+r.w(),r.y()+r.h(),u1,v0},{r.x()+r.w(),r.y(),u1,v1},{r.x(),r.y(),u0,v1}};
        for(float[] p:points)b.vertex(m,p[0],p[1],0).uv(p[2],p[3]).color(tint>>16&255,tint>>8&255,tint&255,tint>>>24).endVertex();BufferUploader.drawWithShader(b.end());
    }
    public static void draw(GuiGraphics g,Rect r,int tint){
        if(soft==null)return;float scale=Math.min(g.guiWidth()/1920f,g.guiHeight()/1080f),ox=(g.guiWidth()-1920*scale)/2,oy=(g.guiHeight()-1080*scale)/2;
        float u0=(ox+r.x()*scale)/g.guiWidth(),u1=(ox+(r.x()+r.w())*scale)/g.guiWidth();float v1=1-(oy+r.y()*scale)/g.guiHeight(),v0=1-(oy+(r.y()+r.h())*scale)/g.guiHeight();
        g.flush();RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.setShader(GameRenderer::getPositionTexShader);RenderSystem.setShaderTexture(0,soft.getColorTextureId());
        RenderSystem.setShaderColor(((tint>>16)&255)/255f,((tint>>8)&255)/255f,(tint&255)/255f,((tint>>>24)&255)/255f);
        var b=Tesselator.getInstance().getBuilder();var m=g.pose().last().pose();b.begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX);
        b.vertex(m,r.x(),r.y()+r.h(),0).uv(u0,v0).endVertex();b.vertex(m,r.x()+r.w(),r.y()+r.h(),0).uv(u1,v0).endVertex();b.vertex(m,r.x()+r.w(),r.y(),0).uv(u1,v1).endVertex();b.vertex(m,r.x(),r.y(),0).uv(u0,v1).endVertex();BufferUploader.drawWithShader(b.end());RenderSystem.setShaderColor(1,1,1,1);
    }
}
