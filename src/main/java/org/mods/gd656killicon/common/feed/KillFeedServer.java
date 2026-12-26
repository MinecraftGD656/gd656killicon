package org.mods.gd656killicon.common.feed;

import com.mojang.logging.LogUtils;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.server.ServerLifecycleHooks;
import static org.mods.gd656killicon.common.feed.KillFeedEvent.Kind;

public final class KillFeedServer {
    private record Pending(ServerPlayer victim,ServerPlayer attacker,KillFeedEvent event,String room,String dimension,long tick,UUID projectile,boolean broadcast,float health,float maximum,int level) {}
    private static final FatalHitEvidence guns=new FatalHitEvidence();
    private static final List<Pending> pending=new ArrayList<>();
    private static final KillFeedRules.Deaths deaths=new KillFeedRules.Deaths();
    private static boolean scopeErrorReported;
    private static final boolean SBW=ModList.get().isLoaded("superbwarfare");
    private static final boolean TACZ=ModList.get().isLoaded("tacz");
    private KillFeedServer() {}
    public static void register(){MinecraftForge.EVENT_BUS.register(KillFeedServer.class);if(ModList.get().isLoaded("tacz"))TaczFeedEvidence.register();}
    static void gun(ServerPlayer victim,LivingEntity attacker,net.minecraft.world.entity.Entity bullet,String id,boolean headshot){guns.record(new FatalHitEvidence.Hit(victim.getUUID(),victim.getId(),attacker==null?null:attacker.getUUID(),bullet==null?null:bullet.getUUID(),victim.server.getTickCount()),id,headshot);}
    /** Called once by the existing LOWEST-priority accepted LivingDeathEvent path. */
    public static void death(LivingEntity entity,DamageSource source,ServerPlayer attacker){
        enqueue(entity,source,attacker,true);
    }
    /** An explicitly confirmed Conquest downed state also gets private details when another listener cancels death. */
    @SubscribeEvent(priority=EventPriority.LOWEST,receiveCanceled=true) public static void cancelledDeath(LivingDeathEvent event){
        if(!event.isCanceled()||!(event.getEntity() instanceof ServerPlayer victim))return;
        try{if(ConquestFeedScope.downed(victim))enqueue(victim,event.getSource(),event.getSource().getEntity() instanceof ServerPlayer player?player:null,false);}
        catch(ReflectiveOperationException e){reportScopeError(e);}
    }
    private static void enqueue(LivingEntity entity,DamageSource source,ServerPlayer attacker,boolean broadcast){
        if(!(entity instanceof ServerPlayer victim))return;
        long tick=victim.server.getTickCount();if(!deaths.accept(victim.getUUID(),victim.getId(),tick))return;
        try {
            String room=ConquestFeedScope.room(victim),attackerRoom=attacker==null?room:ConquestFeedScope.room(attacker);
            if(!room.equals(attackerRoom))return;
            String dimension=victim.level().dimension().location().toString();String scope=room.isEmpty()?"dimension:"+dimension:"room:"+room;
            Kind kind=kind(source,victim,attacker);String weaponId="",weaponName="";
            // A direct melee attack carries its weapon at the fatal hit. Projectiles keep their own source.
            if(kind==Kind.MELEE&&attacker!=null&&!attacker.getMainHandItem().isEmpty()){
                var stack=attacker.getMainHandItem();weaponName=stack.getHoverName().getString();
                var key=net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(stack.getItem());weaponId=key==null?"":"item:"+key;
            }
            if(source.getDirectEntity()!=null&&source.getDirectEntity()!=attacker&&weaponName.isEmpty())weaponName=source.getDirectEntity().getName().getString();
            if(SBW&&SbwFeedEvidence.gun(source)){
                kind=KillFeedRules.weaponKind(kind,SbwFeedEvidence.headshot(source));String recorded=SbwFeedEvidence.weapon(source);
                if(recorded!=null&&!recorded.isBlank()){weaponId="translate:"+recorded;weaponName="";}
            }
            if(TACZ){String recorded=TaczFeedEvidence.projectileGun(source);if(!recorded.isEmpty()){weaponId="tacz:"+recorded;weaponName="";kind=KillFeedRules.weaponKind(kind,false);}}
            if(weaponName.isEmpty()&&kind==Kind.OTHER)weaponName=source.getMsgId();
            String attackerName=attacker!=null?attacker.getScoreboardName():source.getEntity()==null?"":source.getEntity().getName().getString();
            var event=new KillFeedEvent(UUID.randomUUID(),scope,attacker==null?null:attacker.getUUID(),limit(attackerName,64),victim.getUUID(),victim.getScoreboardName(),limit(weaponId,192),limit(weaponName,128),kind,0,0);
            pending.add(new Pending(victim,attacker,event,room,dimension,tick,source.getDirectEntity()==null?null:source.getDirectEntity().getUUID(),broadcast,attacker==null?0:attacker.getHealth(),attacker==null?0:attacker.getMaxHealth(),ConquestFeedScope.level(attacker)));
        } catch(ReflectiveOperationException e){reportScopeError(e);}
    }
    private static Kind kind(DamageSource source,ServerPlayer victim,ServerPlayer attacker){
        if(attacker!=null&&attacker.getUUID().equals(victim.getUUID()))return Kind.SUICIDE;
        if(source.is(DamageTypeTags.IS_EXPLOSION))return Kind.EXPLOSION;
        if(source.is(DamageTypeTags.IS_FIRE))return Kind.FIRE;
        if(source.is(DamageTypeTags.IS_FALL))return Kind.FALL;
        if(source.is(DamageTypeTags.IS_DROWNING))return Kind.DROWN;
        if(source.getDirectEntity()==attacker&&attacker!=null&&("player".equals(source.getMsgId())||"mob".equals(source.getMsgId())))return Kind.MELEE;
        return Kind.OTHER;
    }
    @SubscribeEvent public static void tick(TickEvent.ServerTickEvent event){
        if(event.phase!=TickEvent.Phase.END)return;var server=ServerLifecycleHooks.getCurrentServer();if(server==null)return;
        long tick=server.getTickCount();
        for(var iterator=pending.iterator();iterator.hasNext();){
            var death=iterator.next();if(tick<=death.tick())continue;iterator.remove();
            KillFeedEvent value=death.event();var gun=guns.find(new FatalHitEvidence.Hit(value.victimId(),death.victim().getId(),value.attackerId(),death.projectile(),death.tick()));
            if(gun!=null){value=new KillFeedEvent(value.eventId(),value.scope(),value.attackerId(),value.attackerName(),value.victimId(),value.victimName(),"tacz:"+gun.id(),"",KillFeedRules.weaponKind(value.kind(),gun.headshot()),0,0);recordWeapon(death,gun.id());}
            else recordWeapon(death,taczWeaponId(value.weaponId()));
            try {
                ServerPlayer victim=server.getPlayerList().getPlayer(value.victimId());
                if(victim!=null&&KillFeedRules.visibleTo(death.room(),death.dimension(),ConquestFeedScope.room(victim),victim.level().dimension().location().toString())){
                    long weaponKills=death.attacker()==null?-1:org.mods.gd656killicon.profile.ProfileServer.weaponKills(death.attacker(),value.weaponId());
                    HudNetwork.observe(victim,DeathObservationEvent.from(value,death.tick(),death.health(),death.maximum(),death.level(),weaponKills));
                }
                if(!death.broadcast())continue;
                for(ServerPlayer viewer:server.getPlayerList().getPlayers())if(KillFeedRules.visibleTo(death.room(),death.dimension(),ConquestFeedScope.room(viewer),viewer.level().dimension().location().toString())){
                    HudNetwork.send(viewer,value.relations(ConquestFeedScope.relation(viewer,death.attacker(),death.room()),ConquestFeedScope.relation(viewer,death.victim(),death.room())));
                }
            }catch(ReflectiveOperationException e){reportScopeError(e);}
        }
        guns.prune(tick);if(tick%200==0)deaths.prune(tick);
    }
    /**
     * 武器生涯计数：复用击杀提示已有的枪弹归因，而不是 TACZ 的 EntityKillByGunEvent。
     * 房间开启倒地时致命枪击会先转入倒地（血量被抬回），TACZ 那边 onHitEntity 的 isDeadOrDying 判定不成立，
     * 击杀事件根本不会发出；受击证据（EntityHurtByGunEvent）与倒地时 cancelledDeath 的入队不受影响。
     */
    private static void recordWeapon(Pending death,String gunId){
        ServerPlayer killer=death.attacker(),victim=death.victim();
        if(killer==null||victim==null||gunId==null||gunId.isBlank())return;
        if(killer.getUUID().equals(victim.getUUID())||killer.isAlliedTo(victim))return;
        if(org.mods.gd656killicon.server.logic.conquest.ConquestRuntimeStatsAdapter.shouldBlockGlobalStatDelta(killer))return;
        org.mods.gd656killicon.profile.ProfileServer.recordWeapon(killer,gunId);
    }
    private static String limit(String value,int max){return value.length()<=max?value:value.substring(0,max);}
    /**
     * TACZ 爆炸击杀（榴弹/火箭等）不会产生 EntityHurtByGunEvent，FatalHitEvidence 里没有记录，
     * 但爆炸伤害的直接实体仍是那颗子弹：入队时 TaczFeedEvidence.projectileGun 已把枪械写成 {@code tacz:<gunId>}。
     */
    private static String taczWeaponId(String weaponId){
        return weaponId!=null&&weaponId.startsWith("tacz:")?weaponId.substring(5):null;
    }
    private static void reportScopeError(Exception e){if(!scopeErrorReported){scopeErrorReported=true;LogUtils.getLogger().error("Cannot resolve room for player kill feed",e);}}
    @SubscribeEvent public static void stopped(ServerStoppedEvent event){pending.clear();guns.clear();deaths.clear();scopeErrorReported=false;}
}
