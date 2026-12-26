package org.mods.gd656killicon.client.gui.scoreboard;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.scores.PlayerTeam;
import org.lwjgl.glfw.GLFW;
import org.mods.gd656killicon.client.KeyBindings;
import org.mods.gd656killicon.client.config.ScoreboardLoadoutConfigManager;
import org.mods.gd656killicon.client.gui.MainConfigScreen;
import org.mods.gd656killicon.client.gui.tabs.ScoreboardTab;
import org.mods.gd656killicon.network.NetworkHandler;
import org.mods.gd656killicon.network.packet.ScoreboardRequestPacket;
import org.mods.gd656killicon.network.packet.ScoreboardSyncPacket;
import org.mods.gd656killicon.client.gui.scoreboard.ScoreboardPresentation.SortType;

import java.io.IOException;
import java.util.*;
import static org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.*;

/** A client-only view over the native scoreboard meanings and original packet protocol. */
public final class BattlefieldScoreboardScreen extends Screen {
    private Theme theme;
    private final Screen parent;
    private boolean holdToShow;
    private final List<ScoreboardSyncPacket.Entry> entries=new ArrayList<>();
    private final Map<UUID,ScoreboardSyncPacket.Entry> incoming=new LinkedHashMap<>();
    private final int[] scroll=new int[4];
    private final SortType[] sort={SortType.SCORE,SortType.SCORE,SortType.SCORE,SortType.SCORE};
    private final boolean[] ascending=new boolean[4];
    private final String[] serverBindings={"__all__","__all__","__all__","__all__"};
    private int serverColumns=1,serverTotal,loadedThrough,fetchTarget=100;
    private long requestId;
    private int requestedOffset,waitTicks;
    private boolean waiting,initialised,refreshAfterControls;
    private String status="读取战绩…";
    private PostChain blur;
    private float scale,offsetX,offsetY;
    private View rendered;
    private int dragging=-1;
    private double dragRemainder;

