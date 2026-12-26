package org.mods.gd656killicon.client.gui.theme;

/** GPU source rectangle in bottom-left pixel coordinates and a bounded, aspect-correct destination. */
public final class BattlefieldPreviewCrop {
    public record Region(int x0,int y0,int x1,int y1,int width,int height) {}
    private BattlefieldPreviewCrop() {}
    public static Region region(int sourceWidth,int sourceHeight,double u,double v,float paneWidth,float paneHeight){
        if(sourceWidth<1||sourceHeight<1||paneWidth<=0||paneHeight<=0)throw new IllegalArgumentException("Positive source and pane dimensions required");
        double aspect=paneWidth/paneHeight;
        int cropW=Math.max(1,(int)Math.round(sourceWidth*.2)),cropH=Math.max(1,(int)Math.round(cropW/aspect));
        if(cropH>sourceHeight){cropH=sourceHeight;cropW=Math.max(1,(int)Math.round(cropH*aspect));}
        cropW=Math.min(sourceWidth,cropW);
        int x=Math.max(0,Math.min(sourceWidth-cropW,(int)Math.round(u*sourceWidth-cropW/2.0)));
        int y=Math.max(0,Math.min(sourceHeight-cropH,(int)Math.round(v*sourceHeight-cropH/2.0)));
        float scale=Math.min(Math.min(sourceWidth/1920f,sourceHeight/1080f),512f/Math.max(paneWidth,paneHeight));
        return new Region(x,y,x+cropW,y+cropH,Math.max(1,Math.round(paneWidth*scale)),Math.max(1,Math.round(paneHeight*scale)));
    }
    public static float follow(float value,float target,long elapsed,boolean first){return first?target:value+(target-value)*(float)(1-Math.exp(-Math.min(250,Math.max(0,elapsed))/65.0));}
}
