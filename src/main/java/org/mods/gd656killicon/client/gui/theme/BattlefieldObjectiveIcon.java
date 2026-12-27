/*
 * Restored from the author's 261107 artifact with CFR 0.152.
 */
package org.mods.gd656killicon.client.gui.theme;

import org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout;
import org.mods.gd656killicon.client.gui.theme.BattlefieldDeploymentLayout;
import org.mods.gd656killicon.client.gui.theme.BattlefieldPovLayout;
import org.mods.gd656killicon.client.gui.theme.BattlefieldProgressOutline;

public final class BattlefieldObjectiveIcon {
    public static final int PLATE = 0x59000000;
    public static final int TRACK = 1427117080;
    private static final float BORDER = 1.5f;
    private static final float DIM = 0.55f;

    private BattlefieldObjectiveIcon() {
    }

    public static Shape shape(boolean full, boolean friendly, boolean neutral) {
        if (!full || neutral) {
            return Shape.SQUARE;
        }
        return friendly ? Shape.CIRCLE : Shape.DIAMOND;
    }

    public static void render(BattlefieldPovLayout.Canvas c, Shape shape, float cx, float cy, float size, String code, float control, int color, float alpha) {
        float half = size / 2.0f;
        int plate = BattlefieldObjectiveIcon.withAlpha(0x59000000, alpha);
        int border = BattlefieldObjectiveIcon.withAlpha(color, alpha);
        int track = BattlefieldObjectiveIcon.withAlpha(BattlefieldObjectiveIcon.dim(color), alpha);
        switch (shape) {
            case CIRCLE: {
                BattlefieldObjectiveIcon.plateScanline(c, cx, cy, size, half, true, plate);
                BattlefieldProgressOutline.circle(c, cx, cy, half, control, track, border, 1.5f);
                break;
            }
            case DIAMOND: {
                BattlefieldObjectiveIcon.plateScanline(c, cx, cy, size, half, false, plate);
                BattlefieldProgressOutline.diamond(c, cx, cy, half, control, track, border, 1.5f);
                break;
            }
            case SQUARE: {
                c.rect(cx - half, cy - half, size, size, plate);
                BattlefieldProgressOutline.square(c, cx - half, cy - half, size, size, control, track, border, 1.5f);
            }
        }
        BattlefieldObjectiveIcon.label(c, code, cx, cy, size, border);
    }

    public static void bar(BattlefieldPovLayout.Canvas c, float x, float y, float w, float h, String code, float control, int color, float alpha) {
        int plate = BattlefieldObjectiveIcon.withAlpha(0x59000000, alpha);
        int border = BattlefieldObjectiveIcon.withAlpha(color, alpha);
        int track = BattlefieldObjectiveIcon.withAlpha(BattlefieldObjectiveIcon.dim(color), alpha);
        c.rect(x, y, w, h, plate);
        BattlefieldProgressOutline.square(c, x, y, w, h, control, track, border, 1.5f, 1);
        float cx = x + w / 2.0f;
        float cy = y + h / 2.0f;
        if (code == null || code.isBlank()) {
            return;
        }
        if (c instanceof BattlefieldDeploymentLayout.Canvas) {
            BattlefieldDeploymentLayout.Canvas skin = (BattlefieldDeploymentLayout.Canvas)c;
            skin.fitted(code, BattlefieldScoreboardLayout.Face.TEXT, Math.min(h * 0.6f, w / (float)Math.max(1, code.length()) * 1.2f), new BattlefieldPovLayout.Rect(x + 1.0f, y, w - 2.0f, h), border, BattlefieldScoreboardLayout.Align.CENTER);
        } else {
            c.text(code, BattlefieldScoreboardLayout.Face.TEXT, Math.min(h * 0.6f, 15.0f), cx, cy - Math.min(h * 0.6f, 15.0f) / 2.0f, border, BattlefieldScoreboardLayout.Align.CENTER);
        }
    }

    private static void plateScanline(BattlefieldPovLayout.Canvas c, float cx, float cy, float size, float half, boolean circle, int plate) {
        int rows = Math.max(1, (int)Math.ceil(size));
        for (int i = 0; i < rows; ++i) {
            float span;
            float top = -half + (float)i;
            float middle = top + 0.5f;
            span = circle ? (float)Math.sqrt(Math.max(0.0f, half * half - middle * middle)) : half - Math.abs(middle);
            if (span <= 0.25f) continue;
            c.rect(cx - span, cy + top, span * 2.0f, 1.0f, plate);
        }
    }

    private static void label(BattlefieldPovLayout.Canvas c, String code, float cx, float cy, float size, int color) {
        if (code == null || code.isBlank()) {
            return;
        }
        float textSize = size * 0.42f;
        if (c instanceof BattlefieldDeploymentLayout.Canvas) {
            BattlefieldDeploymentLayout.Canvas skin = (BattlefieldDeploymentLayout.Canvas)c;
            skin.fitted(code, BattlefieldScoreboardLayout.Face.TEXT, textSize, new BattlefieldPovLayout.Rect(cx - size / 2.0f, cy - size / 2.0f, size, size), color, BattlefieldScoreboardLayout.Align.CENTER);
        } else {
            c.text(code, BattlefieldScoreboardLayout.Face.TEXT, textSize, cx, cy - textSize / 2.0f, color, BattlefieldScoreboardLayout.Align.CENTER);
        }
    }

    private static int withAlpha(int color, float alpha) {
        float clamped = alpha >= 1.0f ? 1.0f : Math.max(0.0f, alpha);
        return Math.round((float)(color >>> 24) * clamped) << 24 | color & 0xFFFFFF;
    }

    /** 进度槽色：与进度色同色系的暗版，整条进度都带当前渐变颜色，不再用固定灰。 */
    private static int dim(int color) {
        int red = Math.round((float)(color >> 16 & 0xFF) * 0.45f);
        int green = Math.round((float)(color >> 8 & 0xFF) * 0.45f);
        int blue = Math.round((float)(color & 0xFF) * 0.45f);
        return 0xFF000000 | red << 16 | green << 8 | blue;
    }

    public static enum Shape {
        CIRCLE,
        SQUARE,
        DIAMOND;

    }
}


