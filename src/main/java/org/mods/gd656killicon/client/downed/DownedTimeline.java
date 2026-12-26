package org.mods.gd656killicon.client.downed;

import java.util.List;
import java.util.UUID;

/** Native snapshots select the phase; monotonic time drives only the presentation. */
public final class DownedTimeline {
    public enum Phase { NONE, DOWNED, REVIVING, GIVING_UP, DEAD, DEPLOYING }
    public record Rescuer(String name, int distance, boolean squadMate) {}
    public record Attacker(UUID id, String name, String weaponId, String weaponName, String cause,float health,float maximum,int level,long weaponKills) {
        public Attacker(UUID id,String name,String weaponId,String weaponName,String cause){this(id,name,weaponId,weaponName,cause,0,0,-1,-1);}
        public static final Attacker EMPTY = new Attacker(null, "", "", "", "");
    }
    public record Snapshot(String session, long sequence, long startedNanos, Phase phase, int remainingTicks,
                           float giveUpProgress, boolean callingForHelp, String giveUpKey,
                           Attacker attacker, List<Rescuer> rescuers, float nativeDarkness) {
        public Snapshot { rescuers = List.copyOf(rescuers); }
        public boolean visible() { return phase != Phase.NONE && phase != Phase.DEPLOYING; }
        public boolean rescuable() { return phase == Phase.DOWNED || phase == Phase.REVIVING || phase == Phase.GIVING_UP; }
    }
    public record Frame(Snapshot state, double age, double phaseAge, float entrance, float pulse, float urgency) {
        public int seconds() { return state.remainingTicks()<0?-1:Math.max(0, (state.remainingTicks() + 19) / 20); }
    }
    private Snapshot latest;
    private long enteredNanos, phaseNanos;
    public void observe(Snapshot next, long now) {
        if (next == null || !next.visible()) { clear(); return; }
        boolean fresh = latest == null || !latest.session().equals(next.session()) || latest.sequence() != next.sequence();
        if (fresh) {
            enteredNanos = next.startedNanos() > 0 ? Math.min(now, next.startedNanos()) : now;
            phaseNanos = now;
        } else if (latest.phase() != next.phase()) phaseNanos = now;
        latest = next;
    }
    public Frame frame(long now) {
        if (latest == null) return null;
        double age = Math.max(0, (now - enteredNanos) / 1e9), phaseAge = Math.max(0, (now - phaseNanos) / 1e9);
        float entrance = (float)(1 - Math.pow(1 - Math.min(1, age / .45), 3));
        float urgency = latest.rescuable() ? clamp(1 - latest.remainingTicks() / 600f) : 1;
        double cycle = age * (1.05 + urgency * .32), beat = cycle - Math.floor(cycle);
        float pulse = (float)(Math.exp(-Math.pow(beat / .075, 2)) + .35 * Math.exp(-Math.pow((beat - .15) / .055, 2)));
        return new Frame(latest, age, phaseAge, entrance, Math.min(1, pulse), urgency);
    }
    public void clear() { latest = null; enteredNanos = phaseNanos = 0; }
    public boolean active() { return latest != null; }
    public static float clamp(float value) { return Math.max(0, Math.min(1, value)); }
}
