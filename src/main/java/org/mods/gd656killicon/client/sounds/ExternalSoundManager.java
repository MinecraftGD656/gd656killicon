package org.mods.gd656killicon.client.sounds;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import org.mods.gd656killicon.client.bridge.ClientBridge;
import org.mods.gd656killicon.Gd656killicon;
import org.mods.gd656killicon.client.config.ClientConfigManager;
import org.mods.gd656killicon.client.config.ConfigManager;
import org.mods.gd656killicon.client.config.ValorantStyleCatalog;
import org.mods.gd656killicon.client.util.ClientMessageLogger;

import javax.sound.sampled.*;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.Future;
import java.util.concurrent.Semaphore;
import java.util.concurrent.CancellationException;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;


public class ExternalSoundManager {
    private static final Path CONFIG_ASSETS_DIR = ClientBridge.loader().getConfigDir().resolve("gd656killicon/assets");
    private static final Path COMMON_SOUNDS_DIR = CONFIG_ASSETS_DIR.resolve("common").resolve("sounds");
    private static final String SOUND_SELECTION_FILE = "sound_selection.json";
    private static final String CUSTOM_SOUND_LABELS_FILE = "custom_sound_labels.json";
    private static final String CUSTOM_SOUND_PREFIX = "custom_";
    private static final long CACHE_BYTES = 64L * 1024 * 1024;
    private static final BattlefieldAudioBank<SoundData> SOUND_BANKS = new BattlefieldAudioBank<>(CACHE_BYTES, 3, value -> value.pcmData.length);
    private static volatile Map<String, SoundData> COMMON_CACHE = Map.of();
    private static volatile Future<?> pendingReload;
    private static final Map<String, Long> SOUND_LAST_PLAY_TIMES = new ConcurrentHashMap<>();
    private static final Map<String, Boolean> BLOCKING_STATUS = new ConcurrentHashMap<>();
    private static final ThreadPoolExecutor SOUND_IO_THREAD_POOL = new ThreadPoolExecutor(1, 1, 0, TimeUnit.MILLISECONDS,
        new LinkedBlockingQueue<>(), createThreadFactory("gd656-sound-io"));
    private static final ExecutorService SOUND_PLAYBACK_THREAD_POOL = Executors.newFixedThreadPool(8, createThreadFactory("gd656-sound-play"));
    private static final Semaphore VOICES = new Semaphore(8);
    private static final AtomicLong PLAY_GENERATION = new AtomicLong();
    private static final Set<SourceDataLine> PLAYING_LINES = ConcurrentHashMap.newKeySet();
    private static volatile float playbackMaster = 1;
    private static volatile int playbackVolume = 100;
    private static final long SOUND_COOLDOWN = 10_000_000L;
    private static final String[] DEFAULT_SOUNDS = {
        "combokillsound_1_cf.ogg",
        "combokillsound_2_cf.ogg",
        "combokillsound_3_cf.ogg",
        "combokillsound_4_cf.ogg",
        "combokillsound_5_cf.ogg",
        "combokillsound_6_cf.ogg",
        "valorant_primekill_1.ogg",
        "valorant_primekill_2.ogg",
        "valorant_primekill_3.ogg",
        "valorant_primekill_4.ogg",
        "valorant_primekill_5.ogg",
        "valorant_glitchpopkill_1.ogg",
        "valorant_glitchpopkill_2.ogg",
        "valorant_glitchpopkill_3.ogg",
        "valorant_glitchpopkill_4.ogg",
        "valorant_glitchpopkill_5.ogg",
        "valorant_singularitykill_1.ogg",
        "valorant_singularitykill_2.ogg",
        "valorant_singularitykill_3.ogg",
        "valorant_singularitykill_4.ogg",
        "valorant_singularitykill_5.ogg",
        "valorant_gaiavengeancekill_1.ogg",
        "valorant_gaiavengeancekill_2.ogg",
        "valorant_gaiavengeancekill_3.ogg",
        "valorant_gaiavengeancekill_4.ogg",
        "valorant_gaiavengeancekill_5.ogg",
        "valorant_bubblegumdeathwishkill_1.ogg",
        "valorant_bubblegumdeathwishkill_2.ogg",
        "valorant_bubblegumdeathwishkill_3.ogg",
        "valorant_bubblegumdeathwishkill_4.ogg",
        "valorant_bubblegumdeathwishkill_5.ogg",
        "valorant_champions2021kill_1.ogg",
        "valorant_champions2021kill_2.ogg",
        "valorant_champions2021kill_3.ogg",
        "valorant_champions2021kill_4.ogg",
        "valorant_champions2021kill_5.ogg",
        "valorant_preludetochaoskill_1.ogg",
        "valorant_preludetochaoskill_2.ogg",
        "valorant_preludetochaoskill_3.ogg",
        "valorant_preludetochaoskill_4.ogg",
        "valorant_preludetochaoskill_5.ogg",
        "valorant_primordiumkill_1.ogg",
        "valorant_primordiumkill_2.ogg",
        "valorant_primordiumkill_3.ogg",
        "valorant_primordiumkill_4.ogg",
        "valorant_primordiumkill_5.ogg",
        "valorant_radiantcrisis001kill_1.ogg",
        "valorant_radiantcrisis001kill_2.ogg",
        "valorant_radiantcrisis001kill_3.ogg",
        "valorant_radiantcrisis001kill_4.ogg",
        "valorant_radiantcrisis001kill_5.ogg",
        "valorant_rgx11zprokill_1.ogg",
        "valorant_rgx11zprokill_2.ogg",
        "valorant_rgx11zprokill_3.ogg",
        "valorant_rgx11zprokill_4.ogg",
        "valorant_rgx11zprokill_5.ogg",
        "valorant_headshot.ogg",
        "explosionkillsound_df.ogg",
        "headshotkillsound_df.ogg",
        "critkillsound_df.ogg",
        "hitsound_df.ogg",
        "killsound_df.ogg",
        "defaulticonsound_df.ogg",
        "cardkillsound_default_cs.ogg",
        "cardkillsound_headshot_cs.ogg",
        "cardkillsound_explosion_cs.ogg",
        "cardkillsound_crit_cs.ogg",
        "cardkillsound_armorheadshot_cs.ogg",
        "killsound_bf1.ogg",
        "headshotkillsound_bf1.ogg",
        "killsound_bf5.ogg",
        "headshotkillsound_bf5.ogg",
        "vehiclekillsound_bf5.ogg",
        "killsound_bf6.ogg",
        "headshotkillsound_bf6.ogg",
        "hitsound_bf6.ogg",
        "assistsound_bf6.ogg",
        "addscore_df.ogg",
        "honorkillsound_normal.ogg",
        "honorkillsound_high.ogg"
    };
    private static final Set<String> DEFAULT_SOUND_SET = new HashSet<>(Arrays.asList(DEFAULT_SOUNDS));
    private static final Map<String, Map<String, SoundBackup>> PENDING_SOUND_BACKUPS = new ConcurrentHashMap<>();
    private static final Map<String, byte[]> DEFAULT_SOUND_BYTES = new ConcurrentHashMap<>();
    private static final Map<String, Map<String, String>> SOUND_SELECTIONS = new ConcurrentHashMap<>();
    private static final Map<String, Map<String, String>> SOUND_LABELS = new ConcurrentHashMap<>();
    private static final Map<String, Set<String>> PENDING_CUSTOM_SOUNDS = new ConcurrentHashMap<>();
    private static final Set<String> PENDING_SOUND_RESETS = new HashSet<>();
    private static Map<String, Map<String, String>> TEMP_SOUND_SELECTIONS = null;
    private static Map<String, Map<String, String>> TEMP_SOUND_LABELS = null;
    private static boolean isEditing = false;

    public static final String SLOT_COMMON_SCORE = "common_score";
    public static final String SLOT_COMMON_HIT = "common_hit";
    public static final String SLOT_COMMON_HEADSHOT_HIT = "common_headshot_hit";
    public static final String SLOT_SCROLLING_DEFAULT = "scrolling_default";
    public static final String SLOT_SCROLLING_HEADSHOT = "scrolling_headshot";
    public static final String SLOT_SCROLLING_EXPLOSION = "scrolling_explosion";
    public static final String SLOT_SCROLLING_CRIT = "scrolling_crit";
    public static final String SLOT_SCROLLING_ASSIST = "scrolling_assist";
    public static final String SLOT_SCROLLING_VEHICLE = "scrolling_vehicle";
    public static final String SLOT_BF1_DEFAULT = "bf1_default";
    public static final String SLOT_BF1_HEADSHOT = "bf1_headshot";
    public static final String SLOT_CARD_DEFAULT = "card_default";
    public static final String SLOT_CARD_HEADSHOT = "card_headshot";
    public static final String SLOT_CARD_EXPLOSION = "card_explosion";
    public static final String SLOT_CARD_CRIT = "card_crit";
    public static final String SLOT_CARD_ARMOR_HEADSHOT = "card_armor_headshot";
    public static final String SLOT_COMBO_1 = "combo_1";
    public static final String SLOT_COMBO_2 = "combo_2";
    public static final String SLOT_COMBO_3 = "combo_3";
    public static final String SLOT_COMBO_4 = "combo_4";
    public static final String SLOT_COMBO_5 = "combo_5";
    public static final String SLOT_COMBO_6 = "combo_6";
    public static final String SLOT_VALORANT_1 = "valorant_1";
    public static final String SLOT_VALORANT_2 = "valorant_2";
    public static final String SLOT_VALORANT_3 = "valorant_3";
    public static final String SLOT_VALORANT_4 = "valorant_4";
    public static final String SLOT_VALORANT_5 = "valorant_5";
    public static final String SLOT_HONOR_NORMAL = "honor_normal";
    public static final String SLOT_HONOR_HIGH = "honor_high";

