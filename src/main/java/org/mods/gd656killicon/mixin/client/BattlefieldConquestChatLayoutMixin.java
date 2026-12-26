package org.mods.gd656killicon.mixin.client;

import org.mods.gd656killicon.client.chat.BattlefieldChat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The active themed chat owns both its rendered placement and pointer coordinates. */
@Pseudo
@Mixin(targets="org.mods.gd656conquest.client.compat.xaero.XaeroMinimapRenderState",remap=false)
public abstract class BattlefieldConquestChatLayoutMixin {
    @Inject(method="resolveShiftUpPixels(I)D",at=@At("HEAD"),cancellable=true,remap=false)
    private static void themedChatOwnsPlacement(int guiHeight,CallbackInfoReturnable<Double> callback){
        if(BattlefieldChat.active())callback.setReturnValue(0.0D);
    }
}
