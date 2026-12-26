package org.mods.gd656killicon.mixin.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ChatComponent;
import org.mods.gd656killicon.client.chat.BattlefieldChat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(value=ChatComponent.class,remap=false)
public abstract class BattlefieldChatMixin {
    @Unique private boolean bf656$transformed;
    @Unique private org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.Theme bf656$fontTheme;
    @Unique private int bf656$width;
    @Shadow(aliases={"f_93763_"},remap=false) private int chatScrollbarPos;
    @Shadow(aliases={"f_93764_"},remap=false) private boolean newMessageSinceScroll;
    @Shadow(aliases={"f_93761_"},remap=false) @org.spongepowered.asm.mixin.Final private java.util.List<net.minecraft.client.GuiMessage.Line> trimmedMessages;
    @Inject(method={"render","m_280165_"},at=@At("HEAD"),remap=false)
    private void begin(GuiGraphics graphics,int tick,int mouseX,int mouseY,CallbackInfo callback){
        var chat=(ChatComponent)(Object)this;var theme=org.mods.gd656killicon.client.gui.theme.BattlefieldUiTheme.current();
        if(BattlefieldChat.active()&&(bf656$fontTheme!=theme||bf656$width!=chat.getWidth())){
            int scroll=chatScrollbarPos;boolean unread=newMessageSinceScroll;bf656$fontTheme=theme;bf656$width=chat.getWidth();
            chat.rescaleChat();chat.scrollChat(scroll);newMessageSinceScroll=unread;
        }
        bf656$transformed=BattlefieldChat.begin(graphics,chat,trimmedMessages,chatScrollbarPos,tick);
    }
    @Inject(method={"render","m_280165_"},at=@At("RETURN"),remap=false)
    private void end(GuiGraphics graphics,int tick,int mouseX,int mouseY,CallbackInfo callback){if(bf656$transformed){BattlefieldChat.end(graphics);bf656$transformed=false;}}
    @ModifyVariable(method={"screenToChatX","m_240491_"},at=@At("HEAD"),argsOnly=true,ordinal=0,remap=false)
    private double mouseX(double value){return BattlefieldChat.nativeX((ChatComponent)(Object)this,value);}
    @ModifyVariable(method={"screenToChatY","m_240485_"},at=@At("HEAD"),argsOnly=true,ordinal=0,remap=false)
    private double mouseY(double value){return BattlefieldChat.nativeY((ChatComponent)(Object)this,value);}
    @ModifyVariable(method={"handleChatQueueClicked","m_93772_"},at=@At("HEAD"),argsOnly=true,ordinal=0,remap=false)
    private double queueX(double value){return BattlefieldChat.nativeX((ChatComponent)(Object)this,value);}
    @ModifyVariable(method={"handleChatQueueClicked","m_93772_"},at=@At("HEAD"),argsOnly=true,ordinal=1,remap=false)
    private double queueY(double value){return BattlefieldChat.nativeY((ChatComponent)(Object)this,value);}
    @Inject(method={"getLinesPerPage","m_93816_"},at=@At("RETURN"),cancellable=true,remap=false)
    private void lines(CallbackInfoReturnable<Integer> callback){callback.setReturnValue(BattlefieldChat.capacity((ChatComponent)(Object)this,callback.getReturnValue()));}
    @Inject(method={"getWidth()I","m_93813_()I"},at=@At("RETURN"),cancellable=true,remap=false)
    private void width(CallbackInfoReturnable<Integer> callback){callback.setReturnValue(BattlefieldChat.width((ChatComponent)(Object)this,callback.getReturnValue()));}
    @Redirect(method={"render","m_280165_"},at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/GuiGraphics;fill(IIIII)V"),remap=false,require=0)
    private void backgroundNamed(GuiGraphics g,int x1,int y1,int x2,int y2,int color){BattlefieldChat.fill(g,x1,y1,x2,y2,color);}
    @Redirect(method={"render","m_280165_"},at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/GuiGraphics;m_280509_(IIIII)V"),remap=false,require=0)
    private void backgroundRuntime(GuiGraphics g,int x1,int y1,int x2,int y2,int color){BattlefieldChat.fill(g,x1,y1,x2,y2,color);}
    @Redirect(method={"render","m_280165_"},at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;III)I"),remap=false,require=0)
    private int contentNamed(GuiGraphics g,net.minecraft.client.gui.Font font,net.minecraft.util.FormattedCharSequence text,int x,int y,int color){return BattlefieldChat.draw(g,font,text,x,y,color);}
    @Redirect(method={"render","m_280165_"},at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/GuiGraphics;m_280648_(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;III)I"),remap=false,require=0)
    private int contentRuntime(GuiGraphics g,net.minecraft.client.gui.Font font,net.minecraft.util.FormattedCharSequence text,int x,int y,int color){return BattlefieldChat.draw(g,font,text,x,y,color);}
    @Redirect(method={"render","m_280165_"},at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;III)I"),remap=false,require=0)
    private int queueTextNamed(GuiGraphics g,net.minecraft.client.gui.Font font,net.minecraft.network.chat.Component text,int x,int y,int color){return BattlefieldChat.draw(g,font,text.getVisualOrderText(),x,y,color);}
    @Redirect(method={"render","m_280165_"},at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/GuiGraphics;m_280430_(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;III)I"),remap=false,require=0)
    private int queueTextRuntime(GuiGraphics g,net.minecraft.client.gui.Font font,net.minecraft.network.chat.Component text,int x,int y,int color){return BattlefieldChat.draw(g,font,text.getVisualOrderText(),x,y,color);}
    @ModifyArg(method={"addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;ILnet/minecraft/client/GuiMessageTag;Z)V","m_240465_(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;ILnet/minecraft/client/GuiMessageTag;Z)V"},at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/components/ComponentRenderUtils;wrapComponents(Lnet/minecraft/network/chat/FormattedText;ILnet/minecraft/client/gui/Font;)Ljava/util/List;"),index=0,remap=false,require=0)
    private net.minecraft.network.chat.FormattedText fontNamed(net.minecraft.network.chat.FormattedText text){return themedFont(text);}
    @ModifyArg(method={"addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;ILnet/minecraft/client/GuiMessageTag;Z)V","m_240465_(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;ILnet/minecraft/client/GuiMessageTag;Z)V"},at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/components/ComponentRenderUtils;m_94005_(Lnet/minecraft/network/chat/FormattedText;ILnet/minecraft/client/gui/Font;)Ljava/util/List;"),index=0,remap=false,require=0)
    private net.minecraft.network.chat.FormattedText fontRuntime(net.minecraft.network.chat.FormattedText text){return themedFont(text);}
    @Unique private static net.minecraft.network.chat.FormattedText themedFont(net.minecraft.network.chat.FormattedText text){
        return org.mods.gd656killicon.client.chat.RichChatFont.apply(text,org.mods.gd656killicon.client.gui.theme.BattlefieldUiTheme.current());
    }
}
