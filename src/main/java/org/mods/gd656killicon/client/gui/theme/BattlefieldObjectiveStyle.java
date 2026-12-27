package org.mods.gd656killicon.client.gui.theme;
import static org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.*;

/** Ownership remains explicit while capture and contest add a separate emphasis layer. */
public final class BattlefieldObjectiveStyle {
 public record Style(int outline,int activity,boolean capturing,boolean contested,float fraction) {}
 private BattlefieldObjectiveStyle() {}
 public static Style resolve(Theme theme,Objective point,Camp self){
  float control=point.control(self);
  int base=progressTint(control<0?-1:1-control,BattlefieldPovLayout.ally(theme),BattlefieldPovLayout.enemy(theme)),activity=color(theme,point.driving(),self);
  boolean active=point.driving()==Camp.A||point.driving()==Camp.B;
  boolean contested=point.campACount()>0&&point.campBCount()>0;
  if(contested)activity=theme==Theme.BF1?0xffeee4c5:0xffffce6c;
  return new Style(base,activity,active&&point.driving()!=point.owner(),contested,point.fraction());
 }
 public static int color(Theme theme,Camp team,Camp self){
  if((self!=Camp.A&&self!=Camp.B)||(team!=Camp.A&&team!=Camp.B))return 0xffd5dddc;
  return team==self?BattlefieldPovLayout.ally(theme):BattlefieldPovLayout.enemy(theme);
 }
}
