package org.mods.gd656killicon.client.gui.theme.compat;

import net.minecraft.client.Minecraft;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/** Typed client-thread bridge; the Conquest adapter owns room membership and entity lookup. */
public final class SquadRosterAccess {
    public record Member(String name, UUID playerId, String classKey, Float health, Float maxHealth, Boolean alive) {}
    public record Snapshot(String squadLabel, List<Member> members) {
        public Snapshot { members=List.copyOf(members); }
        public static Snapshot empty(){return new Snapshot("",List.of());}
    }
    @FunctionalInterface public interface Provider { Snapshot read(Minecraft minecraft); }
    private static Provider provider=mc->Snapshot.empty();
    private SquadRosterAccess() {}
    public static void register(Provider value){provider=Objects.requireNonNull(value);}
    public static Snapshot read(Minecraft mc){return provider.read(mc);}
}
