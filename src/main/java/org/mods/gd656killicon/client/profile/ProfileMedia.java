package org.mods.gd656killicon.client.profile;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.ModList;
import org.mods.gd656killicon.common.honor.HonorRegistry;
import org.mods.gd656killicon.client.gui.theme.BattlefieldPovLayout.Rect;

/** Resolves registered names and images from the loaded resource packs. */
final class ProfileMedia {
    private static final boolean TACZ=ModList.get().isLoaded("tacz");
    private ProfileMedia() {}
    static String weaponName(String id){return TACZ?Guns.name(id):id;}
    static void weapon(GuiGraphics g,String id,Rect r){if(TACZ){var image=Guns.image(id);if(image!=null)draw(g,image,r,3);}}
    static String honorName(String id){var def=HonorRegistry.get(id);return def==null?id:Component.translatable(def.displayNameKey()).getString();}
    /** 荣誉图标是 110×61 的斜切徽章条：按真实宽高比绘制，否则会被压成正方形（看起来横向压缩）。 */
    private static final float HONOR_RATIO=110f/61f;
    static void honor(GuiGraphics g,String id,Rect r){var def=HonorRegistry.get(id);if(def!=null)draw(g,ResourceLocation.fromNamespaceAndPath("gd656killicon","textures/honor/"+def.textureKey()+".png"),r,HONOR_RATIO);}
    private static void draw(GuiGraphics g,ResourceLocation texture,Rect r,float ratio){
        float w=Math.min(r.w(),r.h()*ratio),h=w/ratio;g.flush();Minecraft.getInstance().getTextureManager().getTexture(texture).setFilter(true,false);RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.setShaderColor(1,1,1,1);
        g.blit(texture,Math.round(r.x()+(r.w()-w)/2),Math.round(r.y()+(r.h()-h)/2),Math.round(w),Math.round(h),0,0,1,1,1,1);g.flush();
    }
    private static final class Guns {
        static String name(String id){var key=ResourceLocation.tryParse(id);if(key==null)return id;return com.tacz.guns.api.TimelessAPI.getClientGunIndex(key).map(v->Component.translatable(v.getName()).getString()).orElse(id);}
        static ResourceLocation image(String id){var key=ResourceLocation.tryParse(id);if(key==null)return null;return com.tacz.guns.api.TimelessAPI.getClientGunIndex(key).map(v->v.getDefaultDisplay().getHUDTexture()).orElse(null);}
    }
}
