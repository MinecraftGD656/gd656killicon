package org.mods.gd656killicon.client.gui.scoreboard;

import java.util.List;
import org.mods.gd656killicon.client.gui.theme.BattlefieldPovOverlay;

/** Reference-space geometry. Both the Minecraft view and the visual fixture use this renderer. */
public final class BattlefieldScoreboardLayout {
    public static final int WIDTH = 1920;
    public static final int HEIGHT = 1080;
    public enum Theme { BF6, BF2042, BF1 }
    public enum Align { LEFT, CENTER, RIGHT }
    public enum Face { TEXT, HEADING, NUMBER, LIGHT, ITALIC }

    public record Player(String id, String name, String squad, int score, int kills, int deaths,
                         int assists, int revives, int ping, boolean self, boolean squadmate,
                         boolean spectator, boolean online, boolean teammate) {}
    public record Board(String name, List<Player> players, int scroll, String badge, int onlineCount,
                        int capacity, boolean friendly, boolean reviveColumn) {
        public Board(String name,List<Player> players,int scroll) {
            this(name,players,scroll,name.length()<=3?name:"—",players.size(),0,
                players.stream().anyMatch(Player::self),false);
        }
    }
    public enum Camp { A, B, NEUTRAL, UNKNOWN }
    public enum ProgressKind { CAPTURE_AXIS, FUSE, UNKNOWN }
    public record Gauge(int value,int goal,String label,boolean unlimited,String textPrefix) {
        public Gauge(int value,int goal,String label){this(value,goal,label,false,"");}
        public Gauge(int value,int goal,String label,boolean unlimited){this(value,goal,label,unlimited,"");}
        public String text(){return unlimited?"∞":value<0?DASH:textPrefix+value;}
        public float fraction(){return unlimited||value<0||goal<=0?-1:Math.max(0,Math.min(1,value/(float)goal));}
        public static Gauge unknown(){return new Gauge(-1,0,DASH);}
    }
    public record Objective(String code,String name,Camp owner,Camp driving,float progress,
                            ProgressKind kind,int campACount,int campBCount) {
        public float fraction() {
            if(!Float.isFinite(progress)||progress<0||progress>100||kind==ProgressKind.UNKNOWN)return -1;
            return kind==ProgressKind.CAPTURE_AXIS?Math.abs(progress-50)/50:progress/100;
        }
        public float control(Camp self){
            if(!Float.isFinite(progress)||progress<0||progress>100||kind==ProgressKind.UNKNOWN)return -1;
            return kind==ProgressKind.CAPTURE_AXIS?(self==Camp.B?progress/100:(100-progress)/100):progress/100;
        }
        public Camp progressCamp(){return kind==ProgressKind.CAPTURE_AXIS?(progress>50?Camp.A:progress<50?Camp.B:Camp.NEUTRAL):driving;}
        public boolean bothPresent(){return campACount>0 && campBCount>0;}
    }
    public record Match(String mode,String map,String time,Gauge leftGauge,Gauge rightGauge,
                        List<Objective> objectives,boolean objectivesKnown,boolean leftIsCampB) {
        public Match { objectives=List.copyOf(objectives); }
        /** Legacy layout fixtures have values but no authoritative goal, so the bars stay unfilled. */
        public Match(String mode,String map,String time,String left,String right) {
            this(mode,map,time,new Gauge(parseValue(left),0,DASH),new Gauge(parseValue(right),0,DASH),List.of(),false,false);
        }
        private static int parseValue(String value){try{return Integer.parseInt(value);}catch(NumberFormatException e){return -1;}}
        public String leftTickets(){return leftGauge.text();}
        public String rightTickets(){return rightGauge.text();}
        public static Match unknown() { return new Match("—", "—", "—", "—", "—"); }
    }
    public record View(Theme theme, List<Board> panels, Player self, Match match, String status, boolean interactive) {
        public View(Theme theme,Board left,Board right,Player self,Match match,String status,boolean interactive) {
            this(theme,List.of(left,right),self,match,status,interactive);
        }
    }
    public record Bounds(float x, float y, float width, float height, float rowHeight, int visibleRows) {
        public boolean contains(double px, double py) {
            return px >= x && px < x + width && py >= y && py < y + height;
        }
    }
    public interface Canvas {
        void rect(float x, float y, float width, float height, int color);
        /** Panel background drawn above the board; falls back to a plain rect. */
        void panel(float x, float y, float width, float height, int color);
        default float pixel(){return 1f;}
        /** y is the top of the font's cap-height box. */
        void text(String text, Face face, float size, float x, float y, int color, Align align);
        void trackedText(String text, Face face, float size, float tracking, float x, float y, int color, Align align);
        /** Complete cell value, measured to its column width and vertically centered in its row. */
        default void cell(String value,Face face,float size,float x,float centerY,float width,int color,Align align){
            text(value,face,size,x,centerY-size/2,color,align);
        }
        void sprite(String name, float x, float y, float width, float height, int color);
        default void avatar(Player player,float x,float y,float size){rect(x,y,size,size,0x603b4751);}
        void clip(float x, float y, float width, float height);
        void unclip();
    }
    private static final int WHITE = 0xffd5e0e3;
    private static final int TEAL = 0xff49f3df;
    private static final int CORAL = 0xffff7864;
    private static final int BF6_BLUE = 0xff62c6f3;
    private static final int GREEN = 0xff8ee65e;
    private static final String DASH = "—";
    private static final float[] BF2042_COLUMNS={354,416,462,508,554,600,646};
    public static int bf2042ColumnAt(double x){
        if(x<310||x>=670)return -1;
        for(int i=0;i<BF2042_COLUMNS.length-1;i++)if(x<(BF2042_COLUMNS[i]+BF2042_COLUMNS[i+1])/2)return i;
        return BF2042_COLUMNS.length-1;
    }