    public enum SoundElementGroup {
        COMMON("gd656killicon.client.gui.config.sound.group.common"),
        SCROLLING("gd656killicon.client.gui.config.sound.group.scrolling"),
        BATTLEFIELD1("gd656killicon.client.gui.config.sound.group.battlefield1"),
        CARD("gd656killicon.client.gui.config.sound.group.card"),
        COMBO("gd656killicon.client.gui.config.sound.group.combo"),
        VALORANT("gd656killicon.client.gui.config.sound.group.valorant"),
        HONOR("gd656killicon.client.gui.config.sound.group.honor");

        private final String titleKey;

        SoundElementGroup(String titleKey) {
            this.titleKey = titleKey;
        }

        public String titleKey() {
            return titleKey;
        }
    }

    public record SoundSlotDefinition(SoundElementGroup group, String titleKey, String slotId) {
    }

    private static final List<SoundSlotDefinition> SOUND_SLOT_DEFINITIONS = List.of(
        new SoundSlotDefinition(SoundElementGroup.COMMON, "gd656killicon.client.gui.config.sound.subgroup.common.score", SLOT_COMMON_SCORE),
        new SoundSlotDefinition(SoundElementGroup.COMMON, "gd656killicon.client.gui.config.sound.subgroup.common.hit", SLOT_COMMON_HIT),
        new SoundSlotDefinition(SoundElementGroup.COMMON, "gd656killicon.client.gui.config.sound.subgroup.common.headshot", SLOT_COMMON_HEADSHOT_HIT),
        new SoundSlotDefinition(SoundElementGroup.SCROLLING, "gd656killicon.client.gui.config.sound.subgroup.scrolling.default", SLOT_SCROLLING_DEFAULT),
        new SoundSlotDefinition(SoundElementGroup.SCROLLING, "gd656killicon.client.gui.config.sound.subgroup.scrolling.headshot", SLOT_SCROLLING_HEADSHOT),
        new SoundSlotDefinition(SoundElementGroup.SCROLLING, "gd656killicon.client.gui.config.sound.subgroup.scrolling.explosion", SLOT_SCROLLING_EXPLOSION),
        new SoundSlotDefinition(SoundElementGroup.SCROLLING, "gd656killicon.client.gui.config.sound.subgroup.scrolling.crit", SLOT_SCROLLING_CRIT),
        new SoundSlotDefinition(SoundElementGroup.SCROLLING, "gd656killicon.client.gui.config.sound.subgroup.scrolling.vehicle", SLOT_SCROLLING_VEHICLE),
        new SoundSlotDefinition(SoundElementGroup.SCROLLING, "gd656killicon.client.gui.config.sound.subgroup.scrolling.assist", SLOT_SCROLLING_ASSIST),
        new SoundSlotDefinition(SoundElementGroup.BATTLEFIELD1, "gd656killicon.client.gui.config.sound.subgroup.bf1.default", SLOT_BF1_DEFAULT),
        new SoundSlotDefinition(SoundElementGroup.BATTLEFIELD1, "gd656killicon.client.gui.config.sound.subgroup.bf1.headshot", SLOT_BF1_HEADSHOT),
        new SoundSlotDefinition(SoundElementGroup.CARD, "gd656killicon.client.gui.config.sound.subgroup.card.default", SLOT_CARD_DEFAULT),
        new SoundSlotDefinition(SoundElementGroup.CARD, "gd656killicon.client.gui.config.sound.subgroup.card.headshot", SLOT_CARD_HEADSHOT),
        new SoundSlotDefinition(SoundElementGroup.CARD, "gd656killicon.client.gui.config.sound.subgroup.card.explosion", SLOT_CARD_EXPLOSION),
        new SoundSlotDefinition(SoundElementGroup.CARD, "gd656killicon.client.gui.config.sound.subgroup.card.crit", SLOT_CARD_CRIT),
        new SoundSlotDefinition(SoundElementGroup.CARD, "gd656killicon.client.gui.config.sound.subgroup.card.armor_headshot", SLOT_CARD_ARMOR_HEADSHOT),
        new SoundSlotDefinition(SoundElementGroup.COMBO, "gd656killicon.client.gui.config.sound.subgroup.combo.1", SLOT_COMBO_1),
        new SoundSlotDefinition(SoundElementGroup.COMBO, "gd656killicon.client.gui.config.sound.subgroup.combo.2", SLOT_COMBO_2),
        new SoundSlotDefinition(SoundElementGroup.COMBO, "gd656killicon.client.gui.config.sound.subgroup.combo.3", SLOT_COMBO_3),
        new SoundSlotDefinition(SoundElementGroup.COMBO, "gd656killicon.client.gui.config.sound.subgroup.combo.4", SLOT_COMBO_4),
        new SoundSlotDefinition(SoundElementGroup.COMBO, "gd656killicon.client.gui.config.sound.subgroup.combo.5", SLOT_COMBO_5),
        new SoundSlotDefinition(SoundElementGroup.COMBO, "gd656killicon.client.gui.config.sound.subgroup.combo.6", SLOT_COMBO_6),
        new SoundSlotDefinition(SoundElementGroup.VALORANT, "gd656killicon.client.gui.config.sound.subgroup.valorant.1", SLOT_VALORANT_1),
        new SoundSlotDefinition(SoundElementGroup.VALORANT, "gd656killicon.client.gui.config.sound.subgroup.valorant.2", SLOT_VALORANT_2),
        new SoundSlotDefinition(SoundElementGroup.VALORANT, "gd656killicon.client.gui.config.sound.subgroup.valorant.3", SLOT_VALORANT_3),
        new SoundSlotDefinition(SoundElementGroup.VALORANT, "gd656killicon.client.gui.config.sound.subgroup.valorant.4", SLOT_VALORANT_4),
        new SoundSlotDefinition(SoundElementGroup.VALORANT, "gd656killicon.client.gui.config.sound.subgroup.valorant.5", SLOT_VALORANT_5),
        new SoundSlotDefinition(SoundElementGroup.HONOR, "gd656killicon.client.gui.config.sound.subgroup.honor.normal", SLOT_HONOR_NORMAL),
        new SoundSlotDefinition(SoundElementGroup.HONOR, "gd656killicon.client.gui.config.sound.subgroup.honor.high", SLOT_HONOR_HIGH)
    );

    private static final List<String> SOUND_SLOT_IDS = Arrays.asList(
        SLOT_COMMON_SCORE,
        SLOT_COMMON_HIT,
        SLOT_COMMON_HEADSHOT_HIT,
        SLOT_SCROLLING_DEFAULT,
        SLOT_SCROLLING_HEADSHOT,
        SLOT_SCROLLING_EXPLOSION,
        SLOT_SCROLLING_CRIT,
        SLOT_SCROLLING_ASSIST,
        SLOT_SCROLLING_VEHICLE,
        SLOT_BF1_DEFAULT,
        SLOT_BF1_HEADSHOT,
        SLOT_CARD_DEFAULT,
        SLOT_CARD_HEADSHOT,
        SLOT_CARD_EXPLOSION,
        SLOT_CARD_CRIT,
        SLOT_CARD_ARMOR_HEADSHOT,
        SLOT_COMBO_1,
        SLOT_COMBO_2,
        SLOT_COMBO_3,
        SLOT_COMBO_4,
        SLOT_COMBO_5,
        SLOT_COMBO_6,
        SLOT_VALORANT_1,
        SLOT_VALORANT_2,
        SLOT_VALORANT_3,
        SLOT_VALORANT_4,
        SLOT_VALORANT_5
    );

    public static void init() {
        ensureAllPresetsSoundFiles(false);
        loadSoundSelections();
        loadSoundLabels();
        reload();
    }

    public static List<SoundSlotDefinition> getSoundSlotDefinitions() {
        return SOUND_SLOT_DEFINITIONS;
    }

