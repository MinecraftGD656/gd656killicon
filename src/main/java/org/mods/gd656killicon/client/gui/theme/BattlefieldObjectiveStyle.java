package org.mods.gd656killicon.client.gui.theme;
import static org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.*;

/** Ownership remains explicit while capture and contest add a separate emphasis layer. */
public final class BattlefieldObjectiveStyle {
 public record Style(int outline,int activity,boolean capturing,boolean contested,float fraction) {}
 private BattlefieldObjectiveStyle() {}
 public static Style resolve(Theme theme,Objective point,Camp self){
  int neutral=0xffd5dddc,base=color(theme,point.owner(),self),activity=color(theme,point.driving(),self);
  boolean active=point.driving()==Camp.A||point.driving()==Camp.B;
  boolean contested=point.campACount()>0&&point.campBCount()>0;
  float fraction=point.fraction();
  if(point.owner()==Camp.NEUTRAL&&active&&fraction>=0)base=mix(neutral,activity,fraction);
  if(contested)activity=theme==Theme.BF1?0xffeee4c5:0xffffce6c;
  return new Style(base,activity,active&&point.driving()!=point.owner(),contested,fraction);
 }
 public static int color(Theme theme,Camp team,Camp self){
  if((self!=Camp.A&&self!=Camp.B)||(team!=Camp.A&&team!=Camp.B))return 0xffd5dddc;
  return team==self?BattlefieldPovLayout.ally(theme):BattlefieldPovLayout.enemy(theme);
 }
 private static int mix(int a,int b,float t){t=Math.max(0,Math.min(1,t));int r=Math.round((a>>16&255)*(1-t)+(b>>16&255)*t),g=Math.round((a>>8&255)*(1-t)+(b>>8&255)*t),blue=Math.round((a&255)*(1-t)+(b&255)*t);return 0xff000000|r<<16|g<<8|blue;}
}
