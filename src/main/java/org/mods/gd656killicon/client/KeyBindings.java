package org.mods.gd656killicon.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;
import org.mods.gd656killicon.client.gui.MainConfigScreen;
import org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardScreen;

public class KeyBindings {
    public static final String CATEGORY = "key.categories.gd656killicon";
    public static final String OPEN_CONFIG_KEY = "key.gd656killicon.open_config";
    public static final String OPEN_SCOREBOARD_KEY = "key.gd656killicon.open_scoreboard";

    public static final KeyMapping OPEN_CONFIG = new KeyMapping(
            OPEN_CONFIG_KEY,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_G,
            CATEGORY
    );

    public static final KeyMapping OPEN_SCOREBOARD = new KeyMapping(
            OPEN_SCOREBOARD_KEY,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_TAB,
            CATEGORY
    );

    /**
     * 检查给定的键码是否匹配指定的按键绑定
     */
    public static boolean matches(KeyMapping mapping, int keyCode) {
        return mapping.getKey().getValue() == keyCode;
    }

    public static void onKeyInput(int key, int action) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        handleScoreboardKey(mc, key, action);

    }

    private static void handleScoreboardKey(Minecraft mc, int key, int action) {
        if (!matches(OPEN_SCOREBOARD, key)) return;

        if (action == GLFW.GLFW_PRESS) {
            if (mc.screen == null) {
                mc.setScreen(org.mods.gd656killicon.client.gui.theme.BattlefieldAccessibility.classic()?new MainConfigScreen(null,3,true):new BattlefieldScoreboardScreen());
            }
        } else if (action == GLFW.GLFW_RELEASE) {
            if (mc.screen instanceof BattlefieldScoreboardScreen screen) {
                screen.releaseShortcut();
                return;
            }
            if (mc.screen instanceof MainConfigScreen screen && screen.isQuickScoreboardMode() && screen.shouldCloseQuickScoreboardOnRelease()) {
                mc.setScreen(null);
            }
        }
    }

    public static void handleConfigKey() {
        Minecraft mc=Minecraft.getInstance();
        while (OPEN_CONFIG.consumeClick()) {
            if(mc.player==null||mc.screen!=null)continue;
            mc.setScreen(org.mods.gd656killicon.client.gui.theme.BattlefieldAccessibility.classic()?new MainConfigScreen(null):new org.mods.gd656killicon.client.gui.theme.lobby.BattlefieldLobbyScreen(null,org.mods.gd656killicon.client.gui.theme.lobby.BattlefieldLobbyLayout.Section.SETTINGS));
        }
    }
}