    private BattlefieldScoreboardLayout() {}
    public static int background(Theme theme){return switch(theme){case BF6->0x8005080b;case BF2042->0x33001015;case BF1->0x8c0d1112;};}

    public static Bounds bounds(Theme theme, int side) {
        return bounds(theme,side,2);
    }
    public static Bounds bounds(Theme theme,int side,int columns) {
        int column=side%2,row=side/2;
        return switch (theme) {
            case BF6 -> new Bounds(column==0?64:976,219+row*395,columns==1?1792:880,columns==4?345:740,39,columns==4?8:18);
            case BF2042 -> new Bounds(column==0?541:1230,90+row*510,columns==1?1359:670,columns==4?450:960,30,columns==4?15:32);
            case BF1 -> new Bounds(column==0?98:978,183+row*398,columns==1?1726:846,columns==4?348:746,23.3f,columns==4?14:32);
        };
    }

    public static void render(Canvas c, View view) {
        switch (view.theme()) {
            case BF6 -> bf6(c, view);
            case BF2042 -> bf2042(c, view);
            case BF1 -> bf1(c, view);
        }
        if (view.status() != null && !view.status().isBlank()) {
            c.text(view.status(), Face.TEXT, 17, 960, 1039, WHITE, Align.CENTER);
        }
    }

    private static void bf6(Canvas c, View v) {
        // 部署界面里抬头元素（玩法提示、比分、据点、MATCH TIME）与部署界面自身重复，此时只保留队伍面板与底部提示。
        if (!BattlefieldPovOverlay.deploying()) {
            c.sprite("bf6_conquest", 64, 32, 64, 64, WHITE);
            c.text(v.match().mode(), Face.TEXT, 23, 140, 42, WHITE, Align.LEFT);
            c.text(v.match().map(), Face.TEXT, 19, 140, 68, WHITE, Align.LEFT);
            c.text("MATCH TIME", Face.TEXT, 24, 1778, 44, WHITE, Align.RIGHT);
            c.text(v.match().time(), Face.NUMBER, 20, 1778, 70, WHITE, Align.RIGHT);
            c.sprite("bf6_hourglass", 1792, 32, 64, 64, 0xff9bafb7);
            c.rect(684, 54, 76, 34, 0x70284052);
            c.text(v.match().leftTickets(), Face.NUMBER, 30, 727, 59, 0xff6ce9ff, Align.CENTER);
            gauge(c,v.match().leftGauge(),776,65,180,12,0x9055d8eb);
            gauge(c,v.match().rightGauge(),963,65,180,12,0x90fb765b);
            c.text(v.match().rightTickets(), Face.NUMBER, 30, 1195, 59, CORAL, Align.CENTER);
            objectives(c,v.match(),620,104,680,48,8,BF6_BLUE);
        }
        for(int i=0;i<v.panels().size();i++)bf6Board(c,v.panels().get(i),i,v.panels().size());
        c.sprite("mouse", 849, 1012, 17, 23, WHITE);
        c.text(v.interactive() ? "EXIT SCOREBOARD" : "FULL SCOREBOARD", Face.TEXT, 24, 877, 1014, WHITE, Align.LEFT);
    }

