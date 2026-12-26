package org.mods.gd656killicon.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.mods.gd656killicon.client.downed.DownedScreenRequest;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value=Minecraft.class,remap=false)
public abstract class BattlefieldDownedScreenMixin {
    @ModifyVariable(method={"setScreen","m_91152_"},at=@At("HEAD"),argsOnly=true,remap=false)
    private Screen gd656$explicitDownedClose(Screen requested){return DownedScreenRequest.resolve(requested);}
}
