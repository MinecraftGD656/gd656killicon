package org.mods.gd656killicon.client.gui.scoreboard;

import org.mods.gd656killicon.network.packet.ScoreboardSyncPacket.Entry;
import java.util.*;
import java.util.function.ToIntFunction;

/** Shared native scoreboard meanings, independent of the selected visual theme. */
public final class ScoreboardPresentation {
    public enum SortType { NAME, SCORE, KILL, DEATH, ASSIST, REVIVE, PING }
    private ScoreboardPresentation() {}
    public static boolean allTeams(String binding) {
        return "__all__".equals(binding) || "__conquest_solo__".equals(binding);
    }
    public static String teamKey(String binding) {
        if(binding==null || binding.isBlank() || allTeams(binding))return binding==null?"":binding;
        int separator=binding.indexOf('|');return separator>0?binding.substring(0,separator):binding;
    }
    public static int capacity(String binding) {
        if(binding==null)return 0;
        int index=binding.indexOf("|cap=");
        if(index<0 || index+5>=binding.length())return 0;
        try{return Integer.parseInt(binding.substring(index+5));}catch(NumberFormatException e){return 0;}
    }
    public static boolean runtimeTeam(String team) {
        String value=team==null?"":team.toLowerCase(Locale.ROOT);
        return value.startsWith("room_") && value.contains("_camp_");
    }
    public static Entry self(List<Entry> entries,UUID id) {
        if(id==null)return null;
        for(Entry entry:entries)if(id.equals(entry.uuid))return entry;
        return null;
    }
    public static boolean solo(List<Entry> entries,int columns,String binding,boolean forced,boolean hasPlayer) {
        if(forced)return true;
        if(!hasPlayer || columns!=1 || !allTeams(binding))return false;
        return entries.stream().anyMatch(entry->entry.online && runtimeTeam(entry.teamName));
    }
    public static boolean conquest(List<Entry> entries,UUID selfId,String fallbackTeam,int columns,String left,String right,boolean forcedSolo) {
        if(solo(entries,columns,left,forcedSolo,selfId!=null))return true;
        if(selfId==null || columns!=2 || !runtimeTeam(teamKey(left)) || !runtimeTeam(teamKey(right)))return false;
        Entry self=self(entries,selfId);
        String selfTeam=self==null?"":self.teamName;
        if(selfTeam.isBlank())selfTeam=fallbackTeam==null?"":fallbackTeam;
        return !selfTeam.isBlank() && (selfTeam.equals(teamKey(left)) || selfTeam.equals(teamKey(right)));
    }
    public static List<Entry> rows(List<Entry> entries,String binding,boolean hideOffline,SortType sort,boolean ascending,ToIntFunction<Entry> ping) {
        List<Entry> result=new ArrayList<>();String key=teamKey(binding);
        for(Entry entry:entries) {
            if(hideOffline && !entry.online)continue;
            if(!allTeams(binding) && !key.equals(entry.teamName))continue;
            result.add(entry);
        }
        result.sort((a,b)-> {
            int compare=switch(sort) {
                case NAME -> (a.lastLoginName!=null?a.lastLoginName:a.name).compareToIgnoreCase(b.lastLoginName!=null?b.lastLoginName:b.name);
                case SCORE -> Integer.compare(a.score,b.score);
                case KILL -> Integer.compare(a.kill,b.kill);
                case DEATH -> Integer.compare(a.death,b.death);
                case ASSIST -> Integer.compare(a.assist,b.assist);
                case REVIVE -> Integer.compare(a.revive,b.revive);
                case PING -> Integer.compare(ping.applyAsInt(a),ping.applyAsInt(b));
            };
            if(compare==0)compare=a.uuid.compareTo(b.uuid);
            return ascending?compare:-compare;
        });
        return result;
    }
}
