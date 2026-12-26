package org.mods.gd656killicon.client.gui.theme;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import static org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.*;
import static org.mods.gd656killicon.client.gui.theme.BattlefieldPovLayout.*;
/** Original ribbon artwork frames the native honor name and queue timing. */
public final class BattlefieldHonorArt {
 private BattlefieldHonorArt(){}
 public static boolean render(GuiGraphics g,ResourceLocation nativeIcon,String title,String best,float x,float y,float size,float alpha){
  Theme theme=BattlefieldUiTheme.current();if(theme==Theme.BF6||BattlefieldFeedbackViewport.graphics()==null)return false;
  var c=new BattlefieldPovOverlay.GameCanvas(g,theme,true);int a=Math.max(0,Math.min(255,Math.round(alpha*255))),ink=(a<<24)|(theme==Theme.BF2042?0x45f4d4:0xf1eee4);
  float scale=size/.7f;g.pose().pushPose();try {g.pose().translate(x,y,0);g.pose().scale(scale,scale,1);
  if(theme==Theme.BF2042){c.rect(-480,-36,960,70,((int)(alpha*140)<<24)|0x081e22);c.line(-480,-34,-130,28,1,((int)(alpha*110)<<24)|0x40cfb7);c.line(130,28,480,-34,1,((int)(alpha*110)<<24)|0x40cfb7);}
  Rect frame=theme==Theme.BF1?new Rect(-60,-20,120,40):new Rect(-48,-21,96,42);
  c.sprite("honor_frame_"+theme.name().toLowerCase(java.util.Locale.ROOT),frame,(a<<24)|0xffffff);
  if(theme==Theme.BF2042){

   if(title!=null&&!title.isBlank())c.fitted(title,Face.TEXT,9,new Rect(-226,-11,164,24),ink,Align.RIGHT);
   if(best!=null&&!best.isBlank())c.fitted(best,Face.HEADING,9,new Rect(64,-11,140,24),ink,Align.LEFT);
  }else{
   if(title!=null&&!title.isBlank())c.fitted(title,Face.HEADING,10,new Rect(-180,26,360,24),ink,Align.CENTER);
   if(best!=null&&!best.isBlank())c.fitted(best,Face.TEXT,8,new Rect(-130,-44,260,18),ink,Align.CENTER);
  }
  } finally {g.pose().popPose();}return true;
 }
}
