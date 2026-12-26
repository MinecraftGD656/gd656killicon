package org.mods.gd656killicon.client.gui.theme;

import java.util.List;
import java.util.Objects;

/** Objective anchors come from the same server snapshot used by world/deployment markers. */
public final class BattlefieldMinimapSource {
    public record Objective(String code, double x, double z) {}
    @FunctionalInterface public interface Provider { List<Objective> objectives(); }
    private static Provider provider=List::of;
    private BattlefieldMinimapSource() {}
    public static void register(Provider value){provider=Objects.requireNonNull(value);}
    public static List<Objective> objectives(){return provider.objectives();}
}
