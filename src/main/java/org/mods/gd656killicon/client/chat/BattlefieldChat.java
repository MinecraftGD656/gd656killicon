package org.mods.gd656killicon.client.chat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.world.entity.player.ChatVisiblity;
import org.mods.gd656killicon.client.gui.theme.*;
import org.mods.gd656killicon.client.hud.*;
import static org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.*;
import static org.mods.gd656killicon.client.hud.BattlefieldHudConfig.Module.CHAT;

/** Transforms vanilla chat as a whole; its components, wrapping, signatures and history stay native. */
public final class BattlefieldChat {
    private static ChatComponent observedChat;
    private static java.util.List<net.minecraft.client.GuiMessage.Line> observedMessages;
    private static int observedScroll;
    private BattlefieldChat() {}
    public static boolean active(){var mc=Minecraft.getInstance();return (!BattlefieldAccessibility.classic()||!BattlefieldHud.setting(BattlefieldUiTheme.current(),CHAT).equals(BattlefieldHudConfig.Setting.DEFAULT))&&BattlefieldAccessibility.personalHud()&&mc.player!=null&&mc.level!=null&&!mc.options.hideGui&&mc.options.chatVisibility().get()!=ChatVisiblity.HIDDEN&&!MenuWorldOverlay.menuActive();}
    private static int lineHeight(){return (int)(9*(Minecraft.getInstance().options.chatLineSpacing().get()+1));}
    private static BattlefieldPovLayout.Rect bounds(){return BattlefieldHud.bounds(BattlefieldUiTheme.current(),CHAT);}
    private static ChatLayout.NativeTransform nativeTransform(ChatComponent chat){var mc=Minecraft.getInstance();var theme=BattlefieldUiTheme.current();return ChatLayout.transform(theme,bounds(),BattlefieldHud.setting(theme,CHAT).chatFontScale(),mc.getWindow().getGuiScaledHeight(),ChatComponent.getWidth(mc.options.chatWidth().get()),chat.getScale(),lineHeight());}
    public static int width(ChatComponent chat,int original){return active()?Math.max(16,(int)((bounds().w()-32)/nativeTransform(chat).scale()-12*chat.getScale())):original;}
    public static boolean needsBackground(){
        var mc=Minecraft.getInstance();if(!active()||BattlefieldAccessibility.classic()||observedChat==null||observedMessages==null||mc.options.textBackgroundOpacity().get()<=0||BattlefieldHud.setting(BattlefieldUiTheme.current(),CHAT).backgroundOpacity()<=0)return false;
        boolean focused=mc.screen instanceof ChatScreen;int tick=mc.gui.getGuiTicks();double opacity=mc.options.chatOpacity().get()*.9+.1;
        // This is the live native list, so a newly arrived message is visible to the pre-HUD capture in the same frame.
        for(int row=0;row<observedChat.getLinesPerPage()&&row+observedScroll<observedMessages.size();row++)if(ChatBackdrop.nativeFade(tick-observedMessages.get(row+observedScroll).addedTime(),focused)*255*opacity>3)return true;
        return false;
    }
    public static boolean begin(GuiGraphics g,ChatComponent chat,java.util.List<net.minecraft.client.GuiMessage.Line> messages,int scroll,int tick){
        observedChat=chat;observedMessages=messages;observedScroll=scroll;
        if(!active())return false;var theme=BattlefieldUiTheme.current();float scale=Math.min(g.guiWidth()/1920f,g.guiHeight()/1080f);
        g.pose().pushPose();g.pose().translate((g.guiWidth()-1920*scale)/2,(g.guiHeight()-1080*scale)/2,0);g.pose().scale(scale,scale,1);
        var transform=nativeTransform(chat);
        boolean focused=Minecraft.getInstance().screen instanceof ChatScreen;int visibleLines=0;float fade=0;
        double textOpacity=Minecraft.getInstance().options.chatOpacity().get()*.9+.1;
        for(int row=0;row<Math.min(chat.getLinesPerPage(),transform.capacity())&&row+scroll<messages.size();row++){
            float value=ChatBackdrop.nativeFade(tick-messages.get(row+scroll).addedTime(),focused);if(value*255*textOpacity<=3)continue;visibleLines=row+1;fade=Math.max(fade,value);
        }
        float visibleHeight=(float)(visibleLines*lineHeight()*chat.getScale()*transform.scale());
        float nativeBackground=Minecraft.getInstance().options.textBackgroundOpacity().get().floatValue();
        var setting=BattlefieldHud.setting(theme,CHAT);boolean backgroundNeeded=visibleLines>0&&nativeBackground>0&&setting.backgroundOpacity()>0;
        if(backgroundNeeded&&!BattlefieldAccessibility.classic()){
            var base=ChatBackdrop.bounds(bounds(),visibleHeight,focused);var placement=BattlefieldHud.transform(theme,CHAT,bounds());
            var actual=new BattlefieldPovLayout.Rect(placement.x(base.x()),placement.y(base.y()),base.w()*placement.scale(),base.h()*placement.scale());
            int glass=setting.background(ChatBackdrop.glass(theme,nativeBackground,fade));int shade=setting.background(ChatBackdrop.shade(theme,nativeBackground,fade));
            if((glass>>>24)>0)BattlefieldHudMaterial.feathered(g,actual,glass,ChatBackdrop.feather(theme)*placement.scale());
            if((shade>>>24)>0)new BattlefieldPovOverlay.GameCanvas(g,theme).rect(actual.x(),actual.y(),actual.w(),actual.h(),shade);
        }
        BattlefieldHud.begin(g,theme,CHAT,bounds());
        if(!BattlefieldAccessibility.classic())ChatLayout.frame(new Canvas(g,theme),theme,bounds(),focused,visibleHeight);
        g.pose().translate(transform.x(),transform.y(),0);g.pose().scale(transform.scale(),transform.scale(),1);return true;
    }
    public static void end(GuiGraphics g){BattlefieldHud.end(g);g.pose().popPose();}
    public static double nativeX(ChatComponent chat,double screen){
        if(!active())return screen;var mc=Minecraft.getInstance();float w=mc.getWindow().getGuiScaledWidth(),h=mc.getWindow().getGuiScaledHeight(),scale=Math.min(w/1920f,h/1080f);
        var theme=BattlefieldUiTheme.current();float x=BattlefieldHud.transform(theme,CHAT,bounds()).inverseX((float)((screen-(w-1920*scale)/2)/scale));return nativeTransform(chat).inverseX(x);
    }
    public static double nativeY(ChatComponent chat,double screen){
        if(!active())return screen;var mc=Minecraft.getInstance();float w=mc.getWindow().getGuiScaledWidth(),h=mc.getWindow().getGuiScaledHeight(),scale=Math.min(w/1920f,h/1080f);
        var theme=BattlefieldUiTheme.current();float y=BattlefieldHud.transform(theme,CHAT,bounds()).inverseY((float)((screen-(h-1080*scale)/2)/scale));return nativeTransform(chat).inverseY(y);
    }
    public static int capacity(ChatComponent chat,int original){return active()?nativeTransform(chat).capacity():original;}
    public static void fill(GuiGraphics g,int x1,int y1,int x2,int y2,int color){
        if(!active()){g.fill(x1,y1,x2,y2,color);return;}
        var theme=BattlefieldUiTheme.current();
        if(BattlefieldAccessibility.classic()){g.fill(x1,y1,x2,y2,BattlefieldHud.background(theme,CHAT,color));return;}
        // Only the full-width message/queue backgrounds are restyled; trust indicators retain their native colour.
        if(x2-x1>20)ChatLayout.row(new Canvas(g,theme),theme,x1,y1,x2-x1,y2-y1,color);
        else g.fill(x1,y1,x2,y2,BattlefieldHud.content(theme,CHAT,color));
    }
    public static int textColor(int color){return active()?BattlefieldHud.content(BattlefieldUiTheme.current(),CHAT,color):color;}
    public static int draw(GuiGraphics g,net.minecraft.client.gui.Font font,net.minecraft.util.FormattedCharSequence text,int x,int y,int color){
        int ink=textColor(color);return (ink>>>24)<4?x:g.drawString(font,text,x,y,ink,false);
    }
    public static void input(GuiGraphics g,String value){
        if(!active()||BattlefieldAccessibility.classic())return;var theme=BattlefieldUiTheme.current();int ink=BattlefieldHud.frame(theme,CHAT,BattlefieldPovLayout.ink(theme));
        int y=g.guiHeight()-15;g.fill(2,y,g.guiWidth()-2,y+1,ink);
        String channel=ChatLayout.channel(value,net.minecraftforge.fml.ModList.get().isLoaded("gd656conquest"));
        int content=BattlefieldHud.content(theme,CHAT,BattlefieldPovLayout.ink(theme));
        if((content>>>24)>3)BattlefieldUiTheme.drawText(g,channel,5,y-13,content);
    }
    public static void inputBackground(GuiGraphics g,int left,int top,int right,int bottom,int color){int tint=active()?BattlefieldHud.background(BattlefieldUiTheme.current(),CHAT,color):color;if((tint>>>24)>0)g.fill(left,top,right,bottom,tint);}
    private static final class Canvas extends BattlefieldPovOverlay.GameCanvas implements ChatLayout.Canvas {
        Canvas(GuiGraphics g,Theme theme){super(g,theme);}
        public int background(int color){return BattlefieldHud.background(theme,CHAT,color);}
        public int frame(int color){return BattlefieldHud.frame(theme,CHAT,color);}
        public int content(int color){return BattlefieldHud.content(theme,CHAT,color);}
    }
}