    private static void bf6Board(Canvas c, Board board, int side,int columns) {
        Bounds b = bounds(Theme.BF6, side,columns);
        float x = b.x();
        float extra=b.width()-880,top=b.y()-50;
        int accent = board.friendly() ? BF6_BLUE : CORAL;
        int headerLight=board.friendly()?0xc02b4e63:0xc068352e,headerDeep=board.friendly()?0xc01a3442:0xc044231e;
        c.panel(x,top,b.width(),50,headerLight);c.panel(x,top,50,50,headerDeep);
        c.panel(x+222,top,232+extra,50,headerDeep);c.panel(x+extra+660,top,162,50,headerDeep);
        c.sprite("ALL".equals(board.badge())?"bf6_conquest":"B".equals(board.badge())||"NATO".equalsIgnoreCase(board.name())?"bf6_nato":"bf6_pax", x + 10, top+12, 28, 26, accent);
        c.clip(x+53,top,225,50);
        c.cell(board.name(), Face.HEADING, 20, x + 53, top+25,220, accent, Align.LEFT);c.unclip();
        c.cell(board.onlineCount() + "/"+(board.capacity()>0?board.capacity():"—"), Face.NUMBER, 18, x + 285, top+25,130, 0xffacc3cd, Align.LEFT);
        String[] headers = {"SCORE", "K", board.reviveColumn()?"R":"D", "A"};
        float[] positions = {615, 695, 746, 796};
        for (int i = 0; i < headers.length; i++) c.cell(headers[i], Face.HEADING, 16, x + positions[i]+extra, top+25,i==0?104:40, 0xffb5c8d1, Align.CENTER);
        c.sprite("bf6_flag", x + 843+extra, top+16, 18, 23, 0xffb5c8d1);
        c.clip(x, b.y(), b.width(), b.height());
        int end = Math.min(board.players().size(), board.scroll() + b.visibleRows());
        for (int i = board.scroll(); i < end; i++) {
            Player p = board.players().get(i);
            float y = b.y() + (i - board.scroll()) * b.rowHeight();
            int color = p.self() ? 0xffc0e3a6 : p.squadmate() ? GREEN : 0xffb5c8d1;
            if(!p.online() || p.spectator())color=0xff829398;
            c.rect(x, y, b.width(), 38, p.squadmate() ? 0x803c6225 : p.teammate() ? ((i & 1) == 0 ? 0xa2173345 : 0x90334957) : ((i & 1) == 0 ? 0x9a47221d : 0x905c3832));
            if (p.self()) frame(c, x, y, b.width(), 38, 1.5f, 0xffb4d99d);
            c.rect(x, y, 2, 38, p.squadmate() || p.self() ? GREEN : accent);
            c.cell(Integer.toString(i + 1), Face.NUMBER, 17, x + 20, y + 19,30, color, Align.CENTER);
            c.avatar(p,x+40,y+7,24);
            c.clip(x + 72, y, 382+extra, 38);
            c.cell(p.name(), !p.online()||p.spectator()?Face.ITALIC:Face.TEXT, 17, x + 72, y + 19,382+extra, color, Align.LEFT);
            c.unclip();
            c.cell(p.ping() < 0 ? DASH : Integer.toString(p.ping()), Face.NUMBER, 14, x + 514+extra, y + 19,52, p.ping() > 150 ? CORAL : color, Align.RIGHT);
            c.sprite("monitor", x + 525+extra, y + 11, 18, 17, color);
            c.cell(number(p.score()), Face.NUMBER, 17, x + 615+extra, y + 19,110, color, Align.CENTER);
            c.cell(Integer.toString(p.kills()), Face.NUMBER, 17, x + 695+extra, y + 19,38, color, Align.CENTER);
            c.cell("/", Face.NUMBER, 17, x + 720+extra, y + 19,10, 0x506f8188, Align.CENTER);
            c.cell(Integer.toString(board.reviveColumn()?p.revives():p.deaths()), Face.NUMBER, 17, x + 746+extra, y + 19,38, color, Align.CENTER);
            c.cell("/", Face.NUMBER, 17, x + 771+extra, y + 19,10, 0x506f8188, Align.CENTER);
            c.cell(Integer.toString(p.assists()), Face.NUMBER, 17, x + 796+extra, y + 19,38, color, Align.CENTER);
            c.cell(DASH, Face.NUMBER, 17, x + 850+extra, y + 19,38, color, Align.CENTER);
        }
        c.unclip();
        if (board.players().size() > b.visibleRows()) {
            float footer=Math.min(38,b.height()-b.visibleRows()*b.rowHeight());
            c.rect(x, b.y() + b.height() - footer, b.width(), footer, board.friendly() ? 0xc226475b : 0xc24d2823);
            c.text("— · · · · —", Face.NUMBER, 24, x + b.width() / 2, b.y() + b.height() - footer+8, 0xff99aeb8, Align.CENTER);
        }
        empty(c, board, b, WHITE);
    }

