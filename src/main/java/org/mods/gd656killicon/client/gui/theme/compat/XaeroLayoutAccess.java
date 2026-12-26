package org.mods.gd656killicon.client.gui.theme.compat;

import xaero.common.HudMod;
import xaero.hud.minimap.common.config.info.config.InfoDisplayManagerConfigData;
import xaero.hud.minimap.common.config.info.config.InfoDisplayConfigData;
import java.util.HashMap;
import xaero.hud.minimap.BuiltInHudModules;
import xaero.hud.minimap.common.config.option.MinimapProfiledConfigOptions;
import xaero.hud.module.ModuleTransform;
import xaero.lib.common.config.profile.ConfigProfile;
import xaero.hud.gui.util.GuiUtils;
import xaero.hud.minimap.config.util.MinimapConfigClientUtils;
import xaero.common.minimap.waypoints.Waypoint;
import net.minecraft.resources.ResourceLocation;
import org.mods.gd656killicon.client.gui.theme.BattlefieldPovOverlay;

/** Compile-only adapter for the shipped xaerominimap-0.0.3.jar public module/config API. */
public final class XaeroLayoutAccess implements AutoCloseable {
    public record Bounds(float x, float y, float width, float height) {}
    private static final ResourceLocation OBJECTIVES=ResourceLocation.fromNamespaceAndPath("gd656conquest","objectives");
    private final ConfigProfile profile;
    private final Integer oldSize, oldScale, oldShape, oldFrame, oldCompass,oldOpacity,oldArrowOpacity,oldWaypointOpacity;
    private final int baseOpacity,baseArrowOpacity,baseWaypointOpacity;
    private final ModuleTransform originalTransform;
    private final InfoDisplayManagerConfigData oldInfo;

    public XaeroLayoutAccess() {
        profile = HudMod.INSTANCE.getHudConfigs().getClientConfigManager().getCurrentProfile();
        oldSize = profile.get(MinimapProfiledConfigOptions.SIZE);
        oldScale = profile.get(MinimapProfiledConfigOptions.UI_SCALE);
        oldShape = profile.get(MinimapProfiledConfigOptions.SHAPE);
        oldFrame = profile.get(MinimapProfiledConfigOptions.FRAME);
        oldCompass=profile.get(MinimapProfiledConfigOptions.COMPASS_LOCATION);
        oldOpacity=profile.get(MinimapProfiledConfigOptions.OPACITY);
        oldArrowOpacity=profile.get(MinimapProfiledConfigOptions.ARROW_OPACITY);
        oldWaypointOpacity=profile.get(MinimapProfiledConfigOptions.WAYPOINT_OPACITY_ON_MINIMAP);
        var manager=HudMod.INSTANCE.getHudConfigs().getClientConfigManager();
        baseOpacity=manager.getEffective(MinimapProfiledConfigOptions.OPACITY);
        baseArrowOpacity=manager.getEffective(MinimapProfiledConfigOptions.ARROW_OPACITY);
        baseWaypointOpacity=manager.getEffective(MinimapProfiledConfigOptions.WAYPOINT_OPACITY_ON_MINIMAP);
        oldInfo=profile.get(MinimapProfiledConfigOptions.INFO_DISPLAY_CONFIG);
        originalTransform = BuiltInHudModules.MINIMAP.getConfirmedTransform().copy();
    }