    public static void startEditing() {
        if (isEditing) {
            return;
        }
        TEMP_SOUND_SELECTIONS = deepCopyStringMap(SOUND_SELECTIONS);
        TEMP_SOUND_LABELS = deepCopyStringMap(SOUND_LABELS);
        isEditing = true;
    }

    public static void saveChanges() {
        if (isEditing) {
            SOUND_SELECTIONS.clear();
            SOUND_SELECTIONS.putAll(TEMP_SOUND_SELECTIONS);
            SOUND_LABELS.clear();
            SOUND_LABELS.putAll(TEMP_SOUND_LABELS);
            TEMP_SOUND_SELECTIONS = null;
            TEMP_SOUND_LABELS = null;
            isEditing = false;
        }
        applyPendingSoundResets();
        saveSoundSelections();
        saveSoundLabels();
        confirmPendingSoundReplacements();
        clearPendingCustomSounds();
    }

    public static void discardChanges() {
        if (isEditing) {
            TEMP_SOUND_SELECTIONS = null;
            TEMP_SOUND_LABELS = null;
            isEditing = false;
        }
        PENDING_SOUND_RESETS.clear();
        revertPendingSoundReplacements();
        revertPendingCustomSounds();
    }

    public static void reload() {
        ensureAllPresetsSoundFiles(false);
        cancelReload();
        stopTransientSounds();
        ClientMessageLogger.chatInfo("gd656killicon.client.sound.reloading");
        String currentPresetId = ConfigManager.getCurrentPresetId();
        var ticket = SOUND_BANKS.request(currentPresetId, true);
        Map<String, SoundData> loaded = readBank(currentPresetId);
        if (SOUND_BANKS.publish(ticket, loaded)) {
            ClientMessageLogger.chatSuccess("gd656killicon.client.sound.reload_success", currentPresetId, loaded.size());
            pendingReload = SOUND_IO_THREAD_POOL.submit(() -> prewarmThemes(ticket));
        }
    }

    public static void reloadAsync() {
        String preset = ConfigManager.getCurrentPresetId();
        boolean fresh = java.util.Objects.equals(preset, SOUND_BANKS.requested());
        cancelReload();
        stopTransientSounds();
        var ticket = SOUND_BANKS.request(preset, fresh);
        if (ticket.ready()) return;
        pendingReload = SOUND_IO_THREAD_POOL.submit(() -> {
            try {
                ensureSoundFilesForPreset(preset, false);
                Map<String, SoundData> loaded = readBank(preset);
                if (SOUND_BANKS.publish(ticket, loaded)) {
                    ClientMessageLogger.info("Async sound reload success for preset %s: %d loaded.", preset, loaded.size());
                    prewarmThemes(ticket);
                }
            } catch (CancellationException e) {
                // A newer selected preset owns publication.
            } catch (Exception e) {
                ClientMessageLogger.error("Async sound reload failed: %s", e.getMessage());
            }
        });
    }

    public static void clearCache() {
        cancelReload(); SOUND_BANKS.clear(); COMMON_CACHE = Map.of(); stopTransientSounds();
    }

    private static void cancelReload() {
        Future<?> pending = pendingReload;
        if (pending != null) {
            pending.cancel(true);
            if (pending instanceof Runnable task) SOUND_IO_THREAD_POOL.remove(task);
        }
    }

    private static void prewarmThemes(BattlefieldAudioBank.Ticket ticket) {
        for (String preset : List.of("00042", "00043", "00044")) {
            if (!SOUND_BANKS.current(ticket) || Thread.currentThread().isInterrupted()) return;
            if (!SOUND_BANKS.contains(preset)) SOUND_BANKS.prewarm(ticket, preset, readBank(preset));
        }
    }

    private static void ensureAllPresetsSoundFiles(boolean forceReset) {
        ensureCommonSoundFiles(forceReset);
        Set<String> presets = ConfigManager.getPresetIds();
        ensureSoundFilesForPreset("00001", forceReset);
        ensureSoundFilesForPreset("00002", forceReset);
        
        for (String presetId : presets) {
            ensureSoundFilesForPreset(presetId, forceReset);
        }
    }

    public static void ensureSoundFilesForPreset(String presetId) {
        ensureSoundFilesForPreset(presetId, false);
    }

    public static void ensureSoundFilesForPreset(String presetId, boolean forceReset) {
        try {
            Path presetDir = CONFIG_ASSETS_DIR.resolve(presetId).resolve("sounds");
            if (!Files.exists(presetDir)) {
                Files.createDirectories(presetDir);
            }

            for (String soundName : DEFAULT_SOUNDS) {
                Path targetPath = presetDir.resolve(soundName);
                String baseName = resolveBaseName(soundName);
                Path wavPath = presetDir.resolve(baseName + ".wav");
                if (forceReset) {
                    Files.deleteIfExists(targetPath);
                    Files.deleteIfExists(wavPath);
                }
            }
        } catch (IOException e) {
            ClientMessageLogger.error("gd656killicon.client.sound.init_fail", presetId, e.getMessage());
        }
    }

    public static java.util.List<String> getDefaultSoundNames() {
        return Arrays.asList(DEFAULT_SOUNDS);
    }

    public static List<String> getOfficialSoundFileNames() {
        return Arrays.asList(DEFAULT_SOUNDS);
    }

    public static List<String> getCustomSoundBaseNames(String presetId) {
        if (presetId == null) {
            return Collections.emptyList();
        }
        if (PENDING_SOUND_RESETS.contains(presetId)) {
            return Collections.emptyList();
        }
        Path presetDir = CONFIG_ASSETS_DIR.resolve(presetId).resolve("sounds");
        if (!Files.exists(presetDir)) {
            return Collections.emptyList();
        }
        List<String> result = new ArrayList<>();
        try (var paths = Files.list(presetDir)) {
            paths.forEach(path -> {
                String name = path.getFileName().toString();
                if (name.startsWith(CUSTOM_SOUND_PREFIX) && (name.endsWith(".ogg") || name.endsWith(".wav"))) {
                    result.add(resolveBaseName(name));
                }
            });
        } catch (IOException ignored) {
        }
        Collections.sort(result);
        return result;
    }

    public static Map<String, String> getCustomSoundLabels(String presetId) {
        ensureSoundLabelsLoaded(presetId);
        return getActiveSoundLabels().getOrDefault(presetId, new HashMap<>());
    }

    public static String getSoundDisplayName(String presetId, String baseName) {
        if (baseName == null) {
            return "";
        }
        if (baseName.startsWith(CUSTOM_SOUND_PREFIX)) {
            Map<String, String> labels = getCustomSoundLabels(presetId);
            return labels.getOrDefault(baseName, baseName);
        }
        for (String soundName : DEFAULT_SOUNDS) {
            if (resolveBaseName(soundName).equals(baseName)) {
                return soundName;
            }
        }
        return baseName + ".ogg";
    }

    public static String getSelectedSoundBaseName(String presetId, String slotId) {
        ensureSoundSelectionsLoaded(presetId);
        Map<String, String> selections = getActiveSoundSelections().getOrDefault(presetId, new HashMap<>());
        String selected = selections.get(slotId);
        if (selected == null || selected.isEmpty()) {
            return getDefaultSoundBaseName(presetId, slotId);
        }
        return selected;
    }

    public static boolean isSoundSelectionModified(String presetId, String slotId) {
        String selected = getSelectedSoundBaseName(presetId, slotId);
        String def = getDefaultSoundBaseName(presetId, slotId);
        return def != null && !def.equals(selected);
    }

    public static void setSoundSelection(String presetId, String slotId, String baseName) {
        if (presetId == null || slotId == null || baseName == null) {
            return;
        }
        ensureSoundSelectionsLoaded(presetId);
        Map<String, String> selections = getActiveSoundSelections().computeIfAbsent(presetId, k -> new ConcurrentHashMap<>());
        selections.put(slotId, baseName);
        refreshSoundCache(presetId, baseName);
        if (!isEditing) {
            saveSoundSelections();
        }
    }

    public static void resetSoundSelectionToDefault(String presetId, String slotId) {
        String def = getDefaultSoundBaseName(presetId, slotId);
        if (def != null) {
            setSoundSelection(presetId, slotId, def);
        }
    }

    public static void markPendingSoundReset(String presetId) {
        if (presetId == null) {
            return;
        }
        ensureSoundSelectionsLoaded(presetId);
        ensureSoundLabelsLoaded(presetId);
        PENDING_SOUND_RESETS.add(presetId);
        for (String soundName : DEFAULT_SOUNDS) {
            resetSoundWithBackup(presetId, soundName);
        }
        Map<String, Map<String, String>> selections = getActiveSoundSelections();
        Map<String, String> defaults = new HashMap<>();
        for (String slotId : SOUND_SLOT_IDS) {
            String def = getDefaultSoundBaseName(presetId, slotId);
            if (def != null) {
                defaults.put(slotId, def);
            }
        }
        selections.put(presetId, defaults);
        getActiveSoundLabels().remove(presetId);
    }