    private static void bf2042(Canvas c, View v) {
        c.rect(20, 30, 502, 247, 0xb3000e14);
        c.text(v.match().mode(), Face.HEADING, 21, 40, 52, 0xffd2edf0, Align.LEFT);
        c.text(v.match().time(), Face.HEADING, 21, 502, 52, 0xffd2edf0, Align.RIGHT);
        c.rect(20, 89, 502, 1, 0x657ca5af);
        c.text(v.match().leftTickets(), Face.HEADING, 32, 40, 100, TEAL, Align.LEFT);
        c.text(v.match().rightTickets(), Face.HEADING, 32, 502, 100, CORAL, Align.RIGHT);
        gauge(c,v.match().leftGauge(),40,136,215,6,0x9853ecdc);
        gauge(c,v.match().rightGauge(),287,136,215,6,0x98ee6b5d);
        objectives(c,v.match(),40,164,462,96,6,TEAL);
        c.rect(20, 277, 502, 111, 0x55223945);
        Player self = v.self();
        c.rect(20, 388, 502, 62, 0xcc081718);
        c.sprite("bf2042_personal", 20, 388, 60, 62, WHITE);
        c.cell(self == null ? DASH : self.name(), Face.HEADING, 17, 91, 408,245, 0xffeef3f0, Align.LEFT);
        c.cell(self == null || self.squad().isBlank() ? DASH : self.squad(), Face.TEXT, 14, 91, 435,245, 0xffb5c4c4, Align.LEFT);
        c.sprite("monitor", 350, 397, 20, 19, WHITE);
        c.rect(380, 388, 60, 62, 0xb000151d);
        c.text(DASH, Face.HEADING, 20, 410, 412, TEAL, Align.CENTER);
        c.text(self == null || self.ping() < 0 ? DASH : self.ping() + " ms", Face.TEXT, 18, 482, 413, WHITE, Align.CENTER);
        String[] labels = {"KILLS", "DEATHS", "ASSISTS"};
        String[] icons = {"kill", "death", "assist"};
        String[] values = self == null ? new String[]{DASH, DASH, DASH} : new String[]{"" + self.kills(), "" + self.deaths(), "" + self.assists()};
        for (int i = 0; i < 3; i++) {
            float x = 20 + i * (502f / 3);
            c.rect(x, 450, 502f / 3 - 1, 170, 0x8821362b);
            c.sprite(icons[i], x + 66, 476, 36, 40, 0xffd4f3f0);
            c.text(labels[i], Face.HEADING, 18, x + 84, 536, TEAL, Align.CENTER);
            c.text(values[i], Face.HEADING, 40, x + 84, 568, 0xffe5faf8, Align.CENTER);
        }
        String[] ribbons = {"COMBAT RIBBON", "OBJECTIVE RIBBON", "WINGMAN RIBBON", "LOGISTICS RIBBON", "INTEL RIBBON"};
        String[] descriptions = {"Perform Kills, Destroy Vehicles", "Capture, Defend, Hold", "Assist, Revive", "Heal, Repair, Resupply", "Spot, EMP"};
        for (int i = 0; i < 5; i++) {
            float y = 620 + i * 80;
            c.rect(20, y, 502, 80, 0x8a081b1a);
            c.cell(ribbons[i] + " " + DASH, Face.HEADING, 17, 40, y + 27,310, TEAL, Align.LEFT);
            c.cell(descriptions[i], Face.TEXT, 13, 40, y + 53,310, TEAL, Align.LEFT);
            c.sprite("ribbon_" + i, 366, y + 10, 140, 57, 0xffb5bfc0);
            c.rect(20, y + 74, 502, 6, 0x506b9992);
        }
        for(int i=0;i<v.panels().size();i++)bf2042Board(c,v.panels().get(i),i,v.panels().size());
    }

