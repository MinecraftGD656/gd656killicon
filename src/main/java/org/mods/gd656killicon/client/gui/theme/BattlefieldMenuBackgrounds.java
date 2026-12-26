package org.mods.gd656killicon.client.gui.theme;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.loading.FMLPaths;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

/** One local image selection shared by the lobby and loadout menus. */
public final class BattlefieldMenuBackgrounds {
    private static final ResourceLocation CUSTOM=ResourceLocation.fromNamespaceAndPath("gd656killicon","local_menu_background");
    private static List<String> files=List.of();
    private static String loaded="",status="";private static long modified;private static int imageWidth,imageHeight;
    private static boolean ready;
    private BattlefieldMenuBackgrounds(){}
    public static Path directory(){return FMLPaths.CONFIGDIR.get().resolve("gd656killicon/backgrounds");}
    public static List<String> files(){return files;}
    public static String selected(){return BattlefieldAccessibility.menuBackground();}
    public static String status(){return status;}
    public static void refresh(){
        try{
            Files.createDirectories(directory());
            try(var entries=Files.list(directory())){files=entries.filter(Files::isRegularFile).map(p->p.getFileName().toString()).filter(BattlefieldMenuBackgrounds::supported).sorted(String.CASE_INSENSITIVE_ORDER).toList();}
            String selected=selected();
            if(selected.isEmpty()){release();status="";}
            else if(files.contains(selected))load(selected);
            else {release();status="已选择的图片已移出目录";}
        }catch(IOException error){status="背景目录读取失败："+error.getMessage();}
    }
    private static boolean supported(String name){String lower=name.toLowerCase(Locale.ROOT);return lower.endsWith(".png")||lower.endsWith(".jpg")||lower.endsWith(".jpeg");}
    public static void select(String name){
        if(name.isEmpty()){release();BattlefieldAccessibility.menuBackground("");status="";return;}
        if(files.contains(name)&&load(name))BattlefieldAccessibility.menuBackground(name);
    }
    private static boolean load(String name){
        Path file=directory().resolve(name);
        try{
            long stamp=Files.getLastModifiedTime(file).toMillis();
            if(ready&&loaded.equals(name)&&modified==stamp)return true;
            NativeImage image;try(var stream=Files.newInputStream(file)){image=NativeImage.read(stream);}
            int width=image.getWidth(),height=image.getHeight();
            var texture=new DynamicTexture(image);texture.setFilter(true,false);
            release();Minecraft.getInstance().getTextureManager().register(CUSTOM,texture);
            imageWidth=width;imageHeight=height;loaded=name;modified=stamp;ready=true;status="";return true;
        }catch(IOException error){status="图片读取失败："+name;return false;}
    }
    private static void release(){if(ready)Minecraft.getInstance().getTextureManager().release(CUSTOM);ready=false;loaded="";}
    public static boolean drawCustom(GuiGraphics g,int width,int height){
        if(!ready)return false;draw(g,CUSTOM,width,height,imageWidth,imageHeight);return true;
    }
    public static void drawLobby(GuiGraphics g,int width,int height){
        if(!drawCustom(g,width,height))draw(g,ResourceLocation.fromNamespaceAndPath("gd656killicon","textures/lobby/"+BattlefieldUiTheme.current().name().toLowerCase(Locale.ROOT)+".png"),width,height,1280,720);
        g.fillGradient(0,0,width,height,0x10000709,0x60000709);
    }
    private static void draw(GuiGraphics g,ResourceLocation id,int width,int height,int imageWidth,int imageHeight){
        var mc=Minecraft.getInstance();mc.getTextureManager().getTexture(id).setFilter(true,false);g.flush();RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.setShaderColor(1,1,1,1);RenderSystem.setShader(GameRenderer::getPositionTexShader);RenderSystem.setShaderTexture(0,id);
        float aspect=(float)width/height,imageAspect=(float)imageWidth/imageHeight,u=Math.min(1,aspect/imageAspect),v=Math.min(1,imageAspect/aspect),u0=(1-u)/2,v0=(1-v)/2;
        var builder=Tesselator.getInstance().getBuilder();var matrix=g.pose().last().pose();builder.begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX);
        builder.vertex(matrix,0,height,0).uv(u0,v0+v).endVertex();builder.vertex(matrix,width,height,0).uv(u0+u,v0+v).endVertex();builder.vertex(matrix,width,0,0).uv(u0+u,v0).endVertex();builder.vertex(matrix,0,0,0).uv(u0,v0).endVertex();BufferUploader.drawWithShader(builder.end());
    }
}
