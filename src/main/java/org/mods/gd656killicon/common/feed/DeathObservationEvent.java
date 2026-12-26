package org.mods.gd656killicon.common.feed;

import java.util.UUID;

/** Victim-only facts for the native downed/death observation flow. */
public record DeathObservationEvent(UUID eventId,String scope,UUID victimId,UUID attackerId,String attackerName,
                                    String weaponId,String weaponName,KillFeedEvent.Kind kind,long serverTick,
                                    float attackerHealth,float attackerMaxHealth,int attackerLevel,long weaponKills) {
    public DeathObservationEvent(UUID eventId,String scope,UUID victimId,UUID attackerId,String attackerName,String weaponId,String weaponName,KillFeedEvent.Kind kind,long serverTick){this(eventId,scope,victimId,attackerId,attackerName,weaponId,weaponName,kind,serverTick,0,0,-1,-1);}
    public DeathObservationEvent(UUID eventId,String scope,UUID victimId,UUID attackerId,String attackerName,String weaponId,String weaponName,KillFeedEvent.Kind kind,long serverTick,float health,float maximum,int level){this(eventId,scope,victimId,attackerId,attackerName,weaponId,weaponName,kind,serverTick,health,maximum,level,-1);}
    public DeathObservationEvent {
        if(eventId==null||victimId==null||kind==null||serverTick<0)throw new IllegalArgumentException("Invalid death observation identity");
        if(scope==null||scope.length()>160||attackerName==null||attackerName.length()>64||weaponId==null||weaponId.length()>192||weaponName==null||weaponName.length()>128)throw new IllegalArgumentException("Invalid death observation text");
        if(!Float.isFinite(attackerHealth)||!Float.isFinite(attackerMaxHealth)||attackerHealth<0||attackerMaxHealth<0||attackerLevel< -1||weaponKills< -1)throw new IllegalArgumentException("Invalid attacker snapshot");
    }
    public static DeathObservationEvent from(KillFeedEvent value,long tick){return new DeathObservationEvent(value.eventId(),value.scope(),value.victimId(),value.attackerId(),value.attackerName(),value.weaponId(),value.weaponName(),value.kind(),tick);}
    public static DeathObservationEvent from(KillFeedEvent value,long tick,float health,float maximum,int level,long kills){return new DeathObservationEvent(value.eventId(),value.scope(),value.victimId(),value.attackerId(),value.attackerName(),value.weaponId(),value.weaponName(),value.kind(),tick,health,maximum,level,kills);}
}