    private static void bf2042Board(Canvas c, Board board, int side,int columns) {
        Bounds b = bounds(Theme.BF2042, side,columns);
        float x = b.x();
        float extra=b.width()-670,top=b.y()-60;
        int accent = board.friendly() ? TEAL : 0xffffa49c;
        c.rect(x, top, b.width(), 60, 0xa0071b25);
        c.rect(x, top, 60, 60, accent);
        c.text(board.badge(), Face.HEADING, 26, x + 30, top+19, 0xff001413, Align.CENTER);
        c.clip(x+80,top,230+extra,60);
        c.cell("[" + board.onlineCount() + "] " + (board.name().length()<=3?"PLAYERS":board.name()), Face.HEADING, 16, x + 80, top+30,220+extra, accent, Align.LEFT);c.unclip();
        String[] icons = {"score", "kill", "death", "assist", "revive", "supply", "capture"};
        float[] cols = BF2042_COLUMNS;
        for (int i = 0; i < icons.length; i++) {
            c.sprite(icons[i], x + cols[i]+extra - 13, top+7, 26, 26, 0xffd2edf0);
            c.text(i == 0 ? "SCORE" : "—", Face.TEXT, 15, x + cols[i]+extra, top+40, 0xff7f9ca5, Align.CENTER);
        }
        c.clip(x, b.y(), b.width(), b.height());
        int end = Math.min(board.players().size(), board.scroll() + b.visibleRows());
        for (int i = board.scroll(); i < end; i++) {
            Player p = board.players().get(i);
            float y = b.y() + (i - board.scroll()) * b.rowHeight();
            int color = p.self() || p.squadmate() ? 0xff57c866 : 0xffb1cbd0;
            if(!p.online() || p.spectator())color=0xff829398;
            c.rect(x, y, b.width(), 29, p.self() || p.squadmate() ? 0x6840753c : ((i & 1) == 0 ? 0x50233b42 : 0x65384f57));
            c.rect(x, y + 29, b.width(), 1, 0x30769ca8);
            if (p.self() || p.squadmate()) c.rect(x + 42, y, 4, 29, color);
            c.cell("" + (i + 1), Face.NUMBER, 14, x + 22, y + 15,32, color, Align.CENTER);
            c.avatar(p,x+51,y+4,21);
            c.clip(x + 78, y, 220+extra, 30);
            c.cell(p.name(), !p.online()||p.spectator()?Face.ITALIC:Face.HEADING, 14, x + 78, y + 15,220+extra, color, Align.LEFT);
            c.unclip();
            String[] values = {"" + p.score(), "" + p.kills(), "" + p.deaths(), "" + p.assists(), "" + p.revives(), DASH, DASH};
            for (int j = 0; j < values.length; j++) c.cell(values[j], Face.NUMBER, 15, x + cols[j]+extra, y + 15,j==0?88:38, color, Align.CENTER);
        }
        c.unclip();
        empty(c, board, b, WHITE);
    }

