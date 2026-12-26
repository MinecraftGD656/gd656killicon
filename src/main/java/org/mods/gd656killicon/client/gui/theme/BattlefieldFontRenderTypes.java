package org.mods.gd656killicon.client.gui.theme;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.gui.font.GlyphRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
/** Linear atlas sampling preserves the TTF oversample coverage at fractional GUI scales. */
public final class BattlefieldFontRenderTypes extends RenderType {
    private BattlefieldFontRenderTypes(){super("battlefield_font",DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP,VertexFormat.Mode.QUADS,256,false,true,()->{},()->{});}
    public static GlyphRenderTypes create(ResourceLocation texture,boolean intensity){return new GlyphRenderTypes(type(texture,intensity,false,false),type(texture,intensity,true,false),type(texture,intensity,false,true));}
    private static RenderType type(ResourceLocation texture,boolean intensity,boolean through,boolean offset){
        var builder=CompositeState.builder().setShaderState(intensity?(through?RENDERTYPE_TEXT_INTENSITY_SEE_THROUGH_SHADER:RENDERTYPE_TEXT_INTENSITY_SHADER):(through?RENDERTYPE_TEXT_SEE_THROUGH_SHADER:RENDERTYPE_TEXT_SHADER))
            .setTextureState(new TextureStateShard(texture,true,false)).setTransparencyState(TRANSLUCENT_TRANSPARENCY).setLightmapState(LIGHTMAP).setDepthTestState(through?NO_DEPTH_TEST:LEQUAL_DEPTH_TEST).setWriteMaskState(through?COLOR_WRITE:COLOR_DEPTH_WRITE);
        if(offset)builder.setLayeringState(POLYGON_OFFSET_LAYERING);
        return create("battlefield_ttf_linear",DefaultVertexFormat.POSITION_COLOR_TEX_LIGHTMAP,VertexFormat.Mode.QUADS,256,false,true,builder.createCompositeState(false));
    }
}
