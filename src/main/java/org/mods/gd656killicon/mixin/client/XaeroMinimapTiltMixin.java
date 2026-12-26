package org.mods.gd656killicon.mixin.client;

import net.minecraft.client.gui.GuiGraphics;
import org.mods.gd656killicon.client.gui.theme.BattlefieldPovOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xaero.common.graphics.CustomVertexConsumers;
import xaero.common.minimap.MinimapProcessor;
import xaero.hud.minimap.module.MinimapSession;

/** FBO and SafeMode both composite their completed terrain through this same final screen pose. */
@Pseudo
@Mixin(targets="xaero.common.minimap.render.MinimapRenderer",remap=false)
public abstract class XaeroMinimapTiltMixin {
    @Inject(method="renderMinimap(Lxaero/hud/minimap/module/MinimapSession;Lnet/minecraft/client/gui/GuiGraphics;Lxaero/common/minimap/MinimapProcessor;IIIIDIFLxaero/common/graphics/CustomVertexConsumers;)V",
        at=@At(value="INVOKE",target="Lxaero/common/minimap/render/MinimapRenderer;renderChunks(Lxaero/hud/minimap/module/MinimapSession;Lnet/minecraft/client/gui/GuiGraphics;Lxaero/common/minimap/MinimapProcessor;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/resources/ResourceKey;DIIFFIZZIDDZZLxaero/common/settings/ModSettings;Lxaero/common/graphics/CustomVertexConsumers;)V",shift=At.Shift.AFTER),remap=false)
    private void finalMapPose(MinimapSession session,GuiGraphics graphics,MinimapProcessor processor,int x,int y,int width,int height,double screenScale,int size,float partial,CustomVertexConsumers consumers,CallbackInfo callback){
        BattlefieldPovOverlay.tiltNativeMap(graphics);
    }
}