    private static void bf1(Canvas c, View v) {
        c.sprite("bf1_title", 685, 45, 551, 54, WHITE);
        for(int i=0;i<v.panels().size();i++)bf1Board(c,v.panels().get(i),i,v.panels().size());
    }

    private static void bf1Board(Canvas c, Board board, int side,int columns) {
        Bounds b = bounds(Theme.BF1, side,columns);
        float x = b.x();
        float extra=b.width()-846,top=b.y()-50;
        c.clip(x+4,top,472+extra,40);
        c.cell(board.name(), Face.TEXT, 23, x + 4, top+19,472+extra, 0xffd5d7d8, Align.LEFT);c.unclip();
        String[] labels = {"CLASS", "K", board.reviveColumn()?"R":"D", "SCORE", "LATENCY"};
        float[] cols = {518, 580, 616, 695, 790};
        for (int i = 0; i < labels.length; i++) c.cell(labels[i], Face.TEXT, 17, x + cols[i]+extra, top+21,i==0?83:i<3?30:i==3?92:110, 0xffd5d7d8, Align.CENTER);
        c.rect(x, b.y()-11, b.width(), 2, 0x808c9394);
        c.rect(x, b.y(), 2, b.height()-10, 0x608c9394);
        c.clip(x, b.y(), b.width(), b.height());
        int end = Math.min(board.players().size(), board.scroll() + b.visibleRows());
        for (int i = board.scroll(); i < end; i++) {
            Player p = board.players().get(i);
            float y = b.y() + (i - board.scroll()) * b.rowHeight();
            int color = p.self() ? 0xff181b19 : 0xffd4d5d3;
            if(!p.online() || p.spectator())color=0xff829398;
            if (p.self() || p.squadmate()) c.rect(x + 2, y, b.width() - 2, 23, p.self() ? 0xe9ae661a : 0x663e6730);
            c.cell("" + (i + 1), Face.NUMBER, 14, x + 48, y + 11.5f,38, color, Align.RIGHT);
            c.avatar(p,x+66,y+2,19);
            c.clip(x + 102, y, 398+extra, 23);
            c.cell(p.name(), !p.online()||p.spectator()?Face.ITALIC:Face.TEXT, 14, x + 102, y + 11.5f,398+extra, color, Align.LEFT);
            c.unclip();
            c.cell(DASH, Face.TEXT, 14, x + 544+extra, y + 11.5f,28, color, Align.CENTER);
            c.cell("" + p.kills(), Face.NUMBER, 14, x + 580+extra, y + 11.5f,30, color, Align.CENTER);
            c.cell("" + (board.reviveColumn()?p.revives():p.deaths()), Face.NUMBER, 14, x + 616+extra, y + 11.5f,30, color, Align.CENTER);
            c.cell("" + p.score(), Face.NUMBER, 14, x + 695+extra, y + 11.5f,100, color, Align.CENTER);
            c.sprite("latency", x + 790+extra, y + 6, 15, 13, p.ping() > 150 ? 0xffff7051 : color);
            c.cell(p.ping() < 0 ? DASH : "" + p.ping(), Face.NUMBER, 14, x + 838+extra, y + 11.5f,32, p.ping() > 150 ? 0xffff7051 : color, Align.RIGHT);
        }
        c.unclip();
        empty(c, board, b, WHITE);
    }