    public static void playConfiguredSound(String presetId, String slotId) {
        playConfiguredSound(presetId, slotId, false);
    }

    public static void playConfiguredSound(String presetId, String slotId, boolean blocking) {
        playConfiguredSound(presetId, slotId, blocking, 1.0f);
    }

    public static void playConfiguredSound(String presetId, String slotId, boolean blocking, float volumeMultiplier) {
        String baseName = getSelectedSoundBaseName(presetId, slotId);
        if (baseName == null || baseName.isEmpty()) {
            return;
        }
        playSound(baseName, blocking, volumeMultiplier);
    }

    public static String createCustomSoundFromFile(String presetId, Path sourcePath, String originalName) {
        if (presetId == null || sourcePath == null) {
            return null;
        }
        String lower = sourcePath.toString().toLowerCase();
        String sourceExt = lower.endsWith(".ogg") ? ".ogg" : (lower.endsWith(".wav") ? ".wav" : null);
        if (sourceExt == null) {
            return null;
        }
        ensureSoundFilesForPreset(presetId, false);
        Path presetDir = CONFIG_ASSETS_DIR.resolve(presetId).resolve("sounds");
        int index = 1;
        String baseName;
        Path targetPath;
        do {
            baseName = CUSTOM_SOUND_PREFIX + index;
            targetPath = presetDir.resolve(baseName + sourceExt);
            index++;
        } while (Files.exists(targetPath));
        try {
            if (!Files.exists(targetPath.getParent())) {
                Files.createDirectories(targetPath.getParent());
            }
            Files.copy(sourcePath, targetPath, StandardCopyOption.REPLACE_EXISTING);
            if (isEditing) {
                markPendingCustomSound(presetId, targetPath.getFileName().toString());
            }
            updateCustomSoundLabel(presetId, baseName, originalName);
            refreshSoundCache(presetId, baseName);
            return baseName;
        } catch (IOException e) {
            ClientMessageLogger.error("gd656killicon.client.sound.replace_fail", presetId, sourcePath.toString(), e.getMessage());
            return null;
        }
    }

    public static byte[] readSoundBytes(String presetId, String baseName) throws IOException {
        Path path = getSoundPathForPreset(presetId, baseName);
        if (path == null || !Files.exists(path)) {
            throw new IOException("Missing sound: " + baseName);
        }
        return Files.readAllBytes(path);
    }

    public static boolean deleteCustomSound(String presetId, String baseName) {
        if (presetId == null || baseName == null) {
            return false;
        }
        ensureSoundSelectionsLoaded(presetId);
        String fileNameOgg = baseName + ".ogg";
        String fileNameWav = baseName + ".wav";
        Path presetDir = CONFIG_ASSETS_DIR.resolve(presetId).resolve("sounds");
        Path oggPath = presetDir.resolve(fileNameOgg);
        Path wavPath = presetDir.resolve(fileNameWav);
        Map<String, SoundBackup> presetBackups = PENDING_SOUND_BACKUPS.computeIfAbsent(presetId, k -> new ConcurrentHashMap<>());
        Set<String> pending = PENDING_CUSTOM_SOUNDS.get(presetId);
        try {
            boolean existedBefore = Files.exists(oggPath) || Files.exists(wavPath);
            if (pending == null || (!pending.contains(fileNameOgg) && !pending.contains(fileNameWav))) {
                backupFileIfNeeded(presetBackups, oggPath);
                backupFileIfNeeded(presetBackups, wavPath);
            }
            Files.deleteIfExists(oggPath);
            Files.deleteIfExists(wavPath);
            removeCustomSoundLabel(presetId, baseName);
            refreshSoundCache(presetId, baseName);
            if (pending != null) {
                pending.remove(fileNameOgg);
                pending.remove(fileNameWav);
            }
            Map<String, String> selections = getActiveSoundSelections().get(presetId);
            if (selections != null) {
                for (Map.Entry<String, String> entry : new HashMap<>(selections).entrySet()) {
                    if (baseName.equals(entry.getValue())) {
                        String def = getDefaultSoundBaseName(presetId, entry.getKey());
                        if (def != null) {
                            selections.put(entry.getKey(), def);
                        }
                    }
                }
            }
            if (!isEditing) {
                saveSoundSelections();
            }
            boolean missingAfter = !Files.exists(oggPath) && !Files.exists(wavPath);
            return missingAfter || !existedBefore;
        } catch (IOException e) {
            ClientMessageLogger.error("gd656killicon.client.sound.revert_fail", presetId, baseName, e.getMessage());
            return false;
        }
    }

    public static String getSoundExtensionForPreset(String presetId, String soundName) {
        if (presetId == null || soundName == null) {
            return "OGG";
        }
        String baseName = resolveBaseName(soundName);
        Path presetDir = CONFIG_ASSETS_DIR.resolve(presetId).resolve("sounds");
        Path oggPath = presetDir.resolve(baseName + ".ogg");
        if (Files.exists(oggPath)) {
            return "OGG";
        }
        Path wavPath = presetDir.resolve(baseName + ".wav");
        if (Files.exists(wavPath)) {
            return "WAV";
        }
        Path commonOgg = COMMON_SOUNDS_DIR.resolve(baseName + ".ogg");
        if (Files.exists(commonOgg)) {
            return "OGG";
        }
        Path commonWav = COMMON_SOUNDS_DIR.resolve(baseName + ".wav");
        if (Files.exists(commonWav)) {
            return "WAV";
        }
        return "OGG";
    }

    public static boolean replaceSoundWithBackup(String presetId, String soundName, Path sourcePath) {
        if (presetId == null || soundName == null || sourcePath == null) {
            return false;
        }
        if (!DEFAULT_SOUND_SET.contains(soundName)) {
            return false;
        }
        if (!Files.exists(sourcePath)) {
            return false;
        }
        String lower = sourcePath.toString().toLowerCase();
        String sourceExt = lower.endsWith(".ogg") ? ".ogg" : (lower.endsWith(".wav") ? ".wav" : null);
        if (sourceExt == null) {
            return false;
        }
        ensureSoundFilesForPreset(presetId, false);
        String baseName = resolveBaseName(soundName);
        Path presetDir = CONFIG_ASSETS_DIR.resolve(presetId).resolve("sounds");
        Path targetPath = presetDir.resolve(baseName + sourceExt);
        Path otherPath = presetDir.resolve(baseName + (".ogg".equals(sourceExt) ? ".wav" : ".ogg"));
        try {
            if (!Files.exists(targetPath.getParent())) {
                Files.createDirectories(targetPath.getParent());
            }
            Map<String, SoundBackup> presetBackups = PENDING_SOUND_BACKUPS.computeIfAbsent(presetId, k -> new ConcurrentHashMap<>());
            backupFileIfNeeded(presetBackups, targetPath);
            backupFileIfNeeded(presetBackups, otherPath);
            Files.deleteIfExists(otherPath);
            Files.copy(sourcePath, targetPath, StandardCopyOption.REPLACE_EXISTING);
            refreshSoundCache(presetId, baseName);
            return true;
        } catch (IOException e) {
            ClientMessageLogger.error("gd656killicon.client.sound.replace_fail", presetId, soundName, e.getMessage());
            return false;
        }
    }

    public static boolean resetSoundWithBackup(String presetId, String soundName) {
        if (presetId == null || soundName == null) {
            return false;
        }
        if (!DEFAULT_SOUND_SET.contains(soundName)) {
            return false;
        }
        ensureSoundFilesForPreset(presetId, false);
        String baseName = resolveBaseName(soundName);
        Path presetDir = CONFIG_ASSETS_DIR.resolve(presetId).resolve("sounds");
        Path oggPath = presetDir.resolve(baseName + ".ogg");
        Path wavPath = presetDir.resolve(baseName + ".wav");
        try {
            if (!Files.exists(presetDir)) {
                Files.createDirectories(presetDir);
            }
            Map<String, SoundBackup> presetBackups = PENDING_SOUND_BACKUPS.computeIfAbsent(presetId, k -> new ConcurrentHashMap<>());
            backupFileIfNeeded(presetBackups, oggPath);
            backupFileIfNeeded(presetBackups, wavPath);
            Files.deleteIfExists(oggPath);
            Files.deleteIfExists(wavPath);
            refreshSoundCache(presetId, baseName);
            return true;
        } catch (IOException e) {
            ClientMessageLogger.error("gd656killicon.client.sound.reset_error", presetId, soundName, e.getMessage());
            return false;
        }
    }

    public static void confirmPendingSoundReplacements() {
        PENDING_SOUND_BACKUPS.clear();
    }

