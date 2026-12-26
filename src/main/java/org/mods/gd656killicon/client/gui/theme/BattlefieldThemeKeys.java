package org.mods.gd656killicon.client.gui.theme;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

/** One F6 press changes the shared theme in the world and every open screen. */
@Mod.EventBusSubscriber(modid="gd656killicon", value=Dist.CLIENT, bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class BattlefieldThemeKeys {
    private static boolean down;
    private BattlefieldThemeKeys() {}

    private static void press() {
        if(!down) BattlefieldUiTheme.cycle();
        down=true;
    }

    @SubscribeEvent public static void inWorld(InputEvent.Key event) {
        if(event.getKey()!=GLFW.GLFW_KEY_F6)return;
        if(event.getAction()==GLFW.GLFW_RELEASE){down=false;return;}
        if(event.getAction()==GLFW.GLFW_PRESS && Minecraft.getInstance().screen==null)press();
    }

    @SubscribeEvent public static void inScreen(ScreenEvent.KeyPressed.Pre event) {
        if(event.getKeyCode()!=GLFW.GLFW_KEY_F6)return;
        press();
        event.setCanceled(true);
    }

    @SubscribeEvent public static void released(ScreenEvent.KeyReleased.Pre event) {
        if(event.getKeyCode()==GLFW.GLFW_KEY_F6)down=false;
    }
}
