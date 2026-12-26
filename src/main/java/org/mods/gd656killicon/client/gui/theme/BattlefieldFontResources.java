package org.mods.gd656killicon.client.gui.theme;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** External fonts use a dedicated collection so lower-priority bitmap fallbacks stay separate. */
@Mod.EventBusSubscriber(modid="gd656killicon",value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.MOD)
public final class BattlefieldFontResources {
    public static final ResourceLocation FONT=ResourceLocation.fromNamespaceAndPath("gd656killicon","external");
    private static boolean available;
    private BattlefieldFontResources(){}
    public static boolean available(){return available;}
    @SubscribeEvent public static void register(RegisterClientReloadListenersEvent event){
        event.registerReloadListener((ResourceManagerReloadListener)resources->available=resources.getResource(FONT.withPrefix("font/").withSuffix(".json")).isPresent());
    }
}
