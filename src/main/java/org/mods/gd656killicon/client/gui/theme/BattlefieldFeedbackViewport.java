package org.mods.gd656killicon.client.gui.theme;
import net.minecraft.client.gui.GuiGraphics;
import org.mods.gd656killicon.client.config.ConfigManager;
/** Original event queues draw in a common 960x540 art space for the three themed presets. */
public final class BattlefieldFeedbackViewport {
 private static GuiGraphics graphics;
 private BattlefieldFeedbackViewport() {}
 public static boolean begin(GuiGraphics g){
  if(BattlefieldAccessibility.classic())return false;
  String id=ConfigManager.getCurrentPresetId();
  if(!java.util.Set.of("00042","00043","00044").contains(id))return false;
  if(graphics!=null)throw new IllegalStateException("Feedback viewport already active");
  graphics=g;float scale=Math.min(g.guiWidth()/960f,g.guiHeight()/540f);
  g.pose().pushPose();g.pose().translate((g.guiWidth()-960*scale)/2,(g.guiHeight()-540*scale)/2,0);g.pose().scale(scale,scale,1);return true;
 }
 public static void end(){graphics.pose().popPose();graphics=null;}
 public static int width(int nativeWidth){return graphics==null?nativeWidth:960;}
 public static int height(int nativeHeight){return graphics==null?nativeHeight:540;}
 public static GuiGraphics graphics(){return graphics;}
}
