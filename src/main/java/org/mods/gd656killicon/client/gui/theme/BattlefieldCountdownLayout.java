package org.mods.gd656killicon.client.gui.theme;

import java.util.List;
import static org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.*;
import static org.mods.gd656killicon.client.gui.theme.BattlefieldPovLayout.*;
import static org.mods.gd656killicon.client.gui.theme.BattlefieldCountdownTimeline.*;

/** Opening-title compositions in 1920 x 1080 space. Reference frames: docs/r19-countdown-motion.md. */
public final class BattlefieldCountdownLayout {
    public interface Colors {
        default int background(int value) { return value; }
        default int frame(int value) { return value; }
        default int content(int value) { return value; }
    }
    public static final Colors ORIGINAL_COLORS = new Colors() {};
    private BattlefieldCountdownLayout() {}

    public static Rect bounds(Theme theme) {
        return switch (theme) {
            case BF1 -> new Rect(580, 42, 760, 160);
            case BF2042 -> new Rect(8, 58, 1904, 150);
            case BF6 -> new Rect(440, 202, 1040, 244);
        };
    }

    public static void render(BattlefieldDeploymentLayout.Canvas c, Theme theme, Frame f, List<Objective> objectives, Colors colors) {
        if (f == null || f.alpha() <= 0) return;
        switch (theme) {
            case BF1 -> bf1(c, f, colors);
            case BF2042 -> bf2042(c, f, colors);
            case BF6 -> bf6(c, f, objectives, colors);
        }
    }

    private static void bf1(BattlefieldDeploymentLayout.Canvas c, Frame f, Colors colors) {
        float intro = out(f.sessionSeconds() / .24), alpha = f.alpha();
        int ink = colors.content(tint(0xfff1f0e9, alpha));
        c.fitted(f.redeploy() ? "等待重新部署" : "准备作战", Face.LIGHT, 18,
            new Rect(740, 48, 440, 24), ink, Align.CENTER);
        number(c, f, Face.LIGHT, 34, new Rect(874, 80, 172, 46), .12, 0, 0xfff1f0e9, colors);
        c.fitted(f.message(), Face.TEXT, 18, new Rect(680, 142, 560, 30), ink, Align.CENTER);
        c.line(960-16*intro, 132, 960+16*intro, 132, 1, colors.frame(tint(0xffe2e2da, alpha * .44f * intro)));
    }

    private static void bf2042(BattlefieldDeploymentLayout.Canvas c, Frame f, Colors colors) {
        float intro = out(f.sessionSeconds() / .2), alpha = f.alpha();
        int accent = f.value() < 10 ? 0xffff653c : 0xff40f2d1;
        c.rect(8, 58, 1904, 65, colors.background(tint(0xe800080b, alpha * intro)));
        String label = f.redeploy() ? "重新部署倒计时" : "作战即将开始";
        float labelWidth = c.textWidth(label, Face.TEXT, 22), numberWidth = Math.max(30, c.textWidth(f.seconds(), Face.NUMBER, 22));
        float left = 960 - (labelWidth + 18 + numberWidth) / 2;
        c.fitted(label, Face.TEXT, 22, new Rect(left, 64, labelWidth, 31), colors.content(tint(accent, alpha)), Align.LEFT);
        number(c, f, Face.NUMBER, 22, new Rect(left + labelWidth + 18, 64, numberWidth, 31), .08, 2, accent, colors);
        // The reference has a 30-second full-width strip. Interpolation holds at the current server step.
        float seconds = Math.max(0, f.value() - (float)Math.min(.95, f.stepSeconds()));
        float width = 1904 * clamp(seconds / 30) * intro;
        if (width > 0) c.rect(960 - width / 2, 102, width, 20, colors.frame(tint(accent, alpha * .84f)));
        c.fitted(f.message(), Face.TEXT, 27, new Rect(420, 139 + (1 - intro) * 5, 1080, 48),
            colors.content(tint(0xffeaf4f0, alpha)), Align.CENTER);
    }

