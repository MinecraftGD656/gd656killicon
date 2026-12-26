package org.mods.gd656killicon.client.gui.scoreboard;

import java.util.Objects;

/** Client integration seam for server-synchronised match snapshots. See the interface README. */
public final class ScoreboardMatchSource {
    @FunctionalInterface public interface Provider {
        BattlefieldScoreboardLayout.Match snapshot(String leftTeamKey);
    }
    private static Provider provider=ConquestScoreboardContext::read;
    private ScoreboardMatchSource() {}
    /** Register on the client thread; providers read their latest synchronised cache without network I/O. */
    public static void register(Provider value){provider=Objects.requireNonNull(value);}
    public static void restoreConquest(){provider=ConquestScoreboardContext::read;}
    public static BattlefieldScoreboardLayout.Match read(String leftTeamKey) {
        return Objects.requireNonNullElseGet(provider.snapshot(leftTeamKey),BattlefieldScoreboardLayout.Match::unknown);
    }
}
