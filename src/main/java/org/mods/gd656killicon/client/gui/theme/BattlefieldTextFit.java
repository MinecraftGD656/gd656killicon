package org.mods.gd656killicon.client.gui.theme;

/** Shared screen/preview fitting, including complete Unicode code points and visible ellipsis. */
public final class BattlefieldTextFit {
    @FunctionalInterface public interface Measure {float width(String value,float size);}
    public record Fit(String value,float size) {}
    private BattlefieldTextFit() {}
    public static Fit fit(String value,float size,float width,Measure measure){
        if(value==null||value.isBlank())value="—";
        float natural=measure.width(value,size),actual=natural>width?Math.max(size*.72f,size*width/natural):size;
        if(measure.width(value,actual)>width){
            int low=0,high=value.codePointCount(0,value.length());
            while(low<high){int middle=(low+high+1)/2;String prefix=value.substring(0,value.offsetByCodePoints(0,middle))+"…";if(measure.width(prefix,actual)<=width)low=middle;else high=middle-1;}
            value=value.substring(0,value.offsetByCodePoints(0,low))+"…";
        }
        return new Fit(value,actual);
    }
}
