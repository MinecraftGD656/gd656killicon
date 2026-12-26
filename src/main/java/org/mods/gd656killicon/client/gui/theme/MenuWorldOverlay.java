package org.mods.gd656killicon.client.gui.theme;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.mods.gd656killicon.client.gui.MainConfigScreen;
import org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardScreen;
import org.mods.gd656killicon.client.gui.scoreboard.ScoreboardThemeScreen;

/** Keep the world backdrop while the active 656 menu owns foreground rendering. */
@Mod.EventBusSubscriber(modid="gd656killicon",value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class MenuWorldOverlay {
    private MenuWorldOverlay() {}
    public static boolean menuActive() {
        Screen screen=Minecraft.getInstance().screen;
        return screen instanceof org.mods.gd656killicon.client.gui.theme.lobby.BattlefieldLobbyScreen || screen instanceof MainConfigScreen || screen instanceof BattlefieldScoreboardScreen
            || screen instanceof ScoreboardThemeScreen
            || screen!=null && screen.getClass().getName().startsWith("org.mods.gd656conquest.client.loadout.screen.");
    }
    @SubscribeEvent public static void beforeHud(RenderGuiOverlayEvent.Pre event) {
        if(!menuActive())return;
        String namespace=event.getOverlay().id().getNamespace();
        if(namespace.equals("minecraft"))event.setCanceled(true);
        // Menu ownership starts on the opening frame, independently of the 20 Hz POV snapshot.
        if(namespace.equals("tacz"))
            org.mods.gd656killicon.client.gui.theme.compat.TaczHudAccess.cancelOriginal(event,true,true);
    }
    @SubscribeEvent public static void beforeHand(RenderHandEvent event) {
        if(menuActive())event.setCanceled(true);
    }
}