    /** contentSize is 55..250 GUI px. The module footprint adds 9 px on each side. */
    public void apply(int contentSize, boolean round, int left, int bottom) {
        apply(contentSize,round,left,bottom,1,1);
    }
    public void apply(int contentSize, boolean round, int left, int bottom,float terrainOpacity,float contentOpacity) {
        if (contentSize < 55 || contentSize > 250) throw new IllegalArgumentException("Xaero size must be 55..250");
        profile.set(MinimapProfiledConfigOptions.SIZE, contentSize);
        profile.set(MinimapProfiledConfigOptions.UI_SCALE, 11); // follows Minecraft GUI scale
        profile.set(MinimapProfiledConfigOptions.SHAPE, round ? 1 : 0);
        profile.set(MinimapProfiledConfigOptions.COMPASS_LOCATION,0);
        profile.set(MinimapProfiledConfigOptions.FRAME, 3); // custom skin draws the outside frame
        profile.set(MinimapProfiledConfigOptions.OPACITY,Math.round(baseOpacity*terrainOpacity));
        profile.set(MinimapProfiledConfigOptions.ARROW_OPACITY,Math.round(baseArrowOpacity*contentOpacity));
        profile.set(MinimapProfiledConfigOptions.WAYPOINT_OPACITY_ON_MINIMAP,Math.round(baseWaypointOpacity*contentOpacity));
        var info=new HashMap<String,InfoDisplayConfigData>();
        for(String id:oldInfo.copyOrder()){var setting=oldInfo.get(id);if(setting!=null)info.put(id,setting);}
        info.put("coords",new InfoDisplayConfigData(null,null,"false"));
        profile.set(MinimapProfiledConfigOptions.INFO_DISPLAY_CONFIG,new InfoDisplayManagerConfigData(oldInfo.copyOrder(),info));
        ModuleTransform transform = new ModuleTransform();
        transform.x = left;
        transform.y = bottom;
        transform.fromBottom = true;
        transform.fromOldSystem = false;
        BuiltInHudModules.MINIMAP.setTransform(transform);
    }

    /** Terrain content, excluding Xaero's nine-unit margin; mirrors its integer pixel placement. */
    public Bounds actualBounds(double guiScale) {
        var module = BuiltInHudModules.MINIMAP;
        var session = module.getCurrentSession();
        if (session == null) return null;
        var pushed = module.getPushState();
        float factor=GuiUtils.getMinimapScale(HudMod.INSTANCE.getHudConfigs().getClientConfigManager())/(float)guiScale;
        float size=session.getProcessor().getMinimapSize()/2f*factor;
        return new Bounds(((int)(pushed.x/factor)+9)*factor,((int)(pushed.y/factor)+9)*factor,size,size);
    }

    public double pixelsPerBlock(double guiScale){
        var session=BuiltInHudModules.MINIMAP.getCurrentSession();
        return session==null?0:session.getProcessor().getMinimapZoom()*GuiUtils.getMinimapScale(HudMod.INSTANCE.getHudConfigs().getClientConfigManager())/guiScale/2;
    }
    public boolean sameDimension(net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension){
        var session=BuiltInHudModules.MINIMAP.getCurrentSession();
        return session!=null&&dimension.equals(session.getProcessor().getLastMapDimension());
    }
    public boolean northLocked(){
        var config=HudMod.INSTANCE.getHudConfigs().getClientConfigManager();var session=BuiltInHudModules.MINIMAP.getCurrentSession();
        return session!=null&&MinimapConfigClientUtils.getEffectiveNorthLocked(session.getProcessor().getMinimapSize()/2,config.getEffective(MinimapProfiledConfigOptions.SHAPE));
    }
    public static boolean ownsObjective(Waypoint waypoint){return OBJECTIVES.equals(waypoint.getThirdPartyOrigin())&&BattlefieldPovOverlay.ownsObjectives();}
    public boolean visible(){return HudMod.INSTANCE.getHudConfigs().getClientConfigManager().getEffective(MinimapProfiledConfigOptions.DISPLAY_MINIMAP);}
    @Override public void close() {
        profile.set(MinimapProfiledConfigOptions.SIZE, oldSize);
        profile.set(MinimapProfiledConfigOptions.UI_SCALE, oldScale);
        profile.set(MinimapProfiledConfigOptions.SHAPE, oldShape);
        profile.set(MinimapProfiledConfigOptions.FRAME, oldFrame);
        profile.set(MinimapProfiledConfigOptions.COMPASS_LOCATION,oldCompass);
        profile.set(MinimapProfiledConfigOptions.OPACITY,oldOpacity);
        profile.set(MinimapProfiledConfigOptions.ARROW_OPACITY,oldArrowOpacity);
        profile.set(MinimapProfiledConfigOptions.WAYPOINT_OPACITY_ON_MINIMAP,oldWaypointOpacity);
        profile.set(MinimapProfiledConfigOptions.INFO_DISPLAY_CONFIG,oldInfo);
        BuiltInHudModules.MINIMAP.setTransform(originalTransform);
    }
}
