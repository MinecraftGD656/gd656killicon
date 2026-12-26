package org.mods.gd656killicon.common.feed;

import com.tacz.guns.api.event.common.EntityKillByGunEvent;
import com.tacz.guns.api.event.common.EntityHurtByGunEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;

/** TACZ emits its gun/headshot evidence after the underlying fatal damage call. */
public final class TaczFeedEvidence {
    static void register(){MinecraftForge.EVENT_BUS.register(new TaczFeedEvidence());}
    @SubscribeEvent public void killed(EntityKillByGunEvent event){
        if(event.getKilledEntity() instanceof ServerPlayer victim)KillFeedServer.gun(victim,event.getAttacker(),event.getBullet(),event.getGunId().toString(),event.isHeadShot());
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) public void beforeHurt(EntityHurtByGunEvent.Pre event){hurt(event);}
    @SubscribeEvent(priority=EventPriority.LOWEST) public void afterHurt(EntityHurtByGunEvent.Post event){hurt(event);}
    private static void hurt(EntityHurtByGunEvent event){if(event.getHurtEntity() instanceof ServerPlayer victim)KillFeedServer.gun(victim,event.getAttacker(),event.getBullet(),event.getGunId().toString(),event.isHeadShot());}
    static String projectileGun(net.minecraft.world.damagesource.DamageSource source){return source.getDirectEntity() instanceof com.tacz.guns.entity.EntityKineticBullet bullet?bullet.getGunId().toString():"";}
}
