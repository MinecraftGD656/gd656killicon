package org.mods.gd656killicon.common.feed;

import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity;
import com.atsuishio.superbwarfare.tools.DamageTypeTool;
import net.minecraft.world.damagesource.DamageSource;

/** SBW records the firing item description on its projectile, before the player can switch weapons. */
final class SbwFeedEvidence {
    private SbwFeedEvidence() {}
    static boolean gun(DamageSource source){return DamageTypeTool.isGunDamage(source);}
    static boolean headshot(DamageSource source){return DamageTypeTool.isHeadshotDamage(source);}
    static String weapon(DamageSource source){return source.getDirectEntity() instanceof ProjectileEntity projectile?projectile.getGunItemId():"";}
}
