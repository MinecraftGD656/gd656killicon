package org.mods.gd656killicon.client.gui.theme;
import java.io.IOException;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid="gd656killicon",value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
public final class BattlefieldShaders {
    public static ShaderInstance hudBlur,hudGlass,hudTextGlow;
    @SubscribeEvent public static void register(RegisterShadersEvent event)throws IOException{
        event.registerShader(new ShaderInstance(event.getResourceProvider(),ResourceLocation.fromNamespaceAndPath("gd656killicon","hud_blur"),DefaultVertexFormat.POSITION_TEX),shader->hudBlur=shader);
        event.registerShader(new ShaderInstance(event.getResourceProvider(),ResourceLocation.fromNamespaceAndPath("gd656killicon","hud_glass"),DefaultVertexFormat.POSITION_TEX_COLOR),shader->hudGlass=shader);
        event.registerShader(new ShaderInstance(event.getResourceProvider(),ResourceLocation.fromNamespaceAndPath("gd656killicon","hud_text_glow"),DefaultVertexFormat.POSITION_TEX_COLOR),shader->hudTextGlow=shader);
    }
}
