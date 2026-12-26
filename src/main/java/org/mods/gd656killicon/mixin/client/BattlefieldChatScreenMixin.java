package org.mods.gd656killicon.mixin.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import org.mods.gd656killicon.client.chat.BattlefieldChat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(value=ChatScreen.class,remap=false)
public abstract class BattlefieldChatScreenMixin {
    @Redirect(method={"render","m_88315_"},at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/components/EditBox;render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V"),remap=false,require=0)
    private void inputRenderNamed(EditBox input,GuiGraphics graphics,int mouseX,int mouseY,float partialTick){input.render(graphics,mouseX,mouseY,partialTick);BattlefieldChat.input(graphics,input.getValue());}
    @Redirect(method={"render","m_88315_"},at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/components/EditBox;m_88315_(Lnet/minecraft/client/gui/GuiGraphics;IIF)V"),remap=false,require=0)
    private void inputRenderRuntime(EditBox input,GuiGraphics graphics,int mouseX,int mouseY,float partialTick){input.render(graphics,mouseX,mouseY,partialTick);BattlefieldChat.input(graphics,input.getValue());}
    @Redirect(method={"render","m_88315_"},at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/GuiGraphics;fill(IIIII)V"),remap=false,require=0)
    private void inputBackgroundNamed(GuiGraphics g,int left,int top,int right,int bottom,int color){BattlefieldChat.inputBackground(g,left,top,right,bottom,color);}
    @Redirect(method={"render","m_88315_"},at=@At(value="INVOKE",target="Lnet/minecraft/client/gui/GuiGraphics;m_280509_(IIIII)V"),remap=false,require=0)
    private void inputBackgroundRuntime(GuiGraphics g,int left,int top,int right,int bottom,int color){BattlefieldChat.inputBackground(g,left,top,right,bottom,color);}
}