    public BattlefieldScoreboardScreen(){this(null);}
    public BattlefieldScoreboardScreen(Screen parent) {
        super(Component.literal("Scoreboard"));this.parent=parent;holdToShow=parent==null;
        theme=ScoreboardThemeSettings.load();
    }
    @Override protected void init() {
        theme=ScoreboardThemeSettings.load();
        scale=Math.min(width/(float)WIDTH,height/(float)HEIGHT);
        offsetX=(width-WIDTH*scale)/2;offsetY=(height-HEIGHT*scale)/2;
        if(blur!=null){blur.close();blur=null;}
        if(theme!=Theme.BF6) {
            try {
                blur=new PostChain(minecraft.getTextureManager(),minecraft.getResourceManager(),minecraft.getMainRenderTarget(),ResourceLocation.fromNamespaceAndPath("gd656killicon","shaders/post/scoreboard_blur.json"));
                blur.resize(minecraft.getWindow().getWidth(),minecraft.getWindow().getHeight());
            }catch(IOException e){LogUtils.getLogger().warn("Scoreboard background blur unavailable",e);}
        }
        if(!initialised) {
            initialised=true;
            ScoreboardLoadoutConfigManager.clearServerSuggestions();
            refresh();
        }else if(refreshAfterControls){refreshAfterControls=false;refresh();}
    }
    public void refresh() {
        fetchTarget=Math.max(100,Math.max(loadedThrough,entries.size()));
        request(0);
    }
    private void request(int offset) {
        if(minecraft.player==null || minecraft.getConnection()==null){status="连接后查看战绩";return;}
        requestId=System.nanoTime();requestedOffset=offset;waiting=true;waitTicks=0;
        if(offset==0)incoming.clear();
        try{NetworkHandler.sendToServer(new ScoreboardRequestPacket(offset,100,requestId));}
        catch(IllegalStateException e){waiting=false;status="读取失败 · R 重试";LogUtils.getLogger().warn("Scoreboard request failed",e);}
    }
    public void receivePage(List<ScoreboardSyncPacket.Entry> page,int offset,int total,long id,int columns,String[] bindings) {
        if(!waiting || id!=requestId || offset!=requestedOffset)return;
        waiting=false;
        for(var entry:page)incoming.put(entry.uuid,entry);
        int nextOffset=offset+page.size();
        if(nextOffset<total && nextOffset<fetchTarget && !page.isEmpty()){request(nextOffset);return;}
        serverColumns=columns==2||columns==4?columns:1;
        for(int i=0;i<4;i++)serverBindings[i]=bindings!=null&&i<bindings.length&&bindings[i]!=null?bindings[i]:"__all__";
        entries.clear();entries.addAll(incoming.values());
        loadedThrough=nextOffset;serverTotal=page.isEmpty()?nextOffset:total;status="";
    }
    public static void receiveNativeData(List<ScoreboardSyncPacket.Entry> page,int offset,int total,long id,int columns,String[] bindings) {
        Screen current=Minecraft.getInstance().screen;
        while(current!=null) {
            if(current instanceof BattlefieldScoreboardScreen scoreboard){scoreboard.receivePage(page,offset,total,id,columns,bindings);return;}
            if(current instanceof ScoreboardThemeScreen selector)current=selector.getParentScreen();
            else if(current instanceof MainConfigScreen config)current=config.getParentScreen();
            else return;
        }
    }
    @Override public void tick() {
        if(minecraft.player==null || minecraft.getConnection()==null){onClose();return;}
        if(holdToShow && !InputConstants.isKeyDown(minecraft.getWindow().getWindow(),KeyBindings.OPEN_SCOREBOARD.getKey().getValue())){onClose();return;}
        if(waiting && ++waitTicks>=100){waiting=false;status="读取超时 · R 重试";}
        if(!waiting && loadedThrough<serverTotal && rendered!=null) {
            for(int i=0;i<rendered.panels().size();i++) {
                if(rendered.panels().get(i).players().size()<bounds(theme,i,rendered.panels().size()).visibleRows()) {
                    loadMore();break;
                }
            }
        }
    }
    @Override public void render(GuiGraphics graphics,int mouseX,int mouseY,float partialTick) {
        theme=ScoreboardThemeSettings.load();
        if(blur!=null) {
            graphics.flush();RenderSystem.disableDepthTest();blur.process(partialTick);
            minecraft.getMainRenderTarget().bindWrite(false);
        }
        rendered=view();
        graphics.fill(0,0,this.width,this.height,BattlefieldScoreboardLayout.background(theme));
        graphics.pose().pushPose();graphics.pose().translate(offsetX,offsetY,0);graphics.pose().scale(scale,scale,1);
        MinecraftScoreboardCanvas canvas=new MinecraftScoreboardCanvas(graphics,theme,scale,offsetX,offsetY);
        BattlefieldScoreboardLayout.render(canvas,rendered);
        float x=(mouseX-offsetX)/scale,y=(mouseY-offsetY)/scale;
        toolbar(canvas,x,y);
        details(canvas,x,y);
        graphics.pose().popPose();
    }
    private int columns() {
        if(serverColumns==1 && "__conquest_solo__".equals(serverBindings[0]))return 1;
        return switch(ScoreboardLoadoutConfigManager.getDisplayMode()) {
            case SINGLE->1;case DOUBLE->2;case QUAD->4;case AUTO->serverColumns;
        };
    }
    private String[] bindings(int count) {
        String[] result=new String[count];
        boolean forced=serverColumns==1&&"__conquest_solo__".equals(serverBindings[0]);
        boolean automatic=ScoreboardLoadoutConfigManager.getDisplayMode()==ScoreboardLoadoutConfigManager.DisplayMode.AUTO;
        for(int i=0;i<count;i++)result[i]=forced?"__conquest_solo__":automatic?serverBindings[i]:ScoreboardLoadoutConfigManager.getPanelTeamBinding(i);
        return result;
    }
    private View view() {
        UUID selfId=minecraft.player==null?null:minecraft.player.getUUID();
        var self=ScoreboardPresentation.self(entries,selfId);
        String fallback=minecraft.player==null||minecraft.player.getTeam()==null?"":minecraft.player.getTeam().getName();
        String selfTeam=self==null||self.teamName.isBlank()?fallback:self.teamName;
        String selfSquad=self==null?"":self.squadLabel;
        int count=columns();String[] bindings=bindings(count);
        boolean forced=serverColumns==1&&"__conquest_solo__".equals(serverBindings[0]);
        boolean solo=ScoreboardPresentation.solo(entries,count,bindings[0],forced,selfId!=null);
        boolean conquest=ScoreboardPresentation.conquest(entries,selfId,fallback,count,bindings[0],count>1?bindings[1]:"",forced);
        if(count==2 && !selfTeam.isBlank() && selfTeam.equals(ScoreboardPresentation.teamKey(bindings[1]))) {
            String swap=bindings[0];bindings[0]=bindings[1];bindings[1]=swap;
        }
        List<Board> panels=new ArrayList<>();Player selfRow=null;
        for(int i=0;i<count;i++) {
            String binding=bindings[i],key=ScoreboardPresentation.teamKey(binding);
            List<ScoreboardSyncPacket.Entry> data=ScoreboardPresentation.rows(entries,binding,ScoreboardTab.isOfflineHidden(),sort[i],ascending[i],this::ping);
            List<Player> rows=new ArrayList<>();
            for(var entry:data) {
                boolean isSelf=entry.uuid.equals(selfId),teammate=!solo&&!selfTeam.isBlank()&&selfTeam.equals(entry.teamName);
                Player row=new Player(entry.uuid.toString(),org.mods.gd656killicon.client.profile.ProfileClient.label(entry.uuid,entry.lastLoginName==null?entry.name:entry.lastLoginName),entry.squadLabel,
                    entry.score,entry.kill,entry.death,entry.assist,entry.revive,ping(entry),isSelf,
                    teammate&&!selfSquad.isBlank()&&selfSquad.equals(entry.squadLabel),entry.spectator,entry.online,teammate);
                rows.add(row);if(isSelf)selfRow=row;
            }
            PlayerTeam team=minecraft.level==null?null:minecraft.level.getScoreboard().getPlayerTeam(ScoreboardPresentation.allTeams(binding)?selfTeam:key);
            String title=solo?"单人枪神竞技":team!=null?team.getDisplayName().getString():ScoreboardPresentation.allTeams(binding)?"ALL PLAYERS":runtimeName(key);
            String badge=solo||ScoreboardPresentation.allTeams(binding)?"ALL":key.toLowerCase(Locale.ROOT).endsWith("_camp_a")?"A":key.toLowerCase(Locale.ROOT).endsWith("_camp_b")?"B":title.length()<=3?title:"—";
            int capacity=ScoreboardPresentation.capacity(binding);
            int online=(int)entries.stream().filter(e->e.online&&(ScoreboardPresentation.allTeams(binding)||key.equals(e.teamName))).count();
            if(solo)capacity=0;
            else if(team!=null) {
                online=0;
                for(String member:team.getPlayers())if(minecraft.getConnection()!=null&&minecraft.getConnection().getPlayerInfo(member)!=null)online++;
            }
            scroll[i]=Math.min(scroll[i],Math.max(0,rows.size()-bounds(theme,i,count).visibleRows()));
            panels.add(new Board(title,rows,scroll[i],badge,online,capacity,!solo&&(key.equals(selfTeam)||ScoreboardPresentation.allTeams(binding)),conquest));
        }
        Match match=ScoreboardMatchSource.read(ScoreboardPresentation.teamKey(bindings[0]));
        return new View(theme,panels,selfRow,match,status,!holdToShow);
    }
    private String runtimeName(String key) {
        if(key.toLowerCase(Locale.ROOT).endsWith("_camp_a"))return "Camp A";
        if(key.toLowerCase(Locale.ROOT).endsWith("_camp_b"))return "Camp B";
        return key.isBlank()?"—":key;
    }
    private int ping(ScoreboardSyncPacket.Entry entry) {
        var info=minecraft.getConnection()==null?null:minecraft.getConnection().getPlayerInfo(entry.uuid);
        return info!=null?info.getLatency():entry.online?entry.ping:-1;
    }
    private void loadMore() {
        if(waiting || loadedThrough>=serverTotal)return;
        incoming.clear();for(var entry:entries)incoming.put(entry.uuid,entry);
        fetchTarget=loadedThrough+100;request(loadedThrough);
    }
    private void toolbar(Canvas c,float mouseX,float mouseY) {
        int color=theme==Theme.BF2042?0xff49f3df:0xffd5e0e3;
        c.rect(20,1053,1880,1,0x40879a9f);
        String[] labels={"R  刷新", "F7  样式与排序", "F8  统计与管理", ScoreboardTab.isOfflineHidden()?"O  显示离线":"O  隐藏离线"};
        for(int i=0;i<labels.length;i++) {
            float x=32+i*220;
            if(mouseX>=x&&mouseX<x+205&&mouseY>=1054)c.rect(x-8,1054,211,26,0x703b555e);
            c.text(labels[i],Face.TEXT,16,x,1058,color,Align.LEFT);
        }
    }
    private void details(Canvas c,float mouseX,float mouseY) {
        if(rendered==null)return;
        for(int i=0;i<rendered.panels().size();i++) {
            Bounds b=bounds(theme,i,rendered.panels().size());Board board=rendered.panels().get(i);
            if(!b.contains(mouseX,mouseY))continue;
            int row=board.scroll()+(int)((mouseY-b.y())/b.rowHeight());
            if(row>=board.players().size() || row>=board.scroll()+b.visibleRows())return;
            Player p=board.players().get(row);
            float x=Math.min(mouseX+22,WIDTH-330),y=Math.min(mouseY+18,HEIGHT-282);
            c.panel(x,y,310,42,0xf20b171d);
            c.panel(x,y+42,310,218,0xb00b171d);
            c.panel(x,y,310,2,0xff8cccd9);c.panel(x,y+259,310,1,0x5079a7b2);
            c.clip(x+12,y,286,42);c.text(p.name(),Face.HEADING,23,x+14,y+12,0xffe2edf0,Align.LEFT);c.unclip();
            String[] labels={"得分","击杀 / 死亡","助攻 / 救援","延迟","队伍","小队","状态"};
            String[] values={""+p.score(),p.kills()+" / "+p.deaths(),p.assists()+" / "+p.revives(),p.ping()<0?"—":p.ping()+" ms",board.name(),p.squad().isBlank()?"—":p.squad(),!p.online()?"离线":p.spectator()?"旁观":"在线"};
            for(int j=0;j<labels.length;j++) {
                c.text(labels[j],Face.TEXT,18,x+14,y+50+j*28,0xff9eb4be,Align.LEFT);
                c.clip(x+110,y+47+j*28,184,27);c.text(values[j],Face.TEXT,18,x+294,y+50+j*28,0xffd7e4e7,Align.RIGHT);c.unclip();
            }
            return;
        }
    }
    private int panelAt(double x,double y) {
        if(rendered==null)return -1;
        for(int i=0;i<rendered.panels().size();i++)if(bounds(theme,i,rendered.panels().size()).contains(x,y))return i;
        return -1;
    }
    @Override public boolean mouseScrolled(double mouseX,double mouseY,double delta) {
        int i=panelAt((mouseX-offsetX)/scale,(mouseY-offsetY)/scale);
        if(i<0)return false;
        scroll[i]=Math.max(0,scroll[i]-(int)Math.signum(delta)*3);
        if(scroll[i]+bounds(theme,i,rendered.panels().size()).visibleRows()>=rendered.panels().get(i).players().size()-3)loadMore();
        return true;
    }
    @Override public boolean mouseClicked(double mouseX,double mouseY,int button) {
        double x=(mouseX-offsetX)/scale,y=(mouseY-offsetY)/scale;
        if(button==0 && y>=1053 && x>=24 && x<900) {
            switch((int)((x-24)/220)) {case 0->refresh();case 1->openChoices();case 2->openNativeControls();case 3->ScoreboardTab.toggleOfflineVisibility();default->{}}
            return true;
        }
        if(theme==Theme.BF6 && button==0 && x>=830&&x<=1170&&y>=995&&y<=1049){if(holdToShow)holdToShow=false;else onClose();return true;}
        if(rendered!=null) for(int i=0;i<rendered.panels().size();i++) {
            Bounds b=bounds(theme,i,rendered.panels().size());
            if(x>=b.x()&&x<b.x()+b.width()&&y>=b.y()-(theme==Theme.BF2042?60:50)&&y<b.y()) {
                double local=x-b.x()-(b.width()-(theme==Theme.BF6?880:theme==Theme.BF2042?670:846));
                SortType selected=null;
                if(theme==Theme.BF6) {
                    if(local>=470&&local<560)selected=SortType.PING;
                    else if(local>=560&&local<660)selected=SortType.SCORE;
                    else if(local>=660&&local<720)selected=SortType.KILL;
                    else if(local>=720&&local<772)selected=rendered.panels().get(i).reviveColumn()?SortType.REVIVE:SortType.DEATH;
                    else if(local>=772&&local<825)selected=SortType.ASSIST;
                }else if(theme==Theme.BF2042) {
                    int column=BattlefieldScoreboardLayout.bf2042ColumnAt(local);
                    if(column>=0&&column<5)selected=new SortType[]{SortType.SCORE,SortType.KILL,SortType.DEATH,SortType.ASSIST,SortType.REVIVE}[column];
                }else {
                    if(local>=560&&local<598)selected=SortType.KILL;
                    else if(local>=598&&local<650)selected=rendered.panels().get(i).reviveColumn()?SortType.REVIVE:SortType.DEATH;
                    else if(local>=650&&local<748)selected=SortType.SCORE;
                    else if(local>=748)selected=SortType.PING;
                }
                if(selected!=null){sort[i]=selected;ascending[i]=button!=0;scroll[i]=0;return true;}
            }
        }
        dragging=button==0?panelAt(x,y):-1;dragRemainder=0;
        return dragging>=0||super.mouseClicked(mouseX,mouseY,button);
    }
    @Override public boolean mouseDragged(double mouseX,double mouseY,int button,double deltaX,double deltaY) {
        if(dragging<0||rendered==null)return super.mouseDragged(mouseX,mouseY,button,deltaX,deltaY);
        dragRemainder-=deltaY/scale/bounds(theme,dragging,rendered.panels().size()).rowHeight();
        int rows=(int)dragRemainder;dragRemainder-=rows;scroll[dragging]=Math.max(0,scroll[dragging]+rows);
        if(scroll[dragging]+bounds(theme,dragging,rendered.panels().size()).visibleRows()>=rendered.panels().get(dragging).players().size()-3)loadMore();
        return true;
    }
    @Override public boolean mouseReleased(double mouseX,double mouseY,int button){dragging=-1;return super.mouseReleased(mouseX,mouseY,button);}
    public void sortAll(SortType type,boolean ascending){Arrays.fill(sort,type);Arrays.fill(this.ascending,ascending);Arrays.fill(scroll,0);}
    public SortType currentSort(){return sort[0];}
    public boolean currentAscending(){return ascending[0];}
    public void openChoices(){holdToShow=false;minecraft.setScreen(new ScoreboardThemeScreen(this,theme,value->theme=value));}
    public void openNativeControls(){
        holdToShow=false;refreshAfterControls=true;
        minecraft.setScreen(parent instanceof MainConfigScreen ? parent : new MainConfigScreen(this,3));
    }
    @Override public boolean keyPressed(int key,int scanCode,int modifiers) {
        if(key==GLFW.GLFW_KEY_F7){openChoices();return true;}
        if(key==GLFW.GLFW_KEY_F8){openNativeControls();return true;}
        if(key==GLFW.GLFW_KEY_O){ScoreboardTab.toggleOfflineVisibility();return true;}
        if(key==GLFW.GLFW_KEY_F6) {
            theme=Theme.values()[(theme.ordinal()+1)%Theme.values().length];Arrays.fill(scroll,0);
            try{ScoreboardThemeSettings.save(theme);}catch(IOException e){status="主题保存失败";LogUtils.getLogger().warn("Could not save scoreboard theme",e);}
            init();return true;
        }
        if(key==GLFW.GLFW_KEY_R&&!waiting){refresh();return true;}
        if(key==GLFW.GLFW_KEY_ESCAPE){onClose();return true;}
        return super.keyPressed(key,scanCode,modifiers);
    }
    @Override public boolean keyReleased(int key,int scanCode,int modifiers) {
        if(KeyBindings.matches(KeyBindings.OPEN_SCOREBOARD,key)){releaseShortcut();return true;}
        return super.keyReleased(key,scanCode,modifiers);
    }
    @Override public void removed(){if(blur!=null){blur.close();blur=null;}}
    @Override public boolean isPauseScreen(){return false;}
    public void releaseShortcut(){if(holdToShow)onClose();}
    @Override public void onClose(){minecraft.setScreen(parent);}
}
