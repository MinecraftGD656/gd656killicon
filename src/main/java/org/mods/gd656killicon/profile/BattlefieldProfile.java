package org.mods.gd656killicon.profile;
import java.util.UUID;
import java.util.List;

/** One account identity and one server career, shared by every visual theme. */
public final class BattlefieldProfile {
    public static final int MAX_NAME=24,MAX_AVATAR_BYTES=32768;
    public record Identity(UUID id,String accountName,String displayName,byte[] avatar) {
        public String label(){return displayName.isBlank()?accountName:displayName;}
    }
    public record Career(int level,int maxLevel,int totalXp,int levelXp,int nextLevelXp,
                         float score,int kills,int deaths,int assists,int revives,
                         int matches,int wins,int losses,int draws,double activeMinutes) {}
    public record Count(String id,long count) {}
    public record Battle(String key,String map,String outcome,long time,int seconds,float score,int kills,int deaths,int assists,int revives) {}
    public record History(long since,List<Count> weapons,List<Count> honors,List<Battle> battles,String issue) {
        public History {weapons=List.copyOf(weapons);honors=List.copyOf(honors);battles=List.copyOf(battles);
            if(weapons.size()>20||honors.size()>20||battles.size()>20)throw new IllegalArgumentException("Career history exceeds display limits");}
        public static History empty(){return new History(0,List.of(),List.of(),List.of(),"");}
    }
    private BattlefieldProfile() {}
    public static String rank(int level){
        if(level<0)return "—";
        String[] ranks={"新兵","列兵","上等兵","下士","中士","上士","少尉","中尉","上尉","少校","上校"};
        return ranks[Math.min(ranks.length-1,level/10)];
    }
}
