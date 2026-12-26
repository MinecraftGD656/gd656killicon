/*
 * Restored from the author's 261107 artifact with CFR 0.152.
 */
package org.mods.gd656killicon.client.gui.theme;

import java.util.ArrayList;
import org.mods.gd656killicon.client.gui.theme.BattlefieldPovLayout;

public final class BattlefieldProgressOutline {
    private static final float STEP_PX = 3.0f;

    private BattlefieldProgressOutline() {
    }

    public static void circle(BattlefieldPovLayout.Canvas c, float cx, float cy, float radius, float control, int track, int fill, float stroke) {
        BattlefieldProgressOutline.circle(c, cx, cy, radius, control, track, fill, stroke, 1);
    }

    public static void circle(BattlefieldPovLayout.Canvas c, float cx, float cy, float radius, float control, int track, int fill, float stroke, int laps) {
        int n = Math.max(16, Math.round((float)(Math.PI * 2 * (double)radius) / 3.0f));
        float[] xs = new float[n + 1];
        float[] ys = new float[n + 1];
        for (int i = 0; i <= n; ++i) {
            double a = -1.5707963267948966 + (double)(i * 2) * Math.PI / (double)n;
            xs[i] = cx + (float)Math.cos(a) * radius;
            ys[i] = cy + (float)Math.sin(a) * radius;
        }
        BattlefieldProgressOutline.draw(c, xs, ys, control, track, fill, stroke, laps);
    }

    public static void polygon(BattlefieldPovLayout.Canvas c, float[] px, float[] py, float control, int track, int fill, float stroke) {
        BattlefieldProgressOutline.polygon(c, px, py, control, track, fill, stroke, 1);
    }

    public static void polygon(BattlefieldPovLayout.Canvas c, float[] px, float[] py, float control, int track, int fill, float stroke, int laps) {
        int count = px.length;
        if (count < 3) {
            return;
        }
        ArrayList<Float> xs = new ArrayList<Float>();
        ArrayList<Float> ys = new ArrayList<Float>();
        for (int i = 0; i < count; ++i) {
            int j = (i + 1) % count;
            float dx = px[j] - px[i];
            float dy = py[j] - py[i];
            float length = (float)Math.sqrt(dx * dx + dy * dy);
            int parts = Math.max(1, Math.round(length / 3.0f));
            for (int k = 0; k < parts; ++k) {
                float t = (float)k / (float)parts;
                xs.add(Float.valueOf(px[i] + dx * t));
                ys.add(Float.valueOf(py[i] + dy * t));
            }
        }
        xs.add(Float.valueOf(px[0]));
        ys.add(Float.valueOf(py[0]));
        float[] ax = new float[xs.size()];
        float[] ay = new float[ys.size()];
        for (int i = 0; i < ax.length; ++i) {
            ax[i] = ((Float)xs.get(i)).floatValue();
            ay[i] = ((Float)ys.get(i)).floatValue();
        }
        BattlefieldProgressOutline.draw(c, ax, ay, control, track, fill, stroke, laps);
    }

    public static void square(BattlefieldPovLayout.Canvas c, float x, float y, float w, float h, float control, int track, int fill, float stroke) {
        BattlefieldProgressOutline.square(c, x, y, w, h, control, track, fill, stroke, 1);
    }

    public static void square(BattlefieldPovLayout.Canvas c, float x, float y, float w, float h, float control, int track, int fill, float stroke, int laps) {
        BattlefieldProgressOutline.polygon(c, new float[]{x, x + w, x + w, x}, new float[]{y, y, y + h, y + h}, control, track, fill, stroke, laps);
    }

    public static void diamond(BattlefieldPovLayout.Canvas c, float cx, float cy, float radius, float control, int track, int fill, float stroke) {
        BattlefieldProgressOutline.diamond(c, cx, cy, radius, control, track, fill, stroke, 1);
    }

    public static void diamond(BattlefieldPovLayout.Canvas c, float cx, float cy, float radius, float control, int track, int fill, float stroke, int laps) {
        BattlefieldProgressOutline.polygon(c, new float[]{cx, cx + radius, cx, cx - radius}, new float[]{cy - radius, cy, cy + radius, cy}, control, track, fill, stroke, laps);
    }

    private static void draw(BattlefieldPovLayout.Canvas c, float[] xs, float[] ys, float control, int track, int fill, float stroke, int laps) {
        float amount;
        int segments = xs.length - 1;
        if (segments <= 0) {
            return;
        }
        for (int i = 0; i < segments; ++i) {
            c.line(xs[i], ys[i], xs[i + 1], ys[i + 1], stroke, track);
        }
        int turns = Math.max(1, laps);
        float total = Math.max(0.0f, Math.min((float)turns, Math.max(0.0f, Math.min(1.0f, control)) * (float)turns));
        int dim = BattlefieldProgressOutline.dim(fill);
        for (int lap = 0; lap < turns && !((amount = Math.max(0.0f, Math.min(1.0f, total - (float)lap))) <= 0.0f); ++lap) {
            BattlefieldProgressOutline.drawPortion(c, xs, ys, amount, lap == 0 && turns > 1 ? dim : fill, stroke);
        }
    }

    private static void drawPortion(BattlefieldPovLayout.Canvas c, float[] xs, float[] ys, float amount, int color, float stroke) {
        int segments = xs.length - 1;
        float total = (float)segments * amount;
        int whole = (int)Math.floor(total);
        for (int i = 0; i < whole; ++i) {
            c.line(xs[i], ys[i], xs[i + 1], ys[i + 1], stroke, color);
        }
        float partial = total - (float)whole;
        if (partial > 0.002f && whole < segments) {
            float x = xs[whole] + (xs[whole + 1] - xs[whole]) * partial;
            float y = ys[whole] + (ys[whole + 1] - ys[whole]) * partial;
            c.line(xs[whole], ys[whole], x, y, stroke, color);
        }
    }

    private static int dim(int color) {
        int r = Math.round((float)(color >> 16 & 0xFF) * 0.55f);
        int g = Math.round((float)(color >> 8 & 0xFF) * 0.55f);
        int b = Math.round((float)(color & 0xFF) * 0.55f);
        return color & 0xFF000000 | r << 16 | g << 8 | b;
    }
}


