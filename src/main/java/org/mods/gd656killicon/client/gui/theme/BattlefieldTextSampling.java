package org.mods.gd656killicon.client.gui.theme;

/** A raster's sampling resolution and its intended cap height are independent. */
public final class BattlefieldTextSampling {
    public record Sample(int pixels,float rasterUnits) {}
    private BattlefieldTextSampling() {}
    public static Sample precise(float capHeight,float physicalDensity){
        int pixels=Math.max(8,Math.round(capHeight*physicalDensity*2));
        return new Sample(pixels,pixels/Math.max(.01f,capHeight));
    }
}
