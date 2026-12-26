package org.mods.gd656killicon.client.gui.theme;

import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/** Rasterizes the shipped fonts at their final framebuffer size, with measured ink bounds. */
public final class BattlefieldTextRasterizer {
    private static final FontRenderContext CONTEXT = new FontRenderContext(null, true, true);
    private static final Map<Font,LinkedHashMap<Integer,Boolean>> INK = new IdentityHashMap<>();
    private static final int MAX_FONTS=32,MAX_GLYPHS=2048;
    public record Raster(BufferedImage image, int inkWidth, int inkHeight, int padding, int left, int top, float advance) {}
    public record Metrics(int width,int height,int left,int top,float advance) {}
    private record Plan(List<Run> runs,Rectangle bounds,float advance) {}
    private record Run(GlyphVector glyphs, float x, float y) {}
    private BattlefieldTextRasterizer() {}

    private static Plan plan(String text, List<Font> sources, int capPixels) {
        text = text.replaceAll("\u00a7[0-9A-FK-ORa-fk-or]", "");
        List<Font> fonts = new ArrayList<>();
        List<Float> shifts = new ArrayList<>();
        for (int i = 0; i < sources.size(); i++) {
            Font base = sources.get(i).deriveFont(100f);
            String sample = i == 0 ? "H" : "国";
            var bounds = base.createGlyphVector(CONTEXT, sample).getVisualBounds();
            Font font = base.deriveFont((float)(100 * capPixels / Math.max(1, bounds.getHeight())));
            var ink = font.createGlyphVector(CONTEXT, sample).getVisualBounds();
            fonts.add(font);
            shifts.add((float)(-capPixels / 2f - ink.getCenterY()));
        }
        List<Run> runs = new ArrayList<>();
        float cursor = 0;
        Rectangle bounds = null;
        for (int start = 0; start < text.length();) {
            int face = face(sources, text.codePointAt(start));
            int end = start + Character.charCount(text.codePointAt(start));
            while (end < text.length() && face(sources, text.codePointAt(end)) == face)
                end += Character.charCount(text.codePointAt(end));
            char[] chars = text.substring(start, end).toCharArray();
            GlyphVector glyphs = fonts.get(face).layoutGlyphVector(CONTEXT, chars, 0, chars.length, Font.LAYOUT_LEFT_TO_RIGHT);
            Run run = new Run(glyphs, cursor, shifts.get(face));
            Rectangle ink = glyphs.getPixelBounds(CONTEXT, run.x(), run.y());
            if (!ink.isEmpty()) bounds = bounds == null ? ink : bounds.union(ink);
            runs.add(run);
            cursor += (float)glyphs.getGlyphPosition(glyphs.getNumGlyphs()).getX();
            start = end;
        }
        if (bounds == null) bounds = new Rectangle(0, 0, Math.max(1, (int)Math.ceil(cursor)), capPixels);
        return new Plan(runs,bounds,cursor);
    }
    public static Metrics measure(String text,List<Font> sources,int capPixels){Plan p=plan(text,sources,capPixels);return new Metrics(p.bounds.width,p.bounds.height,p.bounds.x,p.bounds.y,p.advance);}
    public static Raster rasterize(String text,List<Font> sources,int capPixels){
        Plan plan=plan(text,sources,capPixels);Rectangle bounds=plan.bounds();List<Run> runs=plan.runs();
        int pad = 2;
        BufferedImage image = new BufferedImage(Math.max(1,bounds.width)+pad*2, Math.max(1,bounds.height)+pad*2, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g.setColor(java.awt.Color.WHITE);
        for (Run run : runs) g.drawGlyphVector(run.glyphs(), run.x()+pad-bounds.x, run.y()+pad-bounds.y);
        g.dispose();
        return new Raster(image, Math.max(1,bounds.width), Math.max(1,bounds.height), pad,bounds.x,bounds.y,plan.advance());
    }
    private static int face(List<Font> fonts, int cp) {
        for (int i=0;i<fonts.size();i++) if(fonts.get(i).canDisplay(cp)&&hasInk(fonts.get(i),cp)) return i;
        return fonts.size()-1;
    }
    /** Font cmap coverage can include empty outlines; spacing and shaping controls retain their native behavior. */
    private static synchronized boolean hasInk(Font font,int cp) {
        int type=Character.getType(cp);
        if(Character.isWhitespace(cp)||Character.isSpaceChar(cp)||type==Character.FORMAT||type==Character.NON_SPACING_MARK||type==Character.COMBINING_SPACING_MARK||type==Character.ENCLOSING_MARK)return true;
        var glyphs=INK.get(font);
        if(glyphs==null){if(INK.size()>=MAX_FONTS)INK.remove(INK.keySet().iterator().next());glyphs=new LinkedHashMap<>(128,.75f,true);INK.put(font,glyphs);}
        Boolean cached=glyphs.get(cp);if(cached!=null)return cached;
        boolean visible=!font.deriveFont(100f).createGlyphVector(CONTEXT,new String(Character.toChars(cp))).getVisualBounds().isEmpty();
        glyphs.put(cp,visible);if(glyphs.size()>MAX_GLYPHS){var iterator=glyphs.keySet().iterator();iterator.next();iterator.remove();}
        return visible;
    }
    public static synchronized void clearCoverageCache(){INK.clear();}
}
