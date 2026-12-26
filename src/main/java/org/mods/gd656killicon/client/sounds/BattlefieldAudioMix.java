package org.mods.gd656killicon.client.sounds;

/** Software gain for the shared signed 16-bit little-endian PCM contract. */
public final class BattlefieldAudioMix {
    private BattlefieldAudioMix() {}
    public static float gain(float master, int modVolume, float multiplier) {
        if (!Float.isFinite(master) || !Float.isFinite(multiplier)) return 0;
        return Math.max(0, Math.min(1, master)) * Math.max(0, Math.min(200, modVolume)) / 100f * Math.max(0, multiplier);
    }
    public static void scale(byte[] source, int offset, byte[] target, int length, float gain) {
        for (int i = 0; i < length; i += 2) {
            short value = (short)((source[offset + i] & 255) | (source[offset + i + 1] << 8));
            int scaled = Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, Math.round(value * gain)));
            target[i] = (byte)scaled; target[i + 1] = (byte)(scaled >> 8);
        }
    }
    public static boolean battlefield6(String preset) { return "00037".equals(preset) || "00042".equals(preset); }
}
