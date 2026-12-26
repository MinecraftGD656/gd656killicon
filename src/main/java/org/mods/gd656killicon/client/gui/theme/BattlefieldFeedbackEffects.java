package org.mods.gd656killicon.client.gui.theme;

import java.awt.image.BufferedImage;
import com.google.gson.JsonObject;
import org.mods.gd656killicon.client.gui.theme.BattlefieldTextRasterizer.Raster;

/** Local text treatment sampled from post-release BF2042 feedback; all timing comes from its event. */
public final class BattlefieldFeedbackEffects {
    public static final int REVEAL_MS=180;
    public static final String ENABLED="bf2042_electronic_feedback";
    private BattlefieldFeedbackEffects(){}
    /** A new field lets old presets receive the feature while explicit player choices survive reloads. */
    public static boolean migrate(JsonObject config){
        if(config==null||config.has(ENABLED))return false;
        config.addProperty(ENABLED,true);return true;
    }
    public static float reveal(long age){return Math.max(0,Math.min(1,(age-35f)/(REVEAL_MS-35f)));}
    public static float bandReveal(long age,int band){return Math.max(0,Math.min(1,reveal(age)*1.24f-band*.12f));}
    /** First-use separable Gaussian alpha bloom. The normal glyph metrics and core stay intact. */
    public static Raster soften(Raster source,int pixels){
        float sigma=Math.max(.9f,pixels*.14f);int radius=(int)Math.ceil(sigma*3),pad=radius+2;
        int w=source.inkWidth()+2*pad,h=source.inkHeight()+2*pad;
        float[] core=new float[w*h],horizontal=new float[w*h],weights=new float[radius*2+1];float total=0;
        for(int i=-radius;i<=radius;i++){float weight=(float)Math.exp(-i*i/(2*sigma*sigma));weights[i+radius]=weight;total+=weight;}
        for(int i=0;i<weights.length;i++)weights[i]/=total;
        for(int y=0;y<source.inkHeight();y++)for(int x=0;x<source.inkWidth();x++)core[(y+pad)*w+x+pad]=(source.image().getRGB(x+source.padding(),y+source.padding())>>>24)/255f;
        for(int y=0;y<h;y++)for(int x=0;x<w;x++){float alpha=0;for(int k=-radius;k<=radius;k++)if(x+k>=0&&x+k<w)alpha+=core[y*w+x+k]*weights[k+radius];horizontal[y*w+x]=alpha;}
        var image=new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);
        for(int y=0;y<h;y++)for(int x=0;x<w;x++){
            float halo=0;for(int k=-radius;k<=radius;k++)if(y+k>=0&&y+k<h)halo+=horizontal[(y+k)*w+x]*weights[k+radius];
            float ink=core[y*w+x];int alpha=Math.round(255*Math.min(1,ink+(1-ink)*halo*1.65f));
            image.setRGB(x,y,(alpha<<24)|0xffffff);
        }
        return new Raster(image,source.inkWidth(),source.inkHeight(),pad,source.left(),source.top(),source.advance());
    }
}
