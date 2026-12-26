package org.mods.gd656killicon.client.downed;

import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Carries an explicit close request through Minecraft's dead-player screen fallback. */
public final class DownedScreenRequest {
    private static final Screen CLOSE=new Screen(Component.empty()) {};
    private static BooleanSupplier owner=()->false;
    private DownedScreenRequest() {}
    public static void bind(BooleanSupplier nativeOwner){owner=nativeOwner;}
    public static Screen resolve(Screen requested){return requested==null&&owner.getAsBoolean()?CLOSE:requested;}
    public static boolean isClose(Screen requested){return requested==CLOSE;}
}
