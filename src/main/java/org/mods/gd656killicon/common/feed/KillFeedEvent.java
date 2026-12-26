package org.mods.gd656killicon.common.feed;

import java.util.UUID;

/** One server-confirmed player death. Names are fallbacks paired with stable player UUIDs. */
public record KillFeedEvent(UUID eventId, String scope, UUID attackerId, String attackerName,
                            UUID victimId, String victimName, String weaponId, String weaponName,
                            Kind kind, int attackerRelation, int victimRelation) {
    public enum Kind { GUN, HEADSHOT, EXPLOSION, MELEE, FALL, FIRE, DROWN, SUICIDE, OTHER }
    public static final int NEUTRAL=0, ALLY=1, ENEMY=2, SELF=3;
    public KillFeedEvent {
        if(eventId==null||victimId==null||kind==null)throw new IllegalArgumentException("Missing death identity");
        scope=bounded(scope,160);attackerName=bounded(attackerName,64);victimName=bounded(victimName,64);
        weaponId=bounded(weaponId,192);weaponName=bounded(weaponName,128);
        if(attackerRelation<0||attackerRelation>3||victimRelation<0||victimRelation>3)throw new IllegalArgumentException("Invalid player relation");
    }
    private static String bounded(String value,int max){if(value==null)return "";if(value.length()>max)throw new IllegalArgumentException("HUD field exceeds "+max);return value;}
    public KillFeedEvent relations(int attacker,int victim){return new KillFeedEvent(eventId,scope,attackerId,attackerName,victimId,victimName,weaponId,weaponName,kind,attacker,victim);}
}
