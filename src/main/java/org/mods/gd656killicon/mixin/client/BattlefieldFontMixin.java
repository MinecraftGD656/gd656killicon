package org.mods.gd656killicon.mixin.client;
import net.minecraft.client.gui.font.GlyphRenderTypes;
import net.minecraft.resources.ResourceLocation;
import org.mods.gd656killicon.client.gui.theme.BattlefieldFontRenderTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(value=GlyphRenderTypes.class,remap=false)
public abstract class BattlefieldFontMixin {
    private static boolean themed(ResourceLocation id){return id.getNamespace().equals("gd656killicon")&&(id.getPath().startsWith("scoreboard/")||id.getPath().startsWith("chat/"));}
    @Inject(method={"createForIntensityTexture","m_284520_"},remap=false,at=@At("HEAD"),cancellable=true)
    private static void intensity(ResourceLocation id,CallbackInfoReturnable<GlyphRenderTypes> callback){if(themed(id))callback.setReturnValue(BattlefieldFontRenderTypes.create(id,true));}
    @Inject(method={"createForColorTexture","m_284354_"},remap=false,at=@At("HEAD"),cancellable=true)
    private static void color(ResourceLocation id,CallbackInfoReturnable<GlyphRenderTypes> callback){if(themed(id))callback.setReturnValue(BattlefieldFontRenderTypes.create(id,false));}
}
