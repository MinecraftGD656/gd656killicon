package org.mods.gd656killicon.client.downed;

import java.util.UUID;
import static org.mods.gd656killicon.client.downed.DownedTimeline.Attacker;

/** Binds one victim-only fatal-hit receipt to one native observation sequence. */
public final class DownedEvidence {
    private String session="";
    private long sequence=Long.MIN_VALUE,startedNanos;
    private UUID lastUsedEvent,boundEvent;
    private Attacker attacker=Attacker.EMPTY;
    public void begin(String currentSession,long nativeSequence,long nativeStart,Attacker fallback) {begin(currentSession,nativeSequence,nativeStart,fallback,false);}
    public void begin(String currentSession,long nativeSequence,long nativeStart,Attacker fallback,boolean confirmedFromDowned) {
        if(!session.equals(currentSession)||sequence!=nativeSequence) {
            boolean carry=confirmedFromDowned&&session.equals(currentSession)&&boundEvent!=null;
            session=currentSession;sequence=nativeSequence;startedNanos=nativeStart;
            if(!carry){boundEvent=null;attacker=fallback;}
        } else if(boundEvent==null&&attacker.name().isBlank()&&!fallback.name().isBlank()) attacker=fallback;
    }
    public boolean accept(UUID eventId,long receivedAtNanos,Attacker facts) {
        if(boundEvent!=null||eventId.equals(lastUsedEvent)||receivedAtNanos<startedNanos-250_000_000L)return false;
        lastUsedEvent=boundEvent=eventId;attacker=facts;return true;
    }
    public Attacker current(){return attacker;}
    public void clear(){session="";sequence=Long.MIN_VALUE;startedNanos=0;boundEvent=null;attacker=Attacker.EMPTY;}
    public void reset(){clear();lastUsedEvent=null;}
}
