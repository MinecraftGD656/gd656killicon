package org.mods.gd656killicon.client.textures;

import net.minecraft.resources.ResourceLocation;

public class ModTextures {
    public static ResourceLocation get(String path) {
        ResourceLocation texture=ExternalTextureManager.getTexture(path);
        String preset=org.mods.gd656killicon.client.config.ConfigManager.getCurrentPresetId();
        if(texture!=null&&java.util.Set.of("00039","00040","00041","00042","00043","00044").contains(preset))
            net.minecraft.client.Minecraft.getInstance().getTextureManager().getTexture(texture).setFilter(true,false);
        return texture;
    }
}