    private static void gauge(Canvas c,Gauge gauge,float x,float y,float width,float height,int color) {
        c.rect(x,y,width,height,0x40556670);
        float fraction=gauge.fraction();
        if(fraction>0)c.rect(x,y,width*fraction,height,color);
        String goal=gauge.unlimited()?"":gauge.goal()>0?" / "+gauge.goal():" / "+DASH;
        c.text(gauge.label()+goal,Face.TEXT,12,x,y+height+2,WHITE,Align.LEFT);
    }
    private static final int PROGRESS_NEUTRAL=0xffa4afb3;
    /**
     * 据点进度统一渐变：mine 是观察者视角的控制百分比（0~1；0=敌方占满、0.5=中立、1=我方占满）。
     * 0.5 为中性灰，越靠近 0 越偏敌军色、越靠近 1 越偏我军色，全程按 RGB 线性过渡。
     */
    public static int progressTint(float mine,int allyColor,int enemyColor) {
        if(!(mine>=0f))return PROGRESS_NEUTRAL;
        float clamped=mine>1f?1f:mine;
        return blend(PROGRESS_NEUTRAL,clamped>=0.5f?allyColor:enemyColor,Math.abs(clamped-0.5f)*2f);
    }
    /** 据点进度条填充比例：mine 为观察者视角的控制百分比（0~1，0.5=中立），返回 0（中立）~1（该侧占满）。 */
    public static float progressBar(float mine){return !(mine>=0f)?0f:Math.abs(Math.min(1f,mine)-0.5f)*2f;}
    /**
     * 据点进度条颜色：取该据点在观察者视角下的控制百分比后交给 {@link #progressTint}。
     * {@code control(self)} 的方向与 Conquest 的 display 进度相反（display 大=敌方占优），所以这里取补值。
     */
    public static int progressColor(Objective point,Match match,int allyColor,int enemyColor) {
        float control=point.control(match.leftIsCampB()?Camp.B:Camp.A);
        return progressTint(control<0f?-1f:1f-control,allyColor,enemyColor);
    }
    private static int blend(int from,int to,float t) {
        return channel(from,to,t,24)<<24|channel(from,to,t,16)<<16|channel(from,to,t,8)<<8|channel(from,to,t,0);
    }
    private static int channel(int from,int to,float t,int shift) {
        int a=from>>>shift&0xFF,b=to>>>shift&0xFF;
        return Math.max(0,Math.min(255,Math.round(a+(b-a)*t)));
    }
    private static void objectives(Canvas c,Match match,float x,float y,float width,float height,int maxColumns,int friendly) {
        var points=match.objectives();
        if(!match.objectivesKnown() || points.isEmpty()) {
            c.text(match.objectivesKnown()?"据点 0":"据点 "+DASH,Face.TEXT,15,x+width/2,y+5,0xffa4afb3,Align.CENTER);
            return;
        }
        int columns=Math.min(maxColumns,points.size()), rows=(points.size()+columns-1)/columns;
        float cellW=width/columns,cellH=Math.min(32,height/rows);
        float fontSize=Math.max(5,Math.min(18,cellH-8));
        for(int i=0;i<points.size();i++) {
            Objective point=points.get(i);
            float px=x+(i%columns)*cellW,py=y+(i/columns)*cellH,w=Math.max(1,cellW-3);
            c.clip(px,py,w,cellH);
            c.rect(px,py,w,Math.max(1,cellH-2),0x9904161c);
            c.text(point.code(),Face.TEXT,fontSize,px+w/2,py+1,progressColor(point,match,friendly,CORAL),Align.CENTER);
            if(point.bothPresent())c.rect(px,py,2,Math.max(1,cellH-2),0xffffcf70);
            float fraction=point.fraction();
            if(fraction>0)c.rect(px,py+cellH-5,w*fraction,2,progressColor(point,match,friendly,CORAL));
            c.unclip();
        }
    }
    private static void empty(Canvas c, Board b, Bounds box, int color) {
        if (b.players().isEmpty()) c.text(DASH, Face.TEXT, 24, box.x() + box.width() / 2, box.y() + 28, color, Align.CENTER);
    }
    private static void frame(Canvas c, float x, float y, float w, float h, float t, int color) {
        // A hairline thinner than one physical pixel is sampled away by the rasterizer, which used
        // to drop the left or right edge of the self row; never go below one screen pixel.
        float stroke = Math.max(t, c.pixel());
        c.rect(x, y, w, stroke, color); c.rect(x, y + h - stroke, w, stroke, color);
        c.rect(x, y, stroke, h, color); c.rect(x + w - stroke, y, stroke, h, color);
    }
    private static String number(int n) { return String.format(java.util.Locale.ROOT, "%,d", n); }
}
