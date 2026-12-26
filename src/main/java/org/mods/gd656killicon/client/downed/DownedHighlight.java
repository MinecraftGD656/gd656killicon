package org.mods.gd656killicon.client.downed;

import java.util.UUID;
import net.minecraft.world.entity.Entity;
import org.mods.gd656killicon.client.gui.theme.BattlefieldUiTheme;

/** The native server marker grants the target; Minecraft owns the outline framebuffer. */
public final class DownedHighlight {
    private static UUID target;
    private DownedHighlight() {}
    public static void target(UUID id) {target=id;}
    public static boolean matches(Entity entity) {return target!=null&&DownedClient.visible()&&target.equals(entity.getUUID());}
    public static int color() {return switch(BattlefieldUiTheme.current()){case BF1->0xe5836b;case BF2042->0xff7852;case BF6->0xedc1aa;};}
}
