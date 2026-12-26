package org.mods.gd656killicon.client.hud;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import org.mods.gd656killicon.client.gui.theme.BattlefieldPovLayout.Rect;

/** Metadata is prepared on ticks/reload; rendering only reads it and submits one textured quad. */
@Mod.EventBusSubscriber(modid="gd656killicon",value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
public final class BattlefieldHudSprites {
    private static final Map<ResourceLocation,BattlefieldHudSpriteRegion> REGIONS=new HashMap<>();
    private BattlefieldHudSprites() {}
    @SubscribeEvent public static void reload(RegisterClientReloadListenersEvent event){event.registerReloadListener((ResourceManagerReloadListener)manager->REGIONS.clear());}
    public static void prepare(ResourceLocation id){
        if(id==null||REGIONS.containsKey(id))return;
        var mc=Minecraft.getInstance();var texture=mc.getTextureManager().getTexture(id);
        if(texture instanceof DynamicTexture dynamic&&dynamic.getPixels()!=null){REGIONS.put(id,scan(dynamic.getPixels()));return;}
        var resource=mc.getResourceManager().getResource(id);
        if(resource.isPresent())try(var input=resource.get().open();var image=NativeImage.read(input)){REGIONS.put(id,scan(image));return;}
        catch(IOException error){com.mojang.logging.LogUtils.getLogger().warn("HUD alpha bounds unavailable for {}",id,error);}
        REGIONS.put(id,BattlefieldHudSpriteRegion.GUN);
    }
    private static BattlefieldHudSpriteRegion scan(NativeImage image){return BattlefieldHudSpriteRegion.scan(image.getWidth(),image.getHeight(),(x,y)->image.getPixelRGBA(x,y)>>>24);}
    public static void prepareSymbols(){
        for(String name:new String[]{"health","armor","food","keycap","class_assault","class_engineer","class_support","class_scout","bf6_class_assault","bf6_class_engineer","bf6_class_support","bf6_class_scout","bf1_class_assault","bf1_class_medic","bf1_class_support","bf1_class_scout"})prepare(symbol(name));
    }
    public static ResourceLocation symbol(String name){return ResourceLocation.fromNamespaceAndPath("gd656killicon","textures/deployment/"+name+".png");}
    public static BattlefieldHudSpriteRegion region(ResourceLocation id,BattlefieldHudSpriteRegion fallback){return REGIONS.getOrDefault(id,fallback);}
    public static void draw(GuiGraphics g,ResourceLocation id,Rect bounds,BattlefieldHudSpriteRegion region,int color){
        if((color>>>24)==0)return;g.flush();Minecraft.getInstance().getTextureManager().getTexture(id).setFilter(true,false);
        RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.setShaderColor(1,1,1,1);RenderSystem.setShader(GameRenderer::getPositionTexColorShader);RenderSystem.setShaderTexture(0,id);
        var b=Tesselator.getInstance().getBuilder();var m=g.pose().last().pose();b.begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX_COLOR);
        int red=color>>16&255,green=color>>8&255,blue=color&255,alpha=color>>>24;
        b.vertex(m,bounds.x(),bounds.y()+bounds.h(),0).uv(region.u0(),region.v1()).color(red,green,blue,alpha).endVertex();
        b.vertex(m,bounds.x()+bounds.w(),bounds.y()+bounds.h(),0).uv(region.u1(),region.v1()).color(red,green,blue,alpha).endVertex();
        b.vertex(m,bounds.x()+bounds.w(),bounds.y(),0).uv(region.u1(),region.v0()).color(red,green,blue,alpha).endVertex();
        b.vertex(m,bounds.x(),bounds.y(),0).uv(region.u0(),region.v0()).color(red,green,blue,alpha).endVertex();BufferUploader.drawWithShader(b.end());
    }
}
