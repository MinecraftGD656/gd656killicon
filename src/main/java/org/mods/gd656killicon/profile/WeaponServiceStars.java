package org.mods.gd656killicon.profile;

/** A display derived from the full career counter, shared by every theme. */
public final class WeaponServiceStars {
    public static final int KILLS_PER_STAR = 100;
    public static final int MAX_STARS = 100;
    private WeaponServiceStars() {}
    public static int count(long kills) {
        return (int)Math.min(MAX_STARS, Math.max(0L, kills) / KILLS_PER_STAR);
    }
}
