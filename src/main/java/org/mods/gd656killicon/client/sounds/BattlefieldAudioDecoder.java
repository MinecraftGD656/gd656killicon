package org.mods.gd656killicon.client.sounds;

import java.io.*;
import java.nio.*;
import java.nio.file.*;
import javax.sound.sampled.*;
import org.lwjgl.stb.STBVorbisInfo;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import static org.lwjgl.stb.STBVorbis.*;

/** Owns decoder buffers and normalizes external WAV/OGG data at the file boundary. */
public final class BattlefieldAudioDecoder {
    public static final int MAX_PCM_BYTES = 4 * 1024 * 1024;
    public record Decoded(byte[] pcm, AudioFormat format) {}
    private BattlefieldAudioDecoder() {}
    public static Decoded read(Path path) throws IOException {
        if (Files.size(path) > 8 * 1024 * 1024) throw new IOException("Audio file exceeds 8 MiB: " + path.getFileName());
        return path.getFileName().toString().toLowerCase(java.util.Locale.ROOT).endsWith(".ogg") ? ogg(path) : wav(path);
    }
    private static Decoded wav(Path path) throws IOException {
        try (AudioInputStream input = AudioSystem.getAudioInputStream(path.toFile())) {
            AudioFormat original = input.getFormat();
            AudioFormat pcm = new AudioFormat(original.getSampleRate(), 16, original.getChannels(), true, false);
            try (AudioInputStream normalized = AudioSystem.getAudioInputStream(pcm, input)) {
                byte[] bytes = normalized.readNBytes(MAX_PCM_BYTES + 1);
                if (bytes.length > MAX_PCM_BYTES) throw new IOException("Decoded audio exceeds 4 MiB: " + path.getFileName());
                return new Decoded(bytes, pcm);
            }
        } catch (UnsupportedAudioFileException | IllegalArgumentException e) {
            throw new IOException("Unsupported audio: " + path.getFileName(), e);
        }
    }
    private static Decoded ogg(Path path) throws IOException {
        byte[] bytes = Files.readAllBytes(path);
        ByteBuffer encoded = MemoryUtil.memAlloc(bytes.length);
        ShortBuffer decoded = null;
        long decoder = 0;
        try (MemoryStack stack = MemoryStack.stackPush()) {
            encoded.put(bytes).flip();
            IntBuffer error = stack.mallocInt(1);
            decoder = stb_vorbis_open_memory(encoded, error, null);
            if (decoder == 0) throw new IOException("Invalid Vorbis audio (" + error.get(0) + "): " + path.getFileName());
            STBVorbisInfo info = STBVorbisInfo.malloc(stack);
            stb_vorbis_get_info(decoder, info);
            int frames = stb_vorbis_stream_length_in_samples(decoder), channels = info.channels();
            long samples = (long)frames * channels;
            if (frames <= 0 || channels < 1 || channels > 2 || samples * 2 > MAX_PCM_BYTES)
                throw new IOException("Vorbis sample count exceeds audio budget: " + path.getFileName());
            decoded = MemoryUtil.memAllocShort((int)samples);
            int readFrames = stb_vorbis_get_samples_short_interleaved(decoder, channels, decoded);
            byte[] pcm = new byte[readFrames * channels * 2];
            for (int i = 0; i < pcm.length / 2; i++) { short sample = decoded.get(i); pcm[i * 2] = (byte)sample; pcm[i * 2 + 1] = (byte)(sample >> 8); }
            return new Decoded(pcm, new AudioFormat(info.sample_rate(), 16, channels, true, false));
        } finally {
            if (decoder != 0) stb_vorbis_close(decoder);
            if (decoded != null) MemoryUtil.memFree(decoded);
            MemoryUtil.memFree(encoded);
        }
    }
}
