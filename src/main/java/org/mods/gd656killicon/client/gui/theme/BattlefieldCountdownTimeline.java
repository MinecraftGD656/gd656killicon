package org.mods.gd656killicon.client.gui.theme;

import java.util.Set;

/** Visual timing for server title updates. The displayed number always comes from the title. */
public final class BattlefieldCountdownTimeline {
    private static final Set<String> MESSAGES = Set.of(
        "逐个占领全部据点", "准备防守全部区域", "击杀敌军升级枪械", "炸毁区域内的全部通讯设施",
        "防守区域内的全部通讯设施", "击杀敌人并完成竞技模式目标", "等待重新部署");

    public enum Cue { NONE, TICK, FINAL, ZERO }
    public record Title(String seconds, String message, int remainingTicks, int fadeInTicks, int stayTicks, int fadeOutTicks) {
        public boolean accepted() {
            return remainingTicks > 0 && seconds != null && message != null && seconds.matches("[0-9]{1,4}") && MESSAGES.contains(message);
        }
        public int value() { return Integer.parseInt(seconds); }
        public double ageSeconds() {
            return Math.max(0, fadeInTicks + stayTicks + fadeOutTicks - remainingTicks) / 20d;
        }
        public float alpha(float partialTick) {
            float remaining = remainingTicks - partialTick;
            if (remaining > stayTicks + fadeOutTicks)
                return clamp(fadeInTicks == 0 ? 1 : (fadeInTicks + stayTicks + fadeOutTicks - remaining) / fadeInTicks);
            if (remaining <= fadeOutTicks) return clamp(fadeOutTicks == 0 ? 1 : remaining / fadeOutTicks);
            return 1;
        }
    }
    public record Frame(String seconds, String previousSeconds, String message, int value,
                        double sessionSeconds, double stepSeconds, float alpha) {
        public boolean redeploy() { return "等待重新部署".equals(message); }
        public boolean urgent() { return value > 0 && value <= 3; }
        public boolean zero() { return value == 0; }
    }

    private Title title;
    private String previousSeconds;
    private long sessionNanos;
    private long stepNanos;

    /** Returns at most one cue for a newly observed authoritative value. */
    public Cue observe(Title incoming, long nowNanos) {
        if (incoming == null || !incoming.accepted()) {
            clear();
            return Cue.NONE;
        }
        boolean newSession = title == null || !title.message().equals(incoming.message()) || incoming.value() > title.value();
        boolean changed = newSession || incoming.value() != title.value();
        if (changed) {
            long age = (long)(incoming.ageSeconds() * 1_000_000_000L);
            stepNanos = nowNanos - age;
            previousSeconds = !newSession && incoming.value() == title.value() - 1 ? title.seconds() : null;
            if (newSession) sessionNanos = stepNanos;
        }
        title = incoming;
        if (!changed || incoming.ageSeconds() > .2 || incoming.value() > 10 || "等待重新部署".equals(incoming.message()))
            return Cue.NONE;
        return incoming.value() == 0 ? Cue.ZERO : incoming.value() <= 3 ? Cue.FINAL : Cue.TICK;
    }

    public Frame frame(long nowNanos, float partialTick) {
        if (title == null) return null;
        return new Frame(title.seconds(), previousSeconds, title.message(), title.value(),
            secondsSince(nowNanos, sessionNanos), secondsSince(nowNanos, stepNanos), title.alpha(partialTick));
    }

    public void clear() { title = null; previousSeconds = null; }
    private static double secondsSince(long now, long origin) { return Math.max(0, (now - origin) / 1_000_000_000d); }
    public static float clamp(float value) { return Math.max(0, Math.min(1, value)); }
}
