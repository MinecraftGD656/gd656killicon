package org.mods.gd656killicon.mixin.client;

import net.minecraft.world.entity.Entity;
import org.mods.gd656killicon.client.downed.DownedHighlight;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value=Entity.class,remap=false)
public abstract class BattlefieldObservedKillerColorMixin {
    @Inject(method={"getTeamColor","m_19876_"},at=@At("HEAD"),cancellable=true,remap=false)
    private void bf656$observedColor(CallbackInfoReturnable<Integer> result) {
        if(DownedHighlight.matches((Entity)(Object)this))result.setReturnValue(DownedHighlight.color());
    }
}
