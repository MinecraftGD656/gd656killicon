package org.mods.gd656killicon.client.sounds;

import java.nio.ByteBuffer;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import javax.sound.sampled.AudioFormat;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.valueproviders.ConstantFloat;

/**
 * 由 Minecraft 自带 SoundEngine/OpenAL 承载的自定义 PCM 音效。
 * <p>通道、设备切换、暂停与释放全部交给原版；增益（模组音量 0~200% 与倍率，允许 &gt;1.0）与
 * 实时音量在 PCM 流里完成，所以 {@link #getVolume()} 固定返回 1.0。</p>
 */
final class ExternalSoundInstance implements TickableSoundInstance {
    /** 播放结束后留给通道回收的宽限，避免尾部被截。 */
    private static final long TAIL_NANOS = 120_000_000L;

    private final String name;
    private final ResourceLocation location;
    private final Sound sound;
    private final WeighedSoundEvents events;
    private final ExternalSoundManager.SoundData data;
    private final float multiplier;
    private final long startNanos = System.nanoTime();
    private final long durationNanos;
    private volatile boolean stopped;

    ExternalSoundInstance(String name, ExternalSoundManager.SoundData data, float multiplier) {
        this.name = name;
        this.data = data;
        this.multiplier = multiplier;
        this.location = ResourceLocation.fromNamespaceAndPath("gd656killicon", "external/" + sanitize(name));
        // stream=true：原版因此走 SoundInstance#getStream，而不是到资源包里找同名 ogg
        this.sound = new Sound(location.toString(), ConstantFloat.of(1.0F), ConstantFloat.of(1.0F), 1,
            Sound.Type.FILE, true, false, 16);
        this.events = new WeighedSoundEvents(location, null);
        AudioFormat format = data.format;
        long frames = format.getFrameSize() <= 0 ? 0L : data.pcmData.length / format.getFrameSize();
        this.durationNanos = format.getFrameRate() <= 0.0F ? 0L : (long)(frames / format.getFrameRate() * 1.0e9D);
    }

    String soundName() {
        return name;
    }

    long startNanos() {
        return startNanos;
    }

    long durationNanos() {
        return durationNanos;
    }

    boolean expired(long now) {
        return now - startNanos > durationNanos + TAIL_NANOS;
    }

    void stop() {
        stopped = true;
    }

    @Override
    public ResourceLocation getLocation() {
        return location;
    }

    @Override
    public WeighedSoundEvents resolve(SoundManager manager) {
        return events;
    }

    @Override
    public Sound getSound() {
        return sound;
    }

    @Override
    public SoundSource getSource() {
        return SoundSource.MASTER;
    }

    @Override
    public boolean isLooping() {
        return false;
    }

    @Override
    public boolean isRelative() {
        return true;
    }

    @Override
    public int getDelay() {
        return 0;
    }

    @Override
    public float getVolume() {
        return 1.0F;
    }

    @Override
    public float getPitch() {
        return 1.0F;
    }

    @Override
    public double getX() {
        return 0.0D;
    }

    @Override
    public double getY() {
        return 0.0D;
    }

    @Override
    public double getZ() {
        return 0.0D;
    }

    @Override
    public Attenuation getAttenuation() {
        return Attenuation.NONE;
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    @Override
    public boolean canPlaySound() {
        return !stopped && ExternalSoundManager.isPlaybackEnabled();
    }

    @Override
    public boolean isStopped() {
        return stopped;
    }

    @Override
    public void tick() {
        if (!stopped && (!ExternalSoundManager.isPlaybackEnabled() || expired(System.nanoTime()))) {
            stopped = true;
        }
    }

    @Override
    public CompletableFuture<AudioStream> getStream(SoundBufferLibrary soundBuffers, Sound sound, boolean looping) {
        return CompletableFuture.completedFuture(new PcmStream(data, multiplier));
    }

    private static String sanitize(String name) {
        return name == null ? "sound" : name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9/._-]", "_");
    }

    /** 按块把 PCM 交给原版通道；每块都重算增益，因此音量与开关是实时生效的。 */
    private static final class PcmStream implements AudioStream {
        private final ExternalSoundManager.SoundData data;
        private final float multiplier;
        private final int chunkBytes;
        private int offset;

        PcmStream(ExternalSoundManager.SoundData data, float multiplier) {
            this.data = data;
            this.multiplier = multiplier;
            AudioFormat format = data.format;
            int frameSize = Math.max(1, format.getFrameSize());
            int frames = Math.max(1, (int)(format.getFrameRate() * 0.05F));
            this.chunkBytes = frames * frameSize;
        }

        @Override
        public AudioFormat getFormat() {
            return data.format;
        }

        @Override
        public ByteBuffer read(int size) {
            if (!ExternalSoundManager.isPlaybackEnabled()) {
                return null;
            }
            int frameSize = Math.max(1, data.format.getFrameSize());
            int remaining = data.pcmData.length - offset;
            int length = Math.min(remaining, Math.min(size, chunkBytes));
            length -= length % frameSize;
            if (length <= 0) {
                return null;
            }
            byte[] mixed = new byte[length];
            BattlefieldAudioMix.scale(data.pcmData, offset, mixed, length, ExternalSoundManager.playbackGain(multiplier));
            offset += length;
            ByteBuffer buffer = ByteBuffer.allocateDirect(length);
            buffer.put(mixed);
            buffer.flip();
            return buffer;
        }

        @Override
        public void close() {
        }
    }
}
