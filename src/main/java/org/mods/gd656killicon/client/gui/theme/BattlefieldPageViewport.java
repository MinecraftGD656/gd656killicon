package org.mods.gd656killicon.client.gui.theme;

import net.minecraft.client.Minecraft;
import org.mods.gd656killicon.client.gui.theme.lobby.BattlefieldLobbyScreen;

/** Native child pages use one logical viewport during layout, callbacks and rendering. */
public final class BattlefieldPageViewport {
    /** MainConfigScreen 底部操作条（个人档案 / 组队与好友 / 显示与兼容）占用的高度。 */
    public static final int FOOTER_HEIGHT = 28;
    private BattlefieldPageViewport() {}
    public static int width() {
        return BattlefieldLobbyScreen.pageViewportActive()?BattlefieldLobbyScreen.PAGE_WIDTH:Minecraft.getInstance().getWindow().getGuiScaledWidth();
    }
    public static int height() {
        return BattlefieldLobbyScreen.pageViewportActive()?BattlefieldLobbyScreen.PAGE_HEIGHT:Minecraft.getInstance().getWindow().getGuiScaledHeight();
    }
    /** 配置界面真正可用的高度：整屏高度减去底部操作条，布局与命中判定都必须用它。 */
    public static int contentHeight() {
        return height() - FOOTER_HEIGHT;
    }
}
