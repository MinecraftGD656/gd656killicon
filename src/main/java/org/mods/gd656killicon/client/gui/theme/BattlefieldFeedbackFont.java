package org.mods.gd656killicon.client.gui.theme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import java.util.*;
import static org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.*;
/** Preserves native rich-text colors, spacing and bold/underline while drawing sharp themed glyphs. */
public final class BattlefieldFeedbackFont {
 private static float scale(){return BattlefieldAccessibility.textScale();}
 private record Run(Style style,String text){}
 private BattlefieldFeedbackFont(){}
 private static Component styled(Component value){return BattlefieldUiTheme.styled(value);}
 private static List<Run> runs(Component value){
  List<Run> result=new ArrayList<>();StringBuilder text=new StringBuilder();Style[] current={null};
  value.getVisualOrderText().accept((index,style,cp)->{if(current[0]!=null&&!current[0].equals(style)){result.add(new Run(current[0],text.toString()));text.setLength(0);}current[0]=style;text.appendCodePoint(cp);return true;});
  if(current[0]!=null)result.add(new Run(current[0],text.toString()));return result;
 }
 private static GuiGraphics graphics(){var g=BattlefieldFeedbackViewport.graphics();return g!=null?g:org.mods.gd656killicon.client.gui.theme.lobby.BattlefieldLobbyScreen.embeddedGraphics();}
 private static float pixel(GuiGraphics g){var m=g.pose().last().pose();return g.guiWidth()/((float)Math.hypot(m.m00(),m.m01())*Minecraft.getInstance().getWindow().getWidth());}
 public static int width(Font f,String value){return width(f,Component.literal(value));}
 public static int width(Font f,Component value){
  var g=graphics();if(g==null)return (int)Math.ceil(f.width(styled(value))*scale());
  float width=0;for(Run run:runs(value))width+=BattlefieldTextRenderer.advanceWidth(g,BattlefieldUiTheme.current(),Face.TEXT,9,run.text())+(run.style().isBold()?pixel(g):0);return (int)Math.ceil(width);
 }
 public static int draw(GuiGraphics g,Font f,String value,int x,int y,int color,boolean shadow){return draw(g,f,Component.literal(value),x,y,color,shadow);}
 public static int draw(GuiGraphics g,Font f,Component value,int x,int y,int color,boolean shadow){
  return draw(g,f,value,x,y,color,shadow,false);
 }
 private static int draw(GuiGraphics g,Font f,Component value,int x,int y,int color,boolean shadow,boolean soft){
  if(graphics()!=null){
   if((color&0xfc000000)==0)color|=0xff000000;
   float cursor=x,pixel=pixel(g);int alpha=color&0xff000000;
   for(Run run:runs(value)){
    int ink=run.style().getColor()==null?color:alpha|run.style().getColor().getValue();
    float width=BattlefieldTextRenderer.advanceWidth(g,BattlefieldUiTheme.current(),Face.TEXT,9,run.text());
    if(shadow)BattlefieldTextRenderer.drawFlow(g,BattlefieldUiTheme.current(),Face.TEXT,9,run.text(),cursor+pixel,y+pixel,alpha|0x071217);
    if(soft)BattlefieldTextRenderer.softFlow(g,BattlefieldUiTheme.current(),Face.TEXT,9,run.text(),cursor,y,ink);
    else BattlefieldTextRenderer.drawFlow(g,BattlefieldUiTheme.current(),Face.TEXT,9,run.text(),cursor,y,ink);
    if(run.style().isBold()){BattlefieldTextRenderer.drawFlow(g,BattlefieldUiTheme.current(),Face.TEXT,9,run.text(),cursor+pixel,y,ink);width+=pixel;}
    if(run.style().isUnderlined())new BattlefieldPovOverlay.GameCanvas(g,BattlefieldUiTheme.current()).rect(cursor,y+10,width,pixel,ink);
    cursor+=width;
   }
   return Math.round(cursor);
  }
  g.pose().pushPose();g.pose().translate(x,y,0);g.pose().scale(scale(),scale(),1);int result=g.drawString(f,styled(value),0,0,color,shadow);g.pose().popPose();return x+Math.round(result*scale());
 }
 public static int electronic(GuiGraphics g,Font f,Component value,int x,int y,int color,long age){
  int width=width(f,value);if((color>>>24)<4)return x+width;
  if(BattlefieldUiTheme.current()!=Theme.BF2042||graphics()==null)return draw(g,f,value,x,y,color,false);
  float alpha=(color>>>24)/255f;
  if(age>=BattlefieldFeedbackEffects.REVEAL_MS){draw(g,f,value,x,y,color,false,true);return x+width;}
  for(int band=0;band<3;band++){
   float reveal=BattlefieldFeedbackEffects.bandReveal(age,band);
   if(reveal<=0)continue;
   int top=y-4+band*6,bottom=top+6;
   BattlefieldGuiClip.transformed(g,x-5,top,x+Math.round((width+10)*reveal)-5,bottom);
   try{draw(g,f,value,x,y,color,false,true);}finally{g.disableScissor();}
  }
  if(age<150){
   float p=Math.max(0,Math.min(1,age/150f));int rgb=color&0xffffff;
   var canvas=new BattlefieldPovOverlay.GameCanvas(g,Theme.BF2042);
   for(int spread=3;spread>=0;spread--)canvas.rect(x-2-spread,y+3-spread,width+4+spread*2,2+spread*2,(Math.round(alpha*(1-p)*(spread==0?66:18))<<24)|rgb);
   float bx=x+(width-3)*p;canvas.rect(bx,y+2,3,5,(Math.round(alpha*(1-p)*150)<<24)|rgb);
  }
  return x+width;
 }
 public static int draw(GuiGraphics g,Font f,String value,float x,float y,int color,boolean shadow){g.pose().pushPose();g.pose().translate(x,y,0);int result=draw(g,f,value,0,0,color,shadow);g.pose().popPose();return result;}
 public static int draw(GuiGraphics g,Font f,Component value,float x,float y,int color,boolean shadow){g.pose().pushPose();g.pose().translate(x,y,0);int result=draw(g,f,value,0,0,color,shadow);g.pose().popPose();return result;}
 public static int draw(GuiGraphics g,Font f,String value,int x,int y,int color){return draw(g,f,value,x,y,color,false);}
 public static int draw(GuiGraphics g,Font f,Component value,int x,int y,int color){return draw(g,f,value,x,y,color,false);}
}
