package org.mods.gd656killicon.client.gui.theme;

import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import org.mods.gd656killicon.client.config.ClientConfigManager;
import org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.Theme;
import org.mods.gd656killicon.client.gui.theme.BattlefieldCountdownTimeline.Cue;

/** Short original cue assets, played through Minecraft's resource and volume lifecycle. */
final class BattlefieldCountdownSound {
    private static Theme theme;
    private static SimpleSoundInstance active;
    private BattlefieldCountdownSound() {}
    static void synchronize(Theme current) {
        if (theme != current) { stop(); theme = current; }
        if (!ClientConfigManager.isEnableSound() || ClientConfigManager.getSoundVolume() == 0) stop();
    }
    static void play(Theme current, Cue cue) {
        synchronize(current);
        if (cue == Cue.NONE || !ClientConfigManager.isEnableSound()) return;
        float volume = Math.min(1, ClientConfigManager.getSoundVolume() / 100f * .22f);
        if (volume <= 0) return;
        stop();
        String name = "countdown." + current.name().toLowerCase(Locale.ROOT) + "." + cue.name().toLowerCase(Locale.ROOT);
        var sound = SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("gd656killicon", name));
        active = SimpleSoundInstance.forUI(sound, 1, volume);
        Minecraft.getInstance().getSoundManager().play(active);
    }
    static void stop() {
        if (active != null) { Minecraft.getInstance().getSoundManager().stop(active); active = null; }
    }
}