    public static void clearPendingSoundReplacementsForPreset(String presetId) {
        if (presetId == null) {
            return;
        }
        PENDING_SOUND_BACKUPS.remove(presetId);
    }

    public static void revertPendingSoundReplacements() {
        if (PENDING_SOUND_BACKUPS.isEmpty()) {
            return;
        }
        for (Map.Entry<String, Map<String, SoundBackup>> presetEntry : PENDING_SOUND_BACKUPS.entrySet()) {
            String presetId = presetEntry.getKey();
            for (Map.Entry<String, SoundBackup> entry : presetEntry.getValue().entrySet()) {
                String fileName = entry.getKey();
                SoundBackup backup = entry.getValue();
                Path targetPath = CONFIG_ASSETS_DIR.resolve(presetId).resolve("sounds").resolve(fileName);
                try {
                    if (backup.existed) {
                        Files.write(targetPath, backup.data);
                    } else {
                        Files.deleteIfExists(targetPath);
                    }
                    refreshSoundCache(presetId, resolveBaseName(fileName));
                } catch (IOException e) {
                    ClientMessageLogger.error("gd656killicon.client.sound.revert_fail", presetId, fileName, e.getMessage());
                }
            }
        }
        PENDING_SOUND_BACKUPS.clear();
    }

    public static void revertPendingSoundReplacementsForPreset(String presetId) {
        if (presetId == null) {
            return;
        }
        Map<String, SoundBackup> presetBackups = PENDING_SOUND_BACKUPS.get(presetId);
        if (presetBackups == null || presetBackups.isEmpty()) {
            return;
        }
        for (Map.Entry<String, SoundBackup> entry : presetBackups.entrySet()) {
            String fileName = entry.getKey();
            SoundBackup backup = entry.getValue();
            Path targetPath = CONFIG_ASSETS_DIR.resolve(presetId).resolve("sounds").resolve(fileName);
            try {
                if (backup.existed) {
                    Files.write(targetPath, backup.data);
                } else {
                    Files.deleteIfExists(targetPath);
                }
                refreshSoundCache(presetId, resolveBaseName(fileName));
            } catch (IOException e) {
                ClientMessageLogger.error("gd656killicon.client.sound.revert_fail", presetId, fileName, e.getMessage());
            }
        }
        PENDING_SOUND_BACKUPS.remove(presetId);
    }

    public static boolean hasPendingSoundChanges() {
        if (hasPendingSoundSelectionChanges()) {
            return true;
        }
        if (hasPendingSoundLabelChanges()) {
            return true;
        }
        if (!PENDING_CUSTOM_SOUNDS.isEmpty()) {
            return true;
        }
        if (!PENDING_SOUND_RESETS.isEmpty()) {
            return true;
        }
        for (Map<String, SoundBackup> presetBackups : PENDING_SOUND_BACKUPS.values()) {
            if (presetBackups != null && !presetBackups.isEmpty()) {
                return true;
            }
        }
        return false;
    }

    public static boolean isSoundModified(String presetId, String soundName) {
        if (presetId == null || soundName == null) {
            return false;
        }
        if (!DEFAULT_SOUND_SET.contains(soundName)) {
            return false;
        }
        String baseName = resolveBaseName(soundName);
        Path presetDir = CONFIG_ASSETS_DIR.resolve(presetId).resolve("sounds");
        Path oggPath = presetDir.resolve(baseName + ".ogg");
        Path wavPath = presetDir.resolve(baseName + ".wav");
        Path currentPath = Files.exists(oggPath) ? oggPath : (Files.exists(wavPath) ? wavPath : null);
        if (currentPath == null) {
            return false;
        }
        byte[] defaultBytes = getDefaultSoundBytes(soundName);
        if (defaultBytes == null) {
            return false;
        }
        try {
            byte[] currentBytes = Files.readAllBytes(currentPath);
            return !Arrays.equals(defaultBytes, currentBytes);
        } catch (IOException e) {
            return false;
        }
    }

    public static boolean resetSound(String presetId, String soundName) {
        if (presetId == null || soundName == null) return false;
        
        Map<String, SoundBackup> presetBackups = PENDING_SOUND_BACKUPS.get(presetId);
        if (presetBackups != null && presetBackups.containsKey(soundName)) {
            SoundBackup backup = presetBackups.remove(soundName);
            Path targetPath = CONFIG_ASSETS_DIR.resolve(presetId).resolve("sounds").resolve(soundName);
            try {
                if (backup.existed) {
                    Files.write(targetPath, backup.data);
                } else {
                    Files.deleteIfExists(targetPath);
                }
                if (presetBackups.isEmpty()) {
                    PENDING_SOUND_BACKUPS.remove(presetId);
                }
                refreshSoundCache(presetId, resolveBaseName(soundName));
                return true;
            } catch (IOException e) {
                ClientMessageLogger.error("gd656killicon.client.sound.revert_fail", presetId, soundName, e.getMessage());
                return false;
            }
        }

        if (isSoundModified(presetId, soundName)) {
            try {
                Path presetDir = CONFIG_ASSETS_DIR.resolve(presetId).resolve("sounds");
                Path targetPath = presetDir.resolve(soundName);
                String baseName = resolveBaseName(soundName);
                
                Files.deleteIfExists(presetDir.resolve(baseName + ".ogg"));
                Files.deleteIfExists(presetDir.resolve(baseName + ".wav"));
                
                ResourceLocation resourceLocation = ResourceLocation.fromNamespaceAndPath(Gd656killicon.MODID, "sounds/" + soundName);
                try (InputStream stream = Minecraft.getInstance().getResourceManager().getResource(resourceLocation).get().open()) {
                    Files.copy(stream, targetPath, StandardCopyOption.REPLACE_EXISTING);
                } catch (Exception e) {
                    try (InputStream stream = ExternalSoundManager.class.getResourceAsStream("/assets/gd656killicon/sounds/" + soundName)) {
                         if (stream != null) {
                             Files.copy(stream, targetPath, StandardCopyOption.REPLACE_EXISTING);
                         }
                    }
                }
                refreshSoundCache(presetId, baseName);
                return true;
            } catch (IOException e) {
                ClientMessageLogger.error("gd656killicon.client.sound.replace_fail", e.getMessage());
                return false;
            }
        }
        
        return false;
    }

    public static void resetSounds(String presetId) {
        ensureCommonSoundFiles(false);
        ensureSoundFilesForPreset(presetId, true);
        resetSoundSelectionDataForPreset(presetId, true);
        saveSoundSelections();
        saveSoundLabels();
        ClientMessageLogger.chatSuccess("gd656killicon.client.sound.reset_success", presetId);

        if (presetId.equals(ConfigManager.getCurrentPresetId())) {
            reload();
        }
    }

    public static void resetSoundsAsync(String presetId) {
        SOUND_IO_THREAD_POOL.submit(() -> {
            try {
                ClientMessageLogger.info("Async sound reset started for preset %s.", presetId);
                ensureCommonSoundFiles(false);
                ensureSoundFilesForPreset(presetId, true);
                resetSoundSelectionDataForPreset(presetId, true);
                saveSoundSelections();
                saveSoundLabels();
                
                ClientMessageLogger.info("Async sound reset success for preset %s.", presetId);

                if (presetId.equals(ConfigManager.getCurrentPresetId())) {
                    reloadAsync();
                }
            } catch (Exception e) {
                ClientMessageLogger.error("Async sound reset failed for preset %s: %s", presetId, e.getMessage());
            }
        });
    }

    public static void resetAllSounds() {
        ensureCommonSoundFiles(true);
        Set<String> presets = ConfigManager.getPresetIds();
        for (String presetId : presets) {
            ensureSoundFilesForPreset(presetId, true);
            resetSoundSelectionDataForPreset(presetId, true);
        }
        saveSoundSelections();
        saveSoundLabels();
        reload();
    }

    public static void resetAllSoundsAsync() {
        SOUND_IO_THREAD_POOL.submit(() -> {
            try {
                ClientMessageLogger.info("Async sound reset started for all presets.");
                ensureCommonSoundFiles(true);
                Set<String> presets = ConfigManager.getPresetIds();
                
                for (String presetId : presets) {
                    ensureSoundFilesForPreset(presetId, true);
                    resetSoundSelectionDataForPreset(presetId, true);
                }
                saveSoundSelections();
                saveSoundLabels();
                
                ClientMessageLogger.info("Async sound reset success for all presets.");
                
                reloadAsync();
            } catch (Exception e) {
                ClientMessageLogger.error("Async sound reset failed: %s", e.getMessage());
            }
        });
    }

