package org.mods.gd656killicon.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.mods.gd656killicon.client.downed.DownedHighlight;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value=Minecraft.class,remap=false)
public abstract class BattlefieldObservedKillerMixin {
    @Inject(method={"shouldEntityAppearGlowing","m_91314_"},at=@At("HEAD"),cancellable=true,remap=false)
    private void bf656$observedKiller(Entity entity,CallbackInfoReturnable<Boolean> result) {
        if(DownedHighlight.matches(entity))result.setReturnValue(true);
    }
}
