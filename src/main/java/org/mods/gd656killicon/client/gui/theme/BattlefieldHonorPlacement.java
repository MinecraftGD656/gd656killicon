package org.mods.gd656killicon.client.gui.theme;

import com.google.gson.JsonObject;

/** One-time relocation of the old BF1 ribbon default; explicit player coordinates remain authoritative. */
public final class BattlefieldHonorPlacement {
    public static final String REVISION_KEY="_bf1_ribbon_layout";
    public static final int DEFAULT_Y_OFFSET=-178;
    private BattlefieldHonorPlacement() {}
    public static boolean migrate(String presetId,JsonObject honor){
        if(!"00043".equals(presetId)||honor==null||honor.has(REVISION_KEY)&&honor.get(REVISION_KEY).getAsInt()>=2)return false;
        if(honor.has("screen_anchor")&&honor.has("x_offset")&&honor.has("y_offset")
            &&"top_center".equals(honor.get("screen_anchor").getAsString())
            &&honor.get("x_offset").getAsInt()==0&&(honor.get("y_offset").getAsInt()==-190||honor.get("y_offset").getAsInt()==-110))
            honor.addProperty("y_offset",DEFAULT_Y_OFFSET);
        honor.addProperty(REVISION_KEY,2);
        return true;
    }
}
