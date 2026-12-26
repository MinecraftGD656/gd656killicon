package org.mods.gd656killicon.client.sounds;

import java.util.*;
import java.util.function.ToLongFunction;

/** Publishes whole preset banks; a superseded load cannot replace the requested theme. */
public final class BattlefieldAudioBank<T> {
    public record Ticket(long generation, String preset, boolean ready) {}
    private final long byteLimit;
    private final int bankLimit;
    private final ToLongFunction<T> size;
    private final LinkedHashMap<String, Map<String,T>> banks = new LinkedHashMap<>(4, .75f, true);
    private long generation;
    private String requested;
    private Map<String,T> common = Map.of();

    public BattlefieldAudioBank(long byteLimit, int bankLimit, ToLongFunction<T> size) {
        this.byteLimit = byteLimit; this.bankLimit = bankLimit; this.size = size;
    }
    public synchronized Ticket request(String preset, boolean fresh) {
        generation++; requested = preset;
        if (fresh) banks.remove(preset);
        return new Ticket(generation, preset, banks.containsKey(preset));
    }
    public synchronized boolean current(Ticket ticket) {
        return ticket.generation() == generation && Objects.equals(ticket.preset(), requested);
    }
    public synchronized boolean publish(Ticket ticket, Map<String,T> samples) {
        if (!current(ticket)) return false;
        return retain(ticket.preset(), samples);
    }
    public synchronized boolean prewarm(Ticket ticket, String preset, Map<String,T> samples) {
        return current(ticket) && retain(preset, samples);
    }
    private boolean retain(String preset, Map<String,T> samples) {
        if (bytes(List.of(common, samples)) > byteLimit) throw new IllegalArgumentException("Decoded preset exceeds audio cache budget");
        Map<String,T> copy = Map.copyOf(samples);
        banks.put(preset, copy);
        while (banks.size() > bankLimit || retainedBytes() > byteLimit) {
            String victim = banks.keySet().stream().filter(key -> !key.equals(requested) && !key.equals(preset)).findFirst().orElse(null);
            if (victim == null) {
                if (!preset.equals(requested)) { banks.remove(preset); return false; }
                break;
            }
            banks.remove(victim);
        }
        return true;
    }
    public synchronized T get(String preset, String name) {
        Map<String,T> values = banks.get(preset);
        return values == null ? null : values.get(name);
    }
    public synchronized boolean contains(String preset) { return banks.containsKey(preset); }
    public synchronized String requested() { return requested; }
    public synchronized void replace(String preset, String name, T value) {
        Map<String,T> updated = new HashMap<>(banks.getOrDefault(preset, Map.of()));
        if (value == null) updated.remove(name); else updated.put(name, value);
        generation++; requested = preset; retain(preset, updated);
    }
    public synchronized void common(Map<String,T> values) {
        if (bytes(List.of(values)) > byteLimit) throw new IllegalArgumentException("Common audio exceeds cache budget");
        common = Map.copyOf(values);
    }
    public synchronized void clear() { generation++; banks.clear(); common = Map.of(); requested = null; }
    public synchronized long retainedBytes() {
        List<Map<String,T>> values = new ArrayList<>(banks.values()); values.add(common); return bytes(values);
    }
    private long bytes(Collection<Map<String,T>> values) {
        Set<T> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        long result = 0;
        for (Map<String,T> bank : values) for (T value : bank.values()) if (seen.add(value)) result += size.applyAsLong(value);
        return result;
    }
}
