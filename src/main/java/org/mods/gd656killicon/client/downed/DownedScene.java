package org.mods.gd656killicon.client.downed;

import com.mojang.blaze3d.pipeline.*;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.mods.gd656killicon.client.gui.theme.BattlefieldUiTheme;
import static org.lwjgl.opengl.GL30.*;
import static org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.Theme;
import static org.mods.gd656killicon.client.downed.DownedTimeline.*;

/** One bounded colour copy and one five-tap pass. The native world is rendered once. */
@Mod.EventBusSubscriber(modid="gd656killicon",value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class DownedScene {
    public static ShaderInstance shader;
    private static RenderTarget copy;
    private static Object level;
    private DownedScene() {}
    @Mod.EventBusSubscriber(modid="gd656killicon",value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        @SubscribeEvent public static void register(RegisterShadersEvent event)throws IOException {
            shader=null;release();DownedClient.clearWeaponArt();
            event.registerShader(new ShaderInstance(event.getResourceProvider(),ResourceLocation.fromNamespaceAndPath("gd656killicon","downed_scene"),DefaultVertexFormat.POSITION_TEX),value->shader=value);
        }
    }
    public record Grade(float saturation,float red,float green,float blue,float vignette,float pulse,float blur) {}
    public static Grade grade(Theme theme,Frame frame) {
        float entry=frame.entrance(),giveUp=frame.state().giveUpProgress(),urgency=frame.urgency();
        float saturation=switch(theme){case BF1->.16f;case BF2042->.43f;case BF6->.32f;};
        float red=theme==Theme.BF6?.20f:theme==Theme.BF1?.055f:.025f;
        float green=theme==Theme.BF6?.035f:theme==Theme.BF1?.063f:.095f;
        float blue=theme==Theme.BF6?.025f:.12f;
        float vignette=(.28f+urgency*.16f+giveUp*.33f)*entry;
        return new Grade(1-(1-saturation)*entry,red,green,blue,vignette,frame.pulse()*.10f*entry,(.35f+urgency*.4f+giveUp*.9f)*entry);
    }
    public static boolean ownsWorldGrade() {return shader!=null&&DownedClient.visible();}
    @SubscribeEvent(priority=EventPriority.LOWEST) public static void render(RenderGuiEvent.Pre event) {
        var mc=Minecraft.getInstance();
        if(level!=mc.level){release();level=mc.level;}
        if(!ownsWorldGrade()){release();return;}
        var frame=DownedClient.frame();if(frame==null){release();return;}
        apply(mc.getMainRenderTarget(),()->event.getGuiGraphics().flush(),grade(BattlefieldUiTheme.current(),frame));
        if(org.mods.gd656killicon.client.chat.BattlefieldChat.needsBackground())
            org.mods.gd656killicon.client.gui.theme.BattlefieldHudMaterial.captureFrame(mc.getMainRenderTarget(),()->event.getGuiGraphics().flush());
    }
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event) {
        if(event.phase==TickEvent.Phase.END&&!DownedClient.visible())release();
    }
    public static void release(){if(copy!=null){copy.destroyBuffers();copy=null;}}
    public static boolean allocated(){return copy!=null;}
    public static void apply(RenderTarget source,Runnable flush,Grade grade) {
        if(shader==null)return;
        boolean depth=glIsEnabled(GL_DEPTH_TEST),blend=glIsEnabled(GL_BLEND),scissor=glIsEnabled(GL_SCISSOR_TEST),depthWrite=glGetBoolean(GL_DEPTH_WRITEMASK);
        int srcRgb=glGetInteger(GL_BLEND_SRC_RGB),dstRgb=glGetInteger(GL_BLEND_DST_RGB),srcAlpha=glGetInteger(GL_BLEND_SRC_ALPHA),dstAlpha=glGetInteger(GL_BLEND_DST_ALPHA);
        int equationRgb=glGetInteger(GL_BLEND_EQUATION_RGB),equationAlpha=glGetInteger(GL_BLEND_EQUATION_ALPHA),read=glGetInteger(GL_READ_FRAMEBUFFER_BINDING),draw=glGetInteger(GL_DRAW_FRAMEBUFFER_BINDING);
        int[] viewport=new int[4],scissorBox=new int[4];glGetIntegerv(GL_VIEWPORT,viewport);glGetIntegerv(GL_SCISSOR_BOX,scissorBox);
        var previous=RenderSystem.getShader();int texture=RenderSystem.getShaderTexture(0);float[] color=RenderSystem.getShaderColor().clone();
        var appliedBlend=org.mods.gd656killicon.client.gui.theme.BattlefieldBlendState.capture();
        try {
            flush.run();RenderSystem.disableScissor();
            int w=Math.min(1280,source.width),h=Math.max(1,Math.round(w*(float)source.height/source.width));
            if(copy==null){copy=new TextureTarget(w,h,false,Minecraft.ON_OSX);copy.setFilterMode(GL_LINEAR);}
            else if(copy.width!=w||copy.height!=h)copy.resize(w,h,Minecraft.ON_OSX);
            glBindFramebuffer(GL_READ_FRAMEBUFFER,source.frameBufferId);glBindFramebuffer(GL_DRAW_FRAMEBUFFER,copy.frameBufferId);
            glBlitFramebuffer(0,0,source.width,source.height,0,0,w,h,GL_COLOR_BUFFER_BIT,GL_LINEAR);
            source.bindWrite(true);RenderSystem.disableDepthTest();RenderSystem.depthMask(false);RenderSystem.disableBlend();RenderSystem.setShaderColor(1,1,1,1);
            RenderSystem.setShader(()->shader);RenderSystem.setShaderTexture(0,copy.getColorTextureId());
            shader.getUniform("SceneTint").set(grade.red(),grade.green(),grade.blue());
            shader.getUniform("Effect").set(grade.saturation(),grade.vignette(),grade.pulse(),grade.blur());
            shader.getUniform("Texel").set(1f/w,1f/h);
            var b=Tesselator.getInstance().getBuilder();b.begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX);
            b.vertex(-1,-1,0).uv(0,0).endVertex();b.vertex(1,-1,0).uv(1,0).endVertex();b.vertex(1,1,0).uv(1,1).endVertex();b.vertex(-1,1,0).uv(0,1).endVertex();BufferUploader.drawWithShader(b.end());
        } finally {
            glBindFramebuffer(GL_READ_FRAMEBUFFER,read);glBindFramebuffer(GL_DRAW_FRAMEBUFFER,draw);RenderSystem.viewport(viewport[0],viewport[1],viewport[2],viewport[3]);
            RenderSystem.setShaderTexture(0,texture);RenderSystem.setShaderColor(color[0],color[1],color[2],color[3]);RenderSystem.setShader(()->previous);
            org.mods.gd656killicon.client.gui.theme.BattlefieldBlendState.restore(appliedBlend);
            if(depth)RenderSystem.enableDepthTest();else RenderSystem.disableDepthTest();RenderSystem.depthMask(depthWrite);
            if(blend)RenderSystem.enableBlend();else RenderSystem.disableBlend();RenderSystem.blendFuncSeparate(srcRgb,dstRgb,srcAlpha,dstAlpha);
            RenderSystem.blendEquation(equationRgb);glBlendEquationSeparate(equationRgb,equationAlpha);
            if(scissor)RenderSystem.enableScissor(scissorBox[0],scissorBox[1],scissorBox[2],scissorBox[3]);else RenderSystem.disableScissor();
        }
    }
}
