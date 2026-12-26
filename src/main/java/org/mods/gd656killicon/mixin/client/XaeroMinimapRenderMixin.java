package org.mods.gd656killicon.mixin.client;

import org.mods.gd656killicon.client.gui.theme.BattlefieldPovOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Mark a terrain render only after Xaero's own visibility/effect/screen checks have succeeded. */
@Pseudo
@Mixin(targets="xaero.hud.minimap.module.MinimapRenderer",remap=false)
public abstract class XaeroMinimapRenderMixin {
    @Inject(method="render(Lxaero/hud/minimap/module/MinimapSession;Lxaero/hud/render/module/ModuleRenderContext;Lnet/minecraft/client/gui/GuiGraphics;F)V",
        at=@At(value="INVOKE",target="Lxaero/common/minimap/MinimapProcessor;onRender(Lnet/minecraft/client/gui/GuiGraphics;IIIIDIIFLxaero/common/graphics/CustomVertexConsumers;)V",shift=At.Shift.AFTER),remap=false)
    private void terrainRendered(CallbackInfo callback){BattlefieldPovOverlay.mapDrawn();}
    @Redirect(method="render(Lxaero/hud/minimap/module/MinimapSession;Lxaero/hud/render/module/ModuleRenderContext;Lnet/minecraft/client/gui/GuiGraphics;F)V",
        at=@At(value="INVOKE",target="Lxaero/hud/minimap/module/MinimapSession;getHideMinimapUnderScreen()Z"),remap=false)
    private boolean hudEditorKeepsMap(xaero.hud.minimap.module.MinimapSession session){
        return !(net.minecraft.client.Minecraft.getInstance().screen instanceof org.mods.gd656killicon.client.hud.BattlefieldHudEditorScreen)&&session.getHideMinimapUnderScreen();
    }
}
