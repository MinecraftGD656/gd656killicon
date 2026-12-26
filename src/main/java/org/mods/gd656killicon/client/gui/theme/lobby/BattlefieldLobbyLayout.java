package org.mods.gd656killicon.client.gui.theme.lobby;
import java.util.*;
import static org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.*;
import static org.mods.gd656killicon.client.gui.theme.BattlefieldPovLayout.*;
import org.mods.gd656killicon.client.gui.theme.BattlefieldDeploymentLayout;
/** Three original lobby compositions over separate authored scene plates. */
public final class BattlefieldLobbyLayout {
 public enum Section {PLAY,LOADOUT,SOCIAL,CAREER,SETTINGS}
 public record Action(String id,String label,String detail,boolean enabled){}
 public record Data(Section section,String player,String context,String role,String level,boolean connected,boolean embedded,List<Action> actions){}
 public record Hit(String id,Rect rect,boolean enabled){}
 public interface Canvas extends BattlefieldDeploymentLayout.Canvas {
  default void soldier(Rect r){soldier(r,20);}
  default void soldier(Rect r,float turn){}
 }
 private BattlefieldLobbyLayout(){}
 public static java.util.List<Hit> render(Canvas c,Theme theme,Data d,float mx,float my){
  List<Hit> hits=new ArrayList<>();int ink=theme==Theme.BF2042?0xffbdfbf3:0xffeeeeda,accent=theme==Theme.BF2042?0xff25f4d4:0xffe6ecec;
  String[] tabs={"作战","配装","组队","生涯","设置"};float start=theme==Theme.BF6?680:theme==Theme.BF1?112:40;
  if(theme!=Theme.BF1)c.rect(0,0,1920,65,0xe2070b0e);
  for(int i=0;i<tabs.length;i++){
   Rect r=new Rect(start+i*150,theme==Theme.BF1?35:0,145,65);boolean active=d.section().ordinal()==i;
   if(theme==Theme.BF2042)c.rect(r.x(),r.y(),r.w(),r.h(),active?accent:0x86213137);
   else if(active)c.rect(r.x()+11,r.y()+r.h()-5,r.w()-22,theme==Theme.BF6?5:2,accent);
   boolean enabled=Section.values()[i]!=Section.SOCIAL||d.connected();c.fitted(tabs[i],theme==Theme.BF1?Face.TEXT:Face.HEADING,25,r,!enabled?0xff839397:active&&theme==Theme.BF2042?0xff042427:ink,Align.CENTER);hits.add(new Hit("section:"+Section.values()[i],r,enabled));
  }
  if(theme==Theme.BF6){c.text("656",Face.HEADING,53,36,8,ink,Align.LEFT);c.text("BATTLEFIELD",Face.HEADING,17,186,26,ink,Align.LEFT);}
  else if(theme==Theme.BF1)c.text("六五六大战场",Face.LIGHT,29,1820,47,ink,Align.RIGHT);
  else c.text("六五六大战场",Face.HEADING,21,1880,24,accent,Align.RIGHT);
  c.rect(0,1031,1920,49,0xda070f13);c.text("F6  "+theme.name(),Face.TEXT,17,40,1048,ink,Align.LEFT);
  Rect background=new Rect(1120,1037,240,35);c.fitted("菜单背景",Face.TEXT,16,background,ink,Align.CENTER);hits.add(new Hit("background",background,true));
  Rect classic=new Rect(1390,1037,280,35);c.fitted("切换为原版经典界面",Face.TEXT,16,classic,ink,Align.CENTER);hits.add(new Hit("interface:classic",classic,true));
  c.text(d.connected()?"ESC  返回战场":"退出游戏",Face.TEXT,16,1880,1048,ink,Align.RIGHT);
  if(!d.connected())hits.add(new Hit("quit",new Rect(1720,1037,180,35),true));
  if(d.embedded())return List.copyOf(hits);
  if(d.section()!=Section.PLAY){
   c.text(tabs[d.section().ordinal()],Face.HEADING,44,84,146,ink,Align.LEFT);
   for(int i=0;i<d.actions().size();i++){
    float step=Math.min(92,776f/Math.max(1,d.actions().size())),height=Math.min(78,step-8);Action action=d.actions().get(i);Rect r=new Rect(84,234+i*step,720,height);boolean over=action.enabled()&&inside(r,mx,my);int color=over?accent:0xb51a252d;
    c.rect(r.x(),r.y(),r.w(),r.h(),color);c.rect(r.x(),r.y()+r.h()-1,r.w(),1,0x687f999d);
    c.fitted(action.label(),Face.HEADING,24,new Rect(r.x()+22,r.y()+13,r.w()-44,29),over?0xff10232a:action.enabled()?ink:0xff839397,Align.LEFT);
    c.fitted(action.detail(),Face.TEXT,16,new Rect(r.x()+22,r.y()+44,r.w()-44,24),over?0xff10232a:0xffadc2c5,Align.LEFT);
    hits.add(new Hit(action.id(),r,action.enabled()));
   }
   c.fitted(d.context(),Face.TEXT,22,new Rect(1110,864,695,70),ink,Align.RIGHT);return List.copyOf(hits);
  }
  if(theme==Theme.BF6){
   c.text(d.connected()?"已连接战场":"准备作战",Face.HEADING,20,64,213,ink,Align.LEFT);
   c.fitted(d.context(),Face.TEXT,17,new Rect(64,252,620,60),0xffc2ced0,Align.LEFT);
   int count=Math.min(3,d.actions().size());float y=796-(count-1)*84;for(int i=0;i<count;i++){Action a=d.actions().get(i);Rect r=new Rect(60,y+i*84,310,70);button(c,theme,a,r,mx,my,i==0,hits);}
   c.rect(770,889,440,78,0xcd101b22);c.soldier(new Rect(782,532,416,353),0);c.fitted(d.player(),Face.HEADING,27,new Rect(790,901,380,32),ink,Align.LEFT);c.fitted(d.connected()?d.role():"本地客户端",Face.TEXT,16,new Rect(790,939,380,21),ink,Align.LEFT);
  }else if(theme==Theme.BF2042){
   c.soldier(new Rect(752,532,416,353));
   c.rect(1488,126,372,88,0xc3061b22);c.fitted(d.player(),Face.HEADING,25,new Rect(1508,143,320,32),ink,Align.LEFT);
   c.fitted(d.connected()?"等级  "+d.level():"未连接服务器",Face.TEXT,17,new Rect(1508,181,320,24),ink,Align.LEFT);
   int count=Math.min(3,d.actions().size()),shift=(3-count)*59;
   c.rect(60,624+shift,420,150,0xc8042429);c.text(d.connected()?"作战大厅":"ALL-OUT WARFARE",Face.HEADING,27,80,650+shift,accent,Align.LEFT);
   c.fitted(d.context(),Face.TEXT,18,new Rect(80,694+shift,380,54),ink,Align.LEFT);
   for(int i=0;i<count;i++){Action a=d.actions().get(i);Rect r=new Rect(60,778+shift+i*59,420,53);button(c,theme,a,r,mx,my,i==0,hits);}
  }else{
   c.fitted("欢迎回来，"+d.player()+"。",Face.LIGHT,32,new Rect(88,252,1660,54),ink,Align.LEFT);
   float x=88;for(int i=0;i<d.actions().size();i++){Action a=d.actions().get(i);float w=i==0?682:363;Rect r=new Rect(x,346,w,420);boolean hover=inside(r,mx,my);
    c.rect(r.x(),r.y(),r.w(),r.h(),i==0?0xc7172028:0x8e1b252c);c.rect(r.x(),r.y(),r.w(),2,0x687f999d);
    c.sprite(i==0?"lobby_card_bf1_play":i==1?"lobby_card_bf1_world":"lobby_card_bf1_career",new Rect(x,346,w,226),-1);
    c.rect(x,572,w,194,i==0||hover?0xfff1f0e9:0xa50a121a);int fg=i==0||hover?0xff1b252a:ink;
    c.fitted(a.label(),Face.HEADING,26,new Rect(x+27,594,w-54,48),fg,Align.LEFT);c.fitted(a.detail(),Face.TEXT,18,new Rect(x+27,649,w-54,57),fg,Align.LEFT);
    c.rect(x,721,w,1,i==0?0x40263238:0x708b969d);c.fitted(i==0?"开始":"打开",Face.HEADING,19,new Rect(x+20,731,w-40,27),fg,Align.CENTER);hits.add(new Hit(a.id(),r,a.enabled()));x+=w+10;
   }
   c.fitted(d.context(),Face.TEXT,19,new Rect(88,823,1550,42),ink,Align.LEFT);
  }
  return List.copyOf(hits);
 }
 private static void button(Canvas c,Theme t,Action a,Rect r,float mx,float my,boolean primary,List<Hit> hits){
  boolean hover=inside(r,mx,my);int accent=t==Theme.BF2042?0xff25f4d4:0xffe0e8e9,bg=primary||hover?accent:0xcb14232a;
  c.rect(r.x(),r.y(),r.w(),r.h(),bg);c.rect(r.x(),r.y(),r.w(),1,accent);c.rect(r.x(),r.y()+r.h()-1,r.w(),1,accent);
  c.fitted(a.label(),Face.HEADING,primary?26:20,new Rect(r.x()+16,r.y()+10,r.w()-32,r.h()-20),primary||hover?0xff11232b:0xffd5e3e4,Align.CENTER);hits.add(new Hit(a.id(),r,a.enabled()));
 }
 public static boolean inside(Rect r,double x,double y){return x>=r.x()&&x<r.x()+r.w()&&y>=r.y()&&y<r.y()+r.h();}
}