    private static void resetSoundSelectionDataForPreset(String presetId, boolean deleteCustomFiles) {
        if (presetId == null || presetId.isEmpty()) {
            return;
        }
        Map<String, String> defaults = new HashMap<>();
        for (String slotId : SOUND_SLOT_IDS) {
            String def = getDefaultSoundBaseName(presetId, slotId);
            if (def != null) {
                defaults.put(slotId, def);
            }
        }
        SOUND_SELECTIONS.put(presetId, defaults);
        SOUND_LABELS.remove(presetId);
        if (!deleteCustomFiles) {
            return;
        }
        Path presetDir = CONFIG_ASSETS_DIR.resolve(presetId).resolve("sounds");
        try {
            if (Files.exists(presetDir)) {
                try (java.util.stream.Stream<Path> paths = Files.list(presetDir)) {
                    paths.forEach(path -> {
                        String name = path.getFileName().toString();
                        if (name.startsWith(CUSTOM_SOUND_PREFIX) && (name.endsWith(".ogg") || name.endsWith(".wav"))) {
                            try {
                                Files.deleteIfExists(path);
                            } catch (IOException ignored) {
                            }
                        }
                    });
                }
                Files.deleteIfExists(presetDir.resolve(CUSTOM_SOUND_LABELS_FILE));
            }
        } catch (IOException ignored) {
        }
        clearPendingSoundReplacementsForPreset(presetId);
        PENDING_CUSTOM_SOUNDS.remove(presetId);
    }

    private static Map<String, SoundData> readBank(String presetId) {
        Map<String, SoundData> common = COMMON_CACHE;
        if (common.isEmpty()) {
            Map<String, SoundData> loaded = new HashMap<>();
            loadSoundsFromDirectory(COMMON_SOUNDS_DIR, false, loaded);
            common = Map.copyOf(loaded); SOUND_BANKS.common(common); COMMON_CACHE = common;
        }
        Map<String, SoundData> result = new HashMap<>(common);
        Path presetDir = CONFIG_ASSETS_DIR.resolve(presetId).resolve("sounds");
        loadSoundsFromDirectory(presetDir, true, result);
        return result;
    }

    private static SoundData loadSoundFile(Path path) throws IOException {
        var decoded = BattlefieldAudioDecoder.read(path);
        return new SoundData(decoded.pcm(), decoded.format());
    }

    private static final Map<String, Long> SOUND_START_TIMES = new ConcurrentHashMap<>();
    private static final Map<String, Long> SOUND_DURATIONS_MS = new ConcurrentHashMap<>();
    private static final Map<String, java.util.concurrent.atomic.AtomicInteger> ACTIVE_PLAY_COUNTS = new ConcurrentHashMap<>();

    public static void playSound(String name) {
        playSound(name, false);
    }

    public static void playSound(String name, boolean blocking) {
        playSound(name, blocking, 1.0f);
    }

    public static void playSound(String name, boolean blocking, float volumeMultiplier) {
        if (!ClientConfigManager.isEnableSound()) return;
        updatePlaybackVolume(Minecraft.getInstance().options.getSoundSourceVolume(SoundSource.MASTER));
        if (BattlefieldAudioMix.gain(playbackMaster, playbackVolume, volumeMultiplier) <= 0) return;
        SoundData data = getSoundData(name);
        if (data == null || !VOICES.tryAcquire()) return;
        long now = System.nanoTime();
        synchronized (SOUND_LAST_PLAY_TIMES) {
            Long last = SOUND_LAST_PLAY_TIMES.get(name);
            if (last != null && now - last < SOUND_COOLDOWN || blocking && BLOCKING_STATUS.putIfAbsent(name, true) != null) {
                VOICES.release(); return;
            }
            SOUND_LAST_PLAY_TIMES.put(name, now);
        }
        long generation = PLAY_GENERATION.get();
        long frameLength = data.pcmData.length / data.format.getFrameSize();
        SOUND_DURATIONS_MS.put(name, (long)(frameLength / data.format.getFrameRate() * 1000));
        ACTIVE_PLAY_COUNTS.compute(name, (key, count) -> {
            if (count == null) count = new java.util.concurrent.atomic.AtomicInteger(0);
            count.incrementAndGet(); return count;
        });
        SOUND_START_TIMES.put(name, now);
        SOUND_PLAYBACK_THREAD_POOL.execute(() -> {
            SourceDataLine line = null;
            try {
                if (generation != PLAY_GENERATION.get()) return;
                DataLine.Info info = new DataLine.Info(SourceDataLine.class, data.format);
                if (!AudioSystem.isLineSupported(info)) return;
                line = (SourceDataLine)AudioSystem.getLine(info);
                line.open(data.format); PLAYING_LINES.add(line); line.start();
                int frameSize = data.format.getFrameSize();
                int chunk = Math.max(frameSize, (int)(data.format.getFrameRate() * .02f) * frameSize);
                byte[] mixed = new byte[chunk];
                for (int offset = 0; offset < data.pcmData.length && generation == PLAY_GENERATION.get(); offset += chunk) {
                    float gain = BattlefieldAudioMix.gain(playbackMaster, playbackVolume, volumeMultiplier);
                    if (gain <= 0) break;
                    int length = Math.min(chunk, data.pcmData.length - offset);
                    BattlefieldAudioMix.scale(data.pcmData, offset, mixed, length, gain);
                    int written = 0;
                    while (written < length && generation == PLAY_GENERATION.get()) {
                        int count = line.write(mixed, written, length - written);
                        if (count <= 0) break;
                        written += count;
                    }
                }
                if (generation == PLAY_GENERATION.get()) line.drain();
            } catch (Exception e) {
                if (generation == PLAY_GENERATION.get()) ClientMessageLogger.error("sound playback failed: %s", e.getMessage());
            } finally {
                if (line != null) { PLAYING_LINES.remove(line); line.close(); }
                if (blocking && generation == PLAY_GENERATION.get()) BLOCKING_STATUS.remove(name);
                ACTIVE_PLAY_COUNTS.computeIfPresent(name, (key, count) -> {
                    return count.decrementAndGet() <= 0 ? null : count;
                });
                VOICES.release();
            }
        });
    }

    public static void updatePlaybackVolume(float master) {
        playbackMaster = Math.max(0, Math.min(1, master));
        playbackVolume = ClientConfigManager.getSoundVolume();
        if (playbackMaster <= 0 || playbackVolume <= 0 || !ClientConfigManager.isEnableSound()) stopTransientSounds();
    }

    public static void stopTransientSounds() {
        PLAY_GENERATION.incrementAndGet();
        BLOCKING_STATUS.clear();
        for (SourceDataLine line : PLAYING_LINES) { line.stop(); line.flush(); line.close(); }
    }

    public static boolean isSoundPlaying(String name) {
        java.util.concurrent.atomic.AtomicInteger count = ACTIVE_PLAY_COUNTS.get(name);
        return count != null && count.get() > 0;
    }

    public static float getSoundProgress(String name) {
        if (!isSoundPlaying(name)) return 0.0f;
        Long start = SOUND_START_TIMES.get(name);
        Long duration = SOUND_DURATIONS_MS.get(name);
        if (start == null || duration == null || duration == 0) return 0.0f;
        
        long elapsed = (System.nanoTime() - start) / 1_000_000L;
        float progress = (float) elapsed / duration;
        return Math.min(1.0f, Math.max(0.0f, progress));
    }

    private static void backupFileIfNeeded(Map<String, SoundBackup> presetBackups, Path path) throws IOException {
        String fileName = path.getFileName().toString();
        if (presetBackups.containsKey(fileName)) {
            return;
        }
        if (Files.exists(path)) {
            byte[] original = Files.readAllBytes(path);
            presetBackups.put(fileName, new SoundBackup(true, original));
        } else {
            presetBackups.put(fileName, new SoundBackup(false, null));
        }
    }

    private static Path getSoundPathForPreset(String presetId, String baseName) {
        Path presetDir = CONFIG_ASSETS_DIR.resolve(presetId).resolve("sounds");
        Path oggPath = presetDir.resolve(baseName + ".ogg");
        if (Files.exists(oggPath)) {
            return oggPath;
        }
        Path wavPath = presetDir.resolve(baseName + ".wav");
        if (Files.exists(wavPath)) {
            return wavPath;
        }
        Path commonOgg = COMMON_SOUNDS_DIR.resolve(baseName + ".ogg");
        if (Files.exists(commonOgg)) {
            return commonOgg;
        }
        Path commonWav = COMMON_SOUNDS_DIR.resolve(baseName + ".wav");
        if (Files.exists(commonWav)) {
            return commonWav;
        }
        return oggPath;
    }

    private static String resolveBaseName(String soundName) {
        return soundName.replaceFirst("[.][^.]+$", "");
    }

