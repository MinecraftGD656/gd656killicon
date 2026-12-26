package org.mods.gd656killicon.client.sounds;

import java.util.EnumMap;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.mods.gd656killicon.client.config.ClientConfigManager;
import org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.Theme;
import org.mods.gd656killicon.client.gui.theme.BattlefieldUiTheme;

/** UI state edges only; original combat and downed event owners keep their existing sound calls. */
@Mod.EventBusSubscriber(modid = "gd656killicon", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class BattlefieldAudio {
    public enum Event {
        UI_SELECT(.12f), UI_CONFIRM(.20f), UI_BACK(.12f), UI_DENIED(.16f),
        SUPPORT_SELECT(.14f), SUPPORT_CONFIRM(.23f),
        DEPLOY_SELECT(.14f), DEPLOY_CONFIRM(.25f), MATCH_FOUND(.23f);
        public final float volume;
        Event(float volume) { this.volume = volume; }
    }
    private static final EnumMap<Event, Long> LAST = new EnumMap<>(Event.class);
    private static SimpleSoundInstance ui, announcement;
    private static Theme theme;
    private BattlefieldAudio() {}

    public static void play(Event event) {
        Minecraft mc = Minecraft.getInstance();
        synchronize();
        if (!ClientConfigManager.isEnableSound() || ClientConfigManager.getSoundVolume() <= 0 || mc.options.getSoundSourceVolume(SoundSource.MASTER) <= 0) return;
        long now = System.nanoTime(); Long previous = LAST.get(event);
        if (previous != null && now - previous < 70_000_000L) return;
        LAST.put(event, now);
        String name = "battlefield_audio." + theme.name().toLowerCase(Locale.ROOT) + "." + event.name().toLowerCase(Locale.ROOT);
        var sound = SimpleSoundInstance.forUI(SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("gd656killicon", name)),
            1, Math.min(.55f, event.volume * ClientConfigManager.getSoundVolume() / 100f));
        if (event == Event.MATCH_FOUND) { if (announcement != null) mc.getSoundManager().stop(announcement); announcement = sound; }
        else { if (ui != null) mc.getSoundManager().stop(ui); ui = sound; }
        mc.getSoundManager().play(sound);
    }
    private static void synchronize() {
        Theme current = BattlefieldUiTheme.current();
        if (theme != current) { stop(); LAST.clear(); theme = current; }
    }
    private static void stop() {
        var manager = Minecraft.getInstance().getSoundManager();
        if (ui != null) { manager.stop(ui); ui = null; }
        if (announcement != null) { manager.stop(announcement); announcement = null; }
    }
    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        synchronize();
        float master = Minecraft.getInstance().options.getSoundSourceVolume(SoundSource.MASTER);
        ExternalSoundManager.updatePlaybackVolume(master);
        if (master <= 0 || !ClientConfigManager.isEnableSound() || ClientConfigManager.getSoundVolume() <= 0) stop();
    }
}
