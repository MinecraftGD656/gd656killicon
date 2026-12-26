package org.mods.gd656killicon.client.gui.theme;

import net.minecraft.client.Minecraft;
import org.mods.gd656killicon.client.gui.theme.lobby.BattlefieldLobbyScreen;

/** Native child pages use one logical viewport during layout, callbacks and rendering. */
public final class BattlefieldPageViewport {
    private BattlefieldPageViewport() {}
    public static int width() {
        return BattlefieldLobbyScreen.pageViewportActive()?BattlefieldLobbyScreen.PAGE_WIDTH:Minecraft.getInstance().getWindow().getGuiScaledWidth();
    }
    public static int height() {
        return BattlefieldLobbyScreen.pageViewportActive()?BattlefieldLobbyScreen.PAGE_HEIGHT:Minecraft.getInstance().getWindow().getGuiScaledHeight();
    }
}