    private static byte[] getDefaultSoundBytes(String soundName) {
        if (DEFAULT_SOUND_BYTES.containsKey(soundName)) {
            return DEFAULT_SOUND_BYTES.get(soundName);
        }
        byte[] bytes = null;
        try {
            ResourceLocation resourceLocation = ResourceLocation.fromNamespaceAndPath(Gd656killicon.MODID, "sounds/" + soundName);
            try (InputStream stream = Minecraft.getInstance().getResourceManager().getResource(resourceLocation).get().open()) {
                bytes = stream.readAllBytes();
            }
        } catch (Exception e) {
            try (InputStream stream = ExternalSoundManager.class.getResourceAsStream("/assets/gd656killicon/sounds/" + soundName)) {
                if (stream != null) {
                    bytes = stream.readAllBytes();
                }
            } catch (IOException ex) {
                bytes = null;
            }
        }
        if (bytes != null) {
            DEFAULT_SOUND_BYTES.put(soundName, bytes);
        }
        return bytes;
    }

    private static void ensureSoundSelectionsLoaded(String presetId) {
        if (presetId == null) {
            return;
        }
        if (getActiveSoundSelections().containsKey(presetId)) {
            return;
        }
        Map<String, String> selections = new HashMap<>();
        Path path = CONFIG_ASSETS_DIR.resolve(presetId).resolve("sounds").resolve(SOUND_SELECTION_FILE);
        if (Files.exists(path)) {
            try {
                String content = Files.readString(path);
                JsonObject obj = JsonParser.parseString(content).getAsJsonObject();
                for (String key : obj.keySet()) {
                    selections.put(key, obj.get(key).getAsString());
                }
            } catch (Exception ignored) {
            }
        }
        getActiveSoundSelections().put(presetId, selections);
    }

    private static void ensureSoundLabelsLoaded(String presetId) {
        if (presetId == null) {
            return;
        }
        if (getActiveSoundLabels().containsKey(presetId)) {
            return;
        }
        Map<String, String> labels = new HashMap<>();
        Path path = CONFIG_ASSETS_DIR.resolve(presetId).resolve("sounds").resolve(CUSTOM_SOUND_LABELS_FILE);
        if (Files.exists(path)) {
            try {
                String content = Files.readString(path);
                JsonObject obj = JsonParser.parseString(content).getAsJsonObject();
                for (String key : obj.keySet()) {
                    labels.put(key, obj.get(key).getAsString());
                }
            } catch (Exception ignored) {
            }
        }
        getActiveSoundLabels().put(presetId, labels);
    }

    private static Map<String, Map<String, String>> getActiveSoundSelections() {
        return isEditing && TEMP_SOUND_SELECTIONS != null ? TEMP_SOUND_SELECTIONS : SOUND_SELECTIONS;
    }

    private static Map<String, Map<String, String>> getActiveSoundLabels() {
        return isEditing && TEMP_SOUND_LABELS != null ? TEMP_SOUND_LABELS : SOUND_LABELS;
    }

    private static void saveSoundSelections() {
        for (Map.Entry<String, Map<String, String>> entry : SOUND_SELECTIONS.entrySet()) {
            String presetId = entry.getKey();
            Map<String, String> selections = entry.getValue();
            Path path = CONFIG_ASSETS_DIR.resolve(presetId).resolve("sounds").resolve(SOUND_SELECTION_FILE);
            JsonObject obj = new JsonObject();
            for (Map.Entry<String, String> sel : selections.entrySet()) {
                obj.addProperty(sel.getKey(), sel.getValue());
            }
            try {
                Files.createDirectories(path.getParent());
                Files.writeString(path, obj.toString());
            } catch (IOException ignored) {
            }
        }
    }

    private static void saveSoundLabels() {
        for (Map.Entry<String, Map<String, String>> entry : SOUND_LABELS.entrySet()) {
            String presetId = entry.getKey();
            Map<String, String> labels = entry.getValue();
            Path path = CONFIG_ASSETS_DIR.resolve(presetId).resolve("sounds").resolve(CUSTOM_SOUND_LABELS_FILE);
            JsonObject obj = new JsonObject();
            for (Map.Entry<String, String> label : labels.entrySet()) {
                obj.addProperty(label.getKey(), label.getValue());
            }
            try {
                Files.createDirectories(path.getParent());
                Files.writeString(path, obj.toString());
            } catch (IOException ignored) {
            }
        }
    }

    private static void applyPendingSoundResets() {
        if (PENDING_SOUND_RESETS.isEmpty()) {
            return;
        }
        Set<String> pending = new HashSet<>(PENDING_SOUND_RESETS);
        PENDING_SOUND_RESETS.clear();
        for (String presetId : pending) {
            Map<String, String> defaults = new HashMap<>();
            for (String slotId : SOUND_SLOT_IDS) {
                String def = getDefaultSoundBaseName(presetId, slotId);
                if (def != null) {
                    defaults.put(slotId, def);
                }
            }
            SOUND_SELECTIONS.put(presetId, defaults);
            SOUND_LABELS.remove(presetId);
            try {
                Path presetDir = CONFIG_ASSETS_DIR.resolve(presetId).resolve("sounds");
                if (Files.exists(presetDir)) {
                    try (java.util.stream.Stream<Path> paths = Files.list(presetDir)) {
                        paths.forEach(path -> {
                            String name = path.getFileName().toString();
                            if (name.startsWith(CUSTOM_SOUND_PREFIX) && (name.endsWith(".ogg") || name.endsWith(".wav"))) {
                                try {
                                    Files.deleteIfExists(path);
                                } catch (IOException ignored) {
                                }
                            }
                        });
                    }
                }
                Files.deleteIfExists(presetDir.resolve(CUSTOM_SOUND_LABELS_FILE));
                ensureSoundFilesForPreset(presetId, true);
            } catch (IOException ignored) {
            }
            clearPendingSoundReplacementsForPreset(presetId);
            PENDING_CUSTOM_SOUNDS.remove(presetId);
            if (presetId.equals(ConfigManager.getCurrentPresetId())) {
                reloadAsync();
            }
        }
    }

    private static void loadSoundSelections() {
        SOUND_SELECTIONS.clear();
    }

    private static void loadSoundLabels() {
        SOUND_LABELS.clear();
    }

    private static Map<String, Map<String, String>> deepCopyStringMap(Map<String, Map<String, String>> source) {
        Map<String, Map<String, String>> result = new HashMap<>();
        for (Map.Entry<String, Map<String, String>> entry : source.entrySet()) {
            result.put(entry.getKey(), new HashMap<>(entry.getValue()));
        }
        return result;
    }

    private static boolean hasPendingSoundSelectionChanges() {
        if (!isEditing || TEMP_SOUND_SELECTIONS == null) {
            return false;
        }
        if (TEMP_SOUND_SELECTIONS.size() != SOUND_SELECTIONS.size()) {
            return true;
        }
        for (Map.Entry<String, Map<String, String>> entry : SOUND_SELECTIONS.entrySet()) {
            Map<String, String> temp = TEMP_SOUND_SELECTIONS.get(entry.getKey());
            if (temp == null || !temp.equals(entry.getValue())) {
                return true;
            }
        }
        return false;
    }

    private static boolean hasPendingSoundLabelChanges() {
        if (!isEditing || TEMP_SOUND_LABELS == null) {
            return false;
        }
        if (TEMP_SOUND_LABELS.size() != SOUND_LABELS.size()) {
            return true;
        }
        for (Map.Entry<String, Map<String, String>> entry : SOUND_LABELS.entrySet()) {
            Map<String, String> temp = TEMP_SOUND_LABELS.get(entry.getKey());
            if (temp == null || !temp.equals(entry.getValue())) {
                return true;
            }
        }
        return false;
    }

    private static void updateCustomSoundLabel(String presetId, String baseName, String originalName) {
        if (presetId == null || baseName == null) {
            return;
        }
        ensureSoundLabelsLoaded(presetId);
        String label = originalName == null ? baseName : originalName;
        getActiveSoundLabels().computeIfAbsent(presetId, k -> new ConcurrentHashMap<>()).put(baseName, label);
        if (!isEditing) {
            saveSoundLabels();
        }
    }

    private static void removeCustomSoundLabel(String presetId, String baseName) {
        if (presetId == null || baseName == null) {
            return;
        }
        ensureSoundLabelsLoaded(presetId);
        Map<String, String> labels = getActiveSoundLabels().get(presetId);
        if (labels != null) {
            labels.remove(baseName);
            if (!isEditing) {
                saveSoundLabels();
            }
        }
    }

    private static void markPendingCustomSound(String presetId, String fileName) {
        if (presetId == null || fileName == null) {
            return;
        }
        PENDING_CUSTOM_SOUNDS.computeIfAbsent(presetId, k -> ConcurrentHashMap.newKeySet()).add(fileName);
    }

    private static void clearPendingCustomSounds() {
        PENDING_CUSTOM_SOUNDS.clear();
    }