    private static void bf6(BattlefieldDeploymentLayout.Canvas c, Frame f, List<Objective> objectives, Colors colors) {
        if (f.zero() && f.stepSeconds() >= 1.28) return;
        float intro = out(f.sessionSeconds() / .22);
        float exit = f.zero() ? 1 - clamp((float)((f.stepSeconds() - .8) / .16)) : 1;
        float alpha = f.alpha() * exit;
        int ink = colors.content(tint(0xfff2f7f6, alpha));
        int rule = colors.frame(tint(0xffd4e6e8, alpha * .7f));
        Rect number = new Rect(912, 204, 96, 96);
        c.rect(number.x(), number.y(), number.w(), number.h(), colors.background(tint(0x225b707b, alpha)));
        corners(c, number, 1.5f, 48 * intro, rule);
        Frame digits = new Frame(f.seconds(), f.previousSeconds(), f.message(), f.value(), f.sessionSeconds(), f.stepSeconds(), alpha);
        number(c, digits, Face.HEADING, 64, new Rect(918, 207, 84, 91), .1, 4, 0xfff2f7f6, colors);
        float spread = 520 * intro * exit;
        c.line(960 - spread, 323, 960 + spread, 323, 1, colors.frame(tint(0xffd4e6e8, alpha * .45f)));
        c.rect(440, 324, 1040, 56, colors.background(tint(0x1737444e, alpha)));
        c.fitted(f.message(), Face.HEADING, 30, new Rect(454, 326, 1012, 52), ink, Align.CENTER);
        c.line(960 - spread, 381, 960 + spread, 381, 1, colors.frame(tint(0xffd4e6e8, alpha * .45f)));
        if (!f.redeploy()) {
            int count = objectives.size();
            float spacing = Math.min(48, 720f / Math.max(1, count)), left = 960 - count * spacing / 2;
            for (int i = 0; i < count; i++) {
                float x = left + i * spacing + (spacing - 29) / 2;
                c.rect(x, 409, 29, 29, colors.background(tint(0x75586b76, alpha)));
                c.fitted(objectives.get(i).code(), Face.NUMBER, 18, new Rect(x + 1, 410, 27, 27), ink, Align.CENTER);
            }
        }
        // The brief blue collapse belongs only to an explicit server-provided zero.
        if (f.zero() && f.stepSeconds() > 1.05 && f.stepSeconds() < 1.25) {
            float flash = (float)Math.sin((f.stepSeconds() - 1.05) / .2 * Math.PI);
            c.rect(number.x(), number.y(), number.w(), number.h(), colors.frame(tint(0xff7dd9fc, f.alpha() * flash * .92f)));
        }
    }

    private static void number(BattlefieldDeploymentLayout.Canvas c, Frame f, Face face, float size, Rect rect,
                               double duration, float travel, int rgb, Colors colors) {
        float phase = clamp((float)(f.stepSeconds() / duration));
        if (f.previousSeconds() != null && phase < 1) {
            c.fitted(f.previousSeconds(), face, size,
                new Rect(rect.x(), rect.y() - travel * phase, rect.w(), rect.h()),
                colors.content(tint(rgb, f.alpha() * clamp(1 - phase / .35f))), Align.CENTER);
        }
        float currentAlpha = f.previousSeconds() == null ? 1 : clamp((phase - .35f) / .65f);
        c.fitted(f.seconds(), face, size,
            new Rect(rect.x(), rect.y() + travel * (1 - out(phase)), rect.w(), rect.h()),
            colors.content(tint(rgb, f.alpha() * currentAlpha)), Align.CENTER);
    }

    private static void corners(BattlefieldDeploymentLayout.Canvas c, Rect r, float thickness, float length, int color) {
        c.line(r.x(), r.y(), r.x() + length, r.y(), thickness, color);
        c.line(r.x(), r.y(), r.x(), r.y() + length, thickness, color);
        c.line(r.x() + r.w(), r.y(), r.x() + r.w() - length, r.y(), thickness, color);
        c.line(r.x() + r.w(), r.y(), r.x() + r.w(), r.y() + length, thickness, color);
        c.line(r.x(), r.y() + r.h(), r.x() + length, r.y() + r.h(), thickness, color);
        c.line(r.x(), r.y() + r.h(), r.x(), r.y() + r.h() - length, thickness, color);
        c.line(r.x() + r.w(), r.y() + r.h(), r.x() + r.w() - length, r.y() + r.h(), thickness, color);
        c.line(r.x() + r.w(), r.y() + r.h(), r.x() + r.w(), r.y() + r.h() - length, thickness, color);
    }

    private static float out(double fraction) { float f = clamp((float)fraction); return 1 - (1 - f) * (1 - f) * (1 - f); }
    private static int tint(int argb, float alpha) { return (Math.round((argb >>> 24) * clamp(alpha)) << 24) | (argb & 0xffffff); }
}
