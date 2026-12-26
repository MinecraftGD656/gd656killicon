package org.mods.gd656killicon.mixin.client;

import org.mods.gd656killicon.client.gui.theme.compat.XaeroLayoutAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xaero.common.minimap.waypoints.Waypoint;
import xaero.hud.minimap.waypoint.render.WaypointMapRenderContext;

@Pseudo
@Mixin(targets="xaero.hud.minimap.waypoint.render.WaypointMapRenderReader",remap=false)
public abstract class XaeroObjectiveMapMixin {
    @Inject(method="isHidden(Lxaero/common/minimap/waypoints/Waypoint;Lxaero/hud/minimap/waypoint/render/WaypointMapRenderContext;)Z",at=@At("HEAD"),cancellable=true,remap=false)
    private void objectiveOwner(Waypoint waypoint,WaypointMapRenderContext context,CallbackInfoReturnable<Boolean> result){
        if(XaeroLayoutAccess.ownsObjective(waypoint))result.setReturnValue(true);
    }
}
