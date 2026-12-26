package org.mods.gd656killicon.client.gui.scoreboard;

import java.nio.charset.StandardCharsets;
import java.util.*;
import static org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.*;

/** Exact 0.10.6 RoomHudSyncPacket meanings, with no client-inferred denominators. */
public final class ConquestMatchDecoder {
    public record Raw(String room,String state,String selfTeam,String method,int scoreA,int scoreB,
                      int goalA,int goalB,int elapsed,int remaining,String captureIcons,String extraPayload) {
        public Raw(String room,String state,String selfTeam,String method,int scoreA,int scoreB,int goalA,int goalB,int elapsed,int remaining,String icons) {
            this(room,state,selfTeam,method,scoreA,scoreB,goalA,goalB,elapsed,remaining,icons,"");
        }
    }
    private ConquestMatchDecoder() {}
    public static Match decode(Raw raw,String leftTeam) {
        if(raw.room()==null || raw.room().isBlank() || raw.room().equals("-"))return Match.unknown();
        String method=raw.method()==null?"":raw.method().toUpperCase(Locale.ROOT);
        String labelA="—",labelB="—",mode="对局";
        boolean supported=true,asymmetric=false;
        switch(method) {
            case "QUEUE" -> {mode="匹配队列";labelA="人数";labelB="人数";}
            case "TROOP_DEPLETION" -> {mode="兵力消耗";labelA="兵力";labelB="兵力";}
            case "SCORE_TARGET" -> {mode="目标得分";labelA="得分";labelB="得分";}
            case "BREAKTHROUGH" -> {mode="突破";labelA="进攻兵力";labelB="阶段";asymmetric=true;}
            case "RUSH" -> {mode="突袭";labelA="进攻兵力";labelB="阶段";asymmetric=true;}
            case "GUNMASTER" -> {mode="枪王";supported=false;}
            default -> supported=false;
        }
        Gauge a=supported?new Gauge(raw.scoreA(),raw.goalA(),labelA,asymmetric&&raw.scoreA()==-1):Gauge.unknown();
        Gauge b=supported?new Gauge(raw.scoreB(),raw.goalB(),labelB):Gauge.unknown();
        // Breakthrough reads the right gauge as a stage counter, so the number carries its own word.
        if(method.equals("BREAKTHROUGH"))b=new Gauge(raw.scoreB(),raw.goalB(),labelB,false,"阶段 ");
        if(method.equals("GUNMASTER")) {
            a=new Gauge(stage(raw.extraPayload(),"selfstage"),raw.goalA(),"个人阶段");
            b=new Gauge(stage(raw.extraPayload(),"teamstage"),raw.goalB(),"队伍阶段");
        }
        // The labels preserve attack-troop/stage meanings when the friendly panel is Camp B.
        boolean leftB=!method.equals("GUNMASTER") && leftTeam!=null && leftTeam.toLowerCase(Locale.ROOT).endsWith("_camp_b");
        var points=parseObjectives(raw.captureIcons(),method);
        String time=raw.remaining()>=0?"剩余 "+clock(raw.remaining()):method.equals("QUEUE")?"—":raw.elapsed()>=0?"已用 "+clock(raw.elapsed()):"—";
        return new Match(mode,"房间 "+raw.room(),time,leftB?b:a,leftB?a:b,points,raw.captureIcons()!=null,leftB);
    }
    public static List<Objective> parseObjectives(String payload,String method) {
        if(payload==null || payload.isBlank() || payload.equals("-"))return List.of();
        Map<String,Objective> points=new LinkedHashMap<>();
        for(String row:payload.split(";")) {
            String[] columns=row.trim().split(",",-1);
            if(columns.length<8 || !columns[0].equals("C") || columns[1].isBlank())continue;
            String code=columns[1],name=code;
            if(columns.length>8 && !columns[8].isBlank()) {
                try{name=new String(Base64.getUrlDecoder().decode(columns[8]),StandardCharsets.UTF_8);}
                catch(IllegalArgumentException e){name=code;}
            }
            float progress=Float.NaN;
            try {float value=Float.parseFloat(columns[7]);if(Float.isFinite(value)&&value>=0&&value<=100)progress=value;}
            catch(NumberFormatException e){/* This objective still has a valid identity and owner. */}
            ProgressKind kind=switch(method) {
                case "RUSH" -> ProgressKind.FUSE;
                case "TROOP_DEPLETION","SCORE_TARGET","BREAKTHROUGH","QUEUE" -> ProgressKind.CAPTURE_AXIS;
                default -> ProgressKind.UNKNOWN;
            };
            int a=columns.length>9?count(columns[9]):-1,b=columns.length>10?count(columns[10]):-1;
            points.putIfAbsent(code,new Objective(code,name,camp(columns[5]),camp(columns[6]),progress,kind,a,b));
        }
        return points.values().stream().sorted(Comparator.comparing(Objective::code)).toList();
    }
    private static int stage(String payload,String key) {
        if(payload==null || !payload.startsWith("GMHUD|"))return -1;
        for(String part:payload.split("\\|"))if(part.startsWith(key+"=")) {
            int value=count(part.substring(key.length()+1));return value>0?value:-1;
        }
        return -1;
    }
    private static int count(String text){try{return Math.max(-1,Integer.parseInt(text));}catch(NumberFormatException e){return -1;}}
    private static Camp camp(String token){return switch(token){case "T"->Camp.A;case "S"->Camp.B;case "N"->Camp.NEUTRAL;default->Camp.UNKNOWN;};}
    private static String clock(int seconds){return String.format(Locale.ROOT,"%02d:%02d",seconds/60,seconds%60);}
}