    private static void revertPendingCustomSounds() {
        for (Map.Entry<String, Set<String>> entry : PENDING_CUSTOM_SOUNDS.entrySet()) {
            String presetId = entry.getKey();
            for (String fileName : entry.getValue()) {
                Path path = CONFIG_ASSETS_DIR.resolve(presetId).resolve("sounds").resolve(fileName);
                try {
                    Files.deleteIfExists(path);
                } catch (IOException ignored) {
                }
            }
        }
        PENDING_CUSTOM_SOUNDS.clear();
    }

    public static String getDefaultSoundBaseName(String presetId, String slotId) {
        if (slotId == null) {
            return null;
        }
        boolean isBf5 = "00007".equals(presetId);
        boolean isBf6 = BattlefieldAudioMix.battlefield6(presetId);
        return switch (slotId) {
            case SLOT_COMMON_SCORE -> "addscore_df";
            case SLOT_COMMON_HIT -> isBf6 ? "hitsound_bf6" : "hitsound_df";
            case SLOT_COMMON_HEADSHOT_HIT -> isBf6 ? "hitsound_bf6" : (ValorantStyleCatalog.getPresetSpec(presetId) != null ? "valorant_headshot" : "hitsound_df");
            case SLOT_SCROLLING_DEFAULT -> isBf6 ? "killsound_bf6" : (isBf5 ? "killsound_bf5" : "killsound_df");
            case SLOT_SCROLLING_HEADSHOT -> isBf6 ? "headshotkillsound_bf6" : (isBf5 ? "headshotkillsound_bf5" : "headshotkillsound_df");
            case SLOT_SCROLLING_EXPLOSION -> isBf6 ? "killsound_bf6" : (isBf5 ? "headshotkillsound_bf5" : "explosionkillsound_df");
            case SLOT_SCROLLING_CRIT -> isBf6 ? "killsound_bf6" : (isBf5 ? "killsound_bf5" : "critkillsound_df");
            case SLOT_SCROLLING_ASSIST -> isBf6 ? "assistsound_bf6" : "defaulticonsound_df";
            case SLOT_SCROLLING_VEHICLE -> isBf6 ? "assistsound_bf6" : (isBf5 ? "vehiclekillsound_bf5" : "explosionkillsound_df");
            case SLOT_BF1_DEFAULT -> "killsound_bf1";
            case SLOT_BF1_HEADSHOT -> "headshotkillsound_bf1";
            case SLOT_CARD_DEFAULT -> "cardkillsound_default_cs";
            case SLOT_CARD_HEADSHOT -> "cardkillsound_headshot_cs";
            case SLOT_CARD_EXPLOSION -> "cardkillsound_explosion_cs";
            case SLOT_CARD_CRIT -> "cardkillsound_crit_cs";
            case SLOT_CARD_ARMOR_HEADSHOT -> "cardkillsound_armorheadshot_cs";
            case SLOT_COMBO_1 -> "combokillsound_1_cf";
            case SLOT_COMBO_2 -> "combokillsound_2_cf";
            case SLOT_COMBO_3 -> "combokillsound_3_cf";
            case SLOT_COMBO_4 -> "combokillsound_4_cf";
            case SLOT_COMBO_5 -> "combokillsound_5_cf";
            case SLOT_COMBO_6 -> "combokillsound_6_cf";
            case SLOT_VALORANT_1 -> resolveValorantComboSoundBaseName(presetId, 1);
            case SLOT_VALORANT_2 -> resolveValorantComboSoundBaseName(presetId, 2);
            case SLOT_VALORANT_3 -> resolveValorantComboSoundBaseName(presetId, 3);
            case SLOT_VALORANT_4 -> resolveValorantComboSoundBaseName(presetId, 4);
            case SLOT_VALORANT_5 -> resolveValorantComboSoundBaseName(presetId, 5);
            case SLOT_HONOR_NORMAL -> "honorkillsound_normal";
            case SLOT_HONOR_HIGH -> "honorkillsound_high";
            default -> null;
        };
    }

    private static String resolveValorantComboSoundBaseName(String presetId, int comboTier) {
        int resolvedTier = Mth.clamp(comboTier, 1, 5);
        return ValorantStyleCatalog.getComboSoundBaseName(presetId, null, resolvedTier);
    }

    private static void refreshSoundCache(String presetId, String baseName) {
        if (!ConfigManager.getCurrentPresetId().equals(presetId)) {
            return;
        }
        cancelReload();
        Path path = getSoundPathForPreset(presetId, baseName);
        if (path != null && Files.exists(path)) {
            try {
                SoundData data = loadSoundFile(path);
                SOUND_BANKS.replace(presetId, baseName, data);
            } catch (Exception e) {
                SOUND_BANKS.replace(presetId, baseName, null);
                ClientMessageLogger.error("Failed to load sound %s: %s", baseName, e.getMessage());
            }
        } else SOUND_BANKS.replace(presetId, baseName, null);
    }

    private static void ensureCommonSoundFiles(boolean forceReset) {
        try {
            if (!Files.exists(COMMON_SOUNDS_DIR)) {
                Files.createDirectories(COMMON_SOUNDS_DIR);
            }
            for (String soundName : DEFAULT_SOUNDS) {
                String baseName = resolveBaseName(soundName);
                Path targetPath = COMMON_SOUNDS_DIR.resolve(baseName + ".ogg");
                if (forceReset || !Files.exists(targetPath)) {
                    ResourceLocation resourceLocation = ResourceLocation.fromNamespaceAndPath(Gd656killicon.MODID, "sounds/" + soundName);
                    try (InputStream stream = Minecraft.getInstance().getResourceManager().getResource(resourceLocation).get().open()) {
                        Files.copy(stream, targetPath, StandardCopyOption.REPLACE_EXISTING);
                    } catch (Exception e) {
                        try (InputStream stream = ExternalSoundManager.class.getResourceAsStream("/assets/gd656killicon/sounds/" + soundName)) {
                            if (stream != null) {
                                Files.copy(stream, targetPath, StandardCopyOption.REPLACE_EXISTING);
                            } else {
                                ClientMessageLogger.error("gd656killicon.client.sound.extract_fail", soundName, e.getMessage());
                            }
                        } catch (Exception ex) {
                            ClientMessageLogger.error("gd656killicon.client.sound.extract_fail", soundName, ex.getMessage());
                        }
                    }
                }
            }
        } catch (IOException e) {
            ClientMessageLogger.error("gd656killicon.client.sound.init_fail", "common", e.getMessage());
        }
    }

    private static int loadSoundsFromDirectory(Path directory, boolean override, Map<String, SoundData> target) {
        if (!Files.exists(directory)) {
            return 0;
        }
        int count = 0;
        try (var stream = Files.list(directory)) {
            for (Path path : (Iterable<Path>) stream::iterator) {
                if (Thread.currentThread().isInterrupted()) throw new CancellationException();
                if (Files.isRegularFile(path)) {
                    String fileName = path.getFileName().toString();
                    if (fileName.endsWith(".ogg") || fileName.endsWith(".wav")) {
                        try {
                            String key = fileName.replaceFirst("[.][^.]+$", "");
                            if (!override && target.containsKey(key)) {
                                continue;
                            }
                            SoundData data = loadSoundFile(path);
                            if (data != null) {
                                SoundData previous = target.put(key, data);
                                Set<SoundData> retained = Collections.newSetFromMap(new java.util.IdentityHashMap<>());
                                retained.addAll(COMMON_CACHE.values()); retained.addAll(target.values());
                                if (retained.stream().mapToLong(value -> value.pcmData.length).sum() > CACHE_BYTES) {
                                    if (previous == null) target.remove(key); else target.put(key, previous);
                                    throw new IOException("Decoded audio bank exceeds 64 MiB: " + path.getFileName());
                                }
                                count++;
                            }
                        } catch (Exception e) {
                            ClientMessageLogger.error("Failed to load sound: " + fileName + " - " + e.getMessage());
                        }
                    }
                }
            }
        } catch (IOException e) {
            ClientMessageLogger.error("gd656killicon.client.sound.extract_fail", e.getMessage());
        }
        return count;
    }

    public static SoundData getSoundData(String name) {
        SoundData selected = SOUND_BANKS.get(ConfigManager.getCurrentPresetId(), name);
        return selected != null ? selected : COMMON_CACHE.get(name);
    }

    private static class SoundBackup {
        private final boolean existed;
        private final byte[] data;

        private SoundBackup(boolean existed, byte[] data) {
            this.existed = existed;
            this.data = data;
        }
    }

    public static class SoundData {
        public final byte[] pcmData;
        public final AudioFormat format;

        public SoundData(byte[] pcmData, AudioFormat format) {
            this.pcmData = pcmData;
            this.format = format;
        }
    }

    private static ThreadFactory createThreadFactory(String namePrefix) {
        return runnable -> {
            Thread thread = new Thread(runnable);
            thread.setName(namePrefix + "-" + thread.getId());
            thread.setDaemon(true);
            return thread;
        };
    }
}
