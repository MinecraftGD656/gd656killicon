package org.mods.gd656killicon.client.gui.theme.lobby;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.gui.ModListScreen;
import org.mods.gd656killicon.client.gui.MainConfigScreen;
import org.mods.gd656killicon.client.gui.theme.*;
import org.mods.gd656killicon.client.sounds.BattlefieldAudio;
import java.util.*;
import static org.mods.gd656killicon.client.gui.theme.lobby.BattlefieldLobbyLayout.*;

/** One frontend hosts native page lifecycles, original callbacks and configuration transactions. */
public final class BattlefieldLobbyScreen extends Screen {
    public static final int PAGE_WIDTH=960,PAGE_HEIGHT=450;
    private static boolean creatingPage;
    private final Screen parent;
    private Section section;
    private Screen page;
    private List<Hit> hits=List.of();
    private int focus;
    private boolean keyboardFocus;
    private long nextRefresh;
    private String initialPage;
    private boolean previousDeployment;
    private String notice="";
    private long noticeUntil,quickJoinSentAt;
    private static boolean embedding;
    private static GuiGraphics embeddedGraphics;
    public BattlefieldLobbyScreen(Screen parent,Section section){super(Component.literal("六五六大战场"));this.parent=parent;this.section=section;}
    public static BattlefieldLobbyScreen forPage(Screen parent,Section section,String id){var screen=new BattlefieldLobbyScreen(parent,section);screen.initialPage=id;return screen;}
    public static boolean embedding(){return embedding;}
    public static boolean pageViewportActive(){return creatingPage||embedding||Minecraft.getInstance().screen instanceof BattlefieldLobbyScreen lobby&&lobby.page!=null;}
    public static GuiGraphics embeddedGraphics(){return embeddedGraphics;}
    public static void notifyQuickJoinResult(boolean success){
        Minecraft mc=Minecraft.getInstance();
        if(success){if(mc.screen!=null)mc.setScreen(null);return;}
        if(mc.screen instanceof BattlefieldLobbyScreen lobby){
            lobby.quickJoinSentAt=0;lobby.notice="无法快速加入，请查看聊天提示";lobby.noticeUntil=System.currentTimeMillis()+2600;
        }
    }
    public Section section(){return section;}
    public static final class ReturnTarget extends Screen {
        final BattlefieldLobbyScreen owner;
        ReturnTarget(BattlefieldLobbyScreen owner){super(Component.empty());this.owner=owner;}
    }
    public static BattlefieldLobbyScreen returnTo(ReturnTarget target){target.owner.closePage();target.owner.section=Section.PLAY;return target.owner;}
    private Screen returnTarget(){return new ReturnTarget(this);}
    @Override protected void init(){BattlefieldMenuBackgrounds.refresh();if(initialPage!=null){String id=initialPage;initialPage=null;openPage(id);}else if(page!=null)page.init(minecraft,PAGE_WIDTH,PAGE_HEIGHT);else if(section==Section.SOCIAL&&connected())openPage("social");refresh();previousDeployment=BattlefieldLobbySource.provider()!=null&&BattlefieldLobbySource.provider().deploymentActive();}
    private boolean connected(){return minecraft.player!=null&&minecraft.level!=null;}
    private void refresh(){if(connected()&&BattlefieldLobbySource.provider()!=null)BattlefieldLobbySource.provider().refresh();nextRefresh=System.currentTimeMillis()+1200;}
    @Override public void tick(){BattlefieldCombatTheme.synchronize();if(page==null&&System.currentTimeMillis()>=nextRefresh)refresh();if(page!=null)page.tick();boolean deployment=BattlefieldLobbySource.provider()!=null&&BattlefieldLobbySource.provider().deploymentActive();if(deployment&&!previousDeployment&&section==Section.PLAY)minecraft.setScreen(null);previousDeployment=deployment;}
    private BattlefieldLobbySource.Identity identity(){return connected()&&BattlefieldLobbySource.provider()!=null?BattlefieldLobbySource.provider().identity():new BattlefieldLobbySource.Identity("选择单人世界或连接服务器","—","—",false);}
    private List<Action> actions(){
        var list=new ArrayList<Action>();boolean online=connected();
        switch(section){
            case PLAY->{
                if(online){list.add(new Action("quick-join","快速加入","立即加入可用房间",true));list.add(new Action("rooms","浏览作战房间","选择房间与模式",true));list.add(new Action("loadout","自定义配装","兵种、枪械与装备",true));}
                else{list.add(new Action("multiplayer","多人游戏","连接 Minecraft 服务器",true));list.add(new Action("singleplayer","单人游戏","选择或创建本地世界",true));list.add(new Action("settings","设置","游戏与界面设置",true));}
            }
            case LOADOUT->{list.add(new Action("loadout","兵种与装备",online?"武器自定义、六类配件与战术道具":"进入世界后读取真实配装",online));list.add(new Action("vehicles","载具部署","查看房间允许部署的载具",online));}
            case CAREER->{list.add(new Action("personal","个人档案","军衔、经验、服役统计与个人资料",online));list.add(new Action("room-stats","房间统计","各房间的对局、胜负与活跃情况",online));list.add(new Action("parkour","跑酷排行榜","跑酷数据与排名",online));}
            case SETTINGS->{list.add(new Action("display","显示与兼容","字号、经典界面与原版个人 HUD",true));list.add(new Action("hud-layout","HUD 排版与透明度","拖动位置、颜色、缩放与透明度",true));list.add(new Action("game-options","游戏设置","显示、声音、操作、资源包与语言",true));list.add(new Action("hud-config","HUD 与击杀反馈","原全局配置、保存与取消",true));list.add(new Action("hud-elements","主题与元素","原模式、预设和元素参数",true));list.add(new Action("control-panel","全部界面设置","完整 Killicon 控制面板与帮助",true));list.add(new Action("mods","模组","查看已安装模组及配置入口",true));if(identity().admin())list.add(new Action("administration","服务器管理","原房间、载具、物品与配件管理权限",true));}
        }
        return List.copyOf(list);
    }
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float partialTick){
        background(g);float scale=Math.min(width/1920f,height/1080f),ox=(width-1920*scale)/2,oy=(height-1080*scale)/2;
        if(page!=null){
            g.enableScissor(Math.round(ox),Math.round(oy+115*scale),Math.round(ox+1920*scale),Math.round(oy+1015*scale));
            g.pose().pushPose();g.pose().translate(ox,oy+115*scale,0);g.pose().scale(scale*2,scale*2,1);embedding=true;embeddedGraphics=g;
            try{page.render(g,Math.round((mouseX-ox)/(scale*2)),Math.round((mouseY-oy-115*scale)/(scale*2)),partialTick);}finally{embedding=false;embeddedGraphics=null;g.pose().popPose();g.disableScissor();}
        }
        var state=identity();g.pose().pushPose();g.pose().translate(ox,oy,0);g.pose().scale(scale,scale,1);
        var canvas=new LobbyCanvas(g);String player=minecraft.player==null?minecraft.getUser().getName():org.mods.gd656killicon.client.profile.ProfileClient.label(minecraft.player.getUUID(),minecraft.player.getScoreboardName());
        hits=BattlefieldLobbyLayout.render(canvas,BattlefieldUiTheme.current(),new Data(section,player,state.context(),state.role(),state.level(),connected(),page!=null,actions()),(mouseX-ox)/scale,(mouseY-oy)/scale);
        if(page!=null)canvas.fitted("‹ 返回大厅",org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.Face.TEXT,17,new BattlefieldPovLayout.Rect(40,75,190,30),0xffe0eeee,org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.Align.LEFT);
        if(System.currentTimeMillis()<noticeUntil&&!notice.isEmpty())canvas.fitted(notice,org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.Face.TEXT,19,new BattlefieldPovLayout.Rect(64,556,640,34),0xffe08585,org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.Align.LEFT);
        if(quickJoinSentAt>0&&System.currentTimeMillis()-quickJoinSentAt>1500){quickJoinSentAt=0;notice="快速加入无响应：请确认服务器端已更新";noticeUntil=System.currentTimeMillis()+3200;}
        if(keyboardFocus&&page==null&&!hits.isEmpty()){
            focus=Math.min(focus,hits.size()-1);var r=hits.get(focus).rect();int color=BattlefieldUiTheme.current()==org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.Theme.BF2042?0xff45f4d4:0xfff2f3eb;
            canvas.line(r.x()-4,r.y()-4,r.x()+r.w()+4,r.y()-4,2,color);canvas.line(r.x()-4,r.y()+r.h()+4,r.x()+r.w()+4,r.y()+r.h()+4,2,color);
            canvas.line(r.x()-4,r.y()-4,r.x()-4,r.y()+r.h()+4,2,color);canvas.line(r.x()+r.w()+4,r.y()-4,r.x()+r.w()+4,r.y()+r.h()+4,2,color);
        }
        g.pose().popPose();
    }
    private static final class LobbyCanvas extends BattlefieldPovOverlay.GameCanvas implements BattlefieldLobbyLayout.Canvas {
        LobbyCanvas(GuiGraphics g){super(g,BattlefieldUiTheme.current());}
        @Override public void soldier(BattlefieldPovLayout.Rect r,float turn){
            var player=Minecraft.getInstance().player;if(player==null)return;
            g.flush();net.minecraft.client.gui.screens.inventory.InventoryScreen.renderEntityInInventoryFollowsMouse(g,Math.round(r.x()+r.w()/2),Math.round(r.y()+r.h()),Math.round(r.h()*.46f),turn,-8,player);g.flush();
        }
        @Override public void sprite(String name,BattlefieldPovLayout.Rect r,int color){
            if(!name.startsWith("lobby_card_")){super.sprite(name,r,color);return;}
            int[] size=switch(name){case "lobby_card_bf1_play"->new int[]{488,135};case "lobby_card_bf1_career"->new int[]{230,108};case "lobby_card_bf1_world"->new int[]{1023,575};default->throw new IllegalArgumentException(name);};
            var id=ResourceLocation.fromNamespaceAndPath("gd656killicon","textures/lobby/"+name+".png");g.flush();Minecraft.getInstance().getTextureManager().getTexture(id).setFilter(true,false);RenderSystem.setShaderColor(1,1,1,1);
            g.blit(id,Math.round(r.x()),Math.round(r.y()),Math.round(r.w()),Math.round(r.h()),0,0,size[0],size[1],size[0],size[1]);
        }

    }
    private void background(GuiGraphics g){
        BattlefieldMenuBackgrounds.drawLobby(g,width,height);
    }
    private void navigate(Section value){
        if(!pageExitAllowed())return;
        Runnable change=()->{closePage();section=value;focus=0;if(connected()){if(value==Section.LOADOUT)openPage("loadout");else if(value==Section.SOCIAL)openPage("social");}};
        if(page instanceof MainConfigScreen config)config.requestExitTo(change);else change.run();
    }
    public void requestPage(String id,Section destination){
        if(!pageExitAllowed())return;
        Runnable change=()->{closePage();section=destination;openPage(id);};
        if(page instanceof MainConfigScreen config)config.requestExitTo(change);else change.run();
    }
    private void closePage(){if(page!=null){page.removed();page=null;}}
    private boolean pageExitAllowed(){return !(page instanceof org.mods.gd656killicon.client.profile.ProfileScreen profile)||profile.canLeave();}
    private void openPage(String id){
        if(!pageExitAllowed())return;
        closePage();Screen parent=returnTarget();creatingPage=true;
        try {
            page=switch(id){case "personal"->new org.mods.gd656killicon.client.profile.ProfileScreen(parent);case "hud-config"->new MainConfigScreen(parent,1);case "hud-elements"->new MainConfigScreen(parent,2);case "control-panel"->new MainConfigScreen(parent);default->BattlefieldLobbySource.provider()==null?null:BattlefieldLobbySource.provider().page(id,parent);};
            if(page!=null)page.init(minecraft,PAGE_WIDTH,PAGE_HEIGHT);
        } finally {creatingPage=false;}
    }
    private void activate(String id){
        BattlefieldAudio.play(id.startsWith("section:")?BattlefieldAudio.Event.UI_SELECT:BattlefieldAudio.Event.UI_CONFIRM);
        if(id.startsWith("section:")){navigate(Section.valueOf(id.substring(8)));return;}
        switch(id){
            case "quit"->minecraft.stop();
            case "quick-join"->{var provider=BattlefieldLobbySource.provider();if(provider!=null){quickJoinSentAt=System.currentTimeMillis();provider.quickJoin();}}
            case "singleplayer"->minecraft.setScreen(new SelectWorldScreen(this));
            case "multiplayer"->minecraft.setScreen(new JoinMultiplayerScreen(this));
            case "game-options"->minecraft.setScreen(new OptionsScreen(this,minecraft.options));
            case "mods"->minecraft.setScreen(new ModListScreen(this));
            case "settings"->navigate(Section.SETTINGS);
            case "display"->minecraft.setScreen(new BattlefieldDisplayScreen(this));
            case "background"->minecraft.setScreen(new BattlefieldBackgroundScreen(this));
            case "interface:classic"->{
                if(!pageExitAllowed())return;
                Runnable change=()->{closePage();BattlefieldDisplayScreen.switchInterface();};
                if(page instanceof MainConfigScreen config)config.requestExitTo(change);else change.run();
            }
            case "hud-layout"->minecraft.setScreen(new org.mods.gd656killicon.client.hud.BattlefieldHudEditorScreen(this));
            default->openPage(id);
        }
    }
    private double[] local(double x,double y){float s=Math.min(width/1920f,height/1080f);return new double[]{(x-(width-1920*s)/2)/s,(y-(height-1080*s)/2)/s};}
    @Override public boolean mouseClicked(double x,double y,int button){keyboardFocus=false;double[] p=local(x,y);if(button==0){
        if(page!=null&&p[1]>=75&&p[1]<110&&p[0]<250){onClose();return true;}
        for(Hit hit:hits)if(hit.enabled()&&BattlefieldLobbyLayout.inside(hit.rect(),p[0],p[1])){activate(hit.id());return true;}}
        return page!=null&&p[1]>=115&&p[1]<1015?page.mouseClicked(p[0]/2,(p[1]-115)/2,button):super.mouseClicked(x,y,button);
    }
    @Override public boolean mouseReleased(double x,double y,int button){double[] p=local(x,y);return page!=null?page.mouseReleased(p[0]/2,(p[1]-115)/2,button):super.mouseReleased(x,y,button);}
    @Override public boolean mouseDragged(double x,double y,int button,double dx,double dy){double[] p=local(x,y);float s=Math.min(width/1920f,height/1080f);return page!=null?page.mouseDragged(p[0]/2,(p[1]-115)/2,button,dx/(s*2),dy/(s*2)):super.mouseDragged(x,y,button,dx,dy);}
    @Override public boolean mouseScrolled(double x,double y,double delta){double[] p=local(x,y);return page!=null?page.mouseScrolled(p[0]/2,(p[1]-115)/2,delta):super.mouseScrolled(x,y,delta);}
    @Override public boolean charTyped(char ch,int modifiers){return page!=null?page.charTyped(ch,modifiers):super.charTyped(ch,modifiers);}
    @Override public void onFilesDrop(java.util.List<java.nio.file.Path> files){if(page!=null)page.onFilesDrop(files);}
    @Override public boolean keyPressed(int key,int scan,int modifiers){
        if(page!=null)return page.keyPressed(key,scan,modifiers);
        if(key==258||key==262||key==264||key==263||key==265){
            int direction=key==263||key==265||(key==258&&(modifiers&1)!=0)?-1:1;
            if(!keyboardFocus){keyboardFocus=true;focus=0;}else for(int i=0;i<hits.size();i++){focus=Math.floorMod(focus+direction,Math.max(1,hits.size()));if(hits.get(focus).enabled())break;}
            BattlefieldAudio.play(BattlefieldAudio.Event.UI_SELECT);return true;
        }
        if(key==257||key==32){if(!hits.isEmpty()&&hits.get(focus).enabled())activate(hits.get(focus).id());return true;}
        return super.keyPressed(key,scan,modifiers);
    }
    @Override public void onClose(){BattlefieldAudio.play(BattlefieldAudio.Event.UI_BACK);if(page!=null){page.onClose();return;}if(connected())minecraft.setScreen(parent);else if(section!=Section.PLAY)navigate(Section.PLAY);}
    @Override public boolean isPauseScreen(){return page!=null?page.isPauseScreen():minecraft==null||minecraft.level==null;}
    @Override public void removed(){if(page!=null)page.removed();}
}
