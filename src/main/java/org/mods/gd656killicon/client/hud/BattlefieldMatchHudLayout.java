/*
 * Restored from the author's 261107 artifact with CFR 0.152.
 */
package org.mods.gd656killicon.client.hud;

import org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout;
import org.mods.gd656killicon.client.gui.theme.BattlefieldDeploymentLayout;
import org.mods.gd656killicon.client.gui.theme.BattlefieldObjectiveIcon;
import org.mods.gd656killicon.client.gui.theme.BattlefieldPovLayout;

public final class BattlefieldMatchHudLayout {
    private static final float[] CIRCLE_X = new float[25];
    private static final float[] CIRCLE_Y = new float[25];

    private BattlefieldMatchHudLayout() {
    }

    public static BattlefieldPovLayout.Rect bounds(BattlefieldScoreboardLayout.Theme theme) {
        return switch (theme) {
            default -> throw new IncompatibleClassChangeError();
            case BF1 -> new BattlefieldPovLayout.Rect(760.0f, 16.0f, 408.0f, 54.0f);
            case BF6 -> new BattlefieldPovLayout.Rect(675.0f, 53.0f, 568.0f, 81.0f);
            case BF2042 -> new BattlefieldPovLayout.Rect(45.0f, 746.0f, 221.0f, 322.0f);
        };
    }

    public static void render(BattlefieldPovLayout.Canvas c, BattlefieldScoreboardLayout.Theme theme, BattlefieldScoreboardLayout.Match match, boolean deploying) {
        if (theme == BattlefieldScoreboardLayout.Theme.BF1) {
            BattlefieldMatchHudLayout.bf1(c, match);
        } else if (theme == BattlefieldScoreboardLayout.Theme.BF6) {
            BattlefieldMatchHudLayout.bf6(c, match);
        } else {
            BattlefieldMatchHudLayout.bf2042(c, match, deploying);
        }
    }

    private static String time(BattlefieldScoreboardLayout.Match m) {
        return m.time().replace("\u5269\u4f59 ", "").replace("\u5df2\u7528 ", "");
    }

    private static void bf1(BattlefieldPovLayout.Canvas c, BattlefieldScoreboardLayout.Match m) {
        int white = -1578783;
        int blue = -11370834;
        int red = -5679530;
        c.panel(762.0f, 17.0f, 163.0f, 21.0f, -786419641);
        c.panel(1003.0f, 17.0f, 164.0f, 21.0f, -784653784);
        float left = m.leftGauge().fraction();
        float right = m.rightGauge().fraction();
        if (left >= 0.0f) {
            c.rect(925.0f - 163.0f * left, 17.0f, 163.0f * left, 21.0f, -1252884818);
        }
        if (right >= 0.0f) {
            c.rect(1003.0f, 17.0f, 164.0f * right, 21.0f, -1247193514);
        }
        c.text(m.leftTickets(), BattlefieldScoreboardLayout.Face.TEXT, 16.0f, 917.0f, 20.0f, white, BattlefieldScoreboardLayout.Align.RIGHT);
        c.text(BattlefieldMatchHudLayout.time(m), BattlefieldScoreboardLayout.Face.TEXT, 16.0f, 964.0f, 20.0f, white, BattlefieldScoreboardLayout.Align.CENTER);
        c.text(m.rightTickets(), BattlefieldScoreboardLayout.Face.TEXT, 16.0f, 1011.0f, 20.0f, white, BattlefieldScoreboardLayout.Align.LEFT);
        BattlefieldMatchHudLayout.row(c, BattlefieldScoreboardLayout.Theme.BF1, m, 964.0f, 55.0f, 31.5f, 11.5f);
    }

    private static void bf6(BattlefieldPovLayout.Canvas c, BattlefieldScoreboardLayout.Match m) {
        int blue = -9310980;
        int red = -29320;
        int track = 0x4D000000;
        c.panel(675.0f, 54.0f, 84.0f, 34.0f, -1122817228);
        c.panel(1159.0f, 54.0f, 84.0f, 34.0f, -1120396010);
        c.stroke(new BattlefieldPovLayout.Rect(675.0f, 54.0f, 84.0f, 34.0f), blue, 1.5f);
        c.stroke(new BattlefieldPovLayout.Rect(1159.0f, 54.0f, 84.0f, 34.0f), red, 1.5f);
        if (c instanceof BattlefieldDeploymentLayout.Canvas) {
            BattlefieldDeploymentLayout.Canvas skin = (BattlefieldDeploymentLayout.Canvas)c;
            skin.fitted(m.leftTickets(), BattlefieldScoreboardLayout.Face.TEXT, 20.0f, new BattlefieldPovLayout.Rect(678.0f, 54.0f, 78.0f, 34.0f), blue, BattlefieldScoreboardLayout.Align.CENTER);
            skin.fitted(m.rightTickets(), BattlefieldScoreboardLayout.Face.TEXT, 20.0f, new BattlefieldPovLayout.Rect(1162.0f, 54.0f, 78.0f, 34.0f), red, BattlefieldScoreboardLayout.Align.CENTER);
        } else {
            c.text(m.leftTickets(), BattlefieldScoreboardLayout.Face.TEXT, 20.0f, 717.0f, 59.0f, blue, BattlefieldScoreboardLayout.Align.CENTER);
            c.text(m.rightTickets(), BattlefieldScoreboardLayout.Face.TEXT, 20.0f, 1201.0f, 59.0f, red, BattlefieldScoreboardLayout.Align.CENTER);
        }
        BattlefieldMatchHudLayout.gauge(c, m.leftGauge(), 768.0f, 65.0f, 188.0f, 12.0f, blue, false, track);
        BattlefieldMatchHudLayout.gauge(c, m.rightGauge(), 964.0f, 65.0f, 188.0f, 12.0f, red, true, track);
        BattlefieldMatchHudLayout.row(c, BattlefieldScoreboardLayout.Theme.BF6, m, 960.0f, 113.0f, 44.0f, 16.5f);
    }

    private static void bf2042(BattlefieldPovLayout.Canvas c, BattlefieldScoreboardLayout.Match m, boolean deploying) {
        BattlefieldPovLayout.Rect r = deploying ? new BattlefieldPovLayout.Rect(40.0f, 165.0f, 285.0f, 0.0f) : BattlefieldPovLayout.map(BattlefieldScoreboardLayout.Theme.BF2042);
        float y = r.y() - (float)(deploying ? 44 : 63);
        int a = BattlefieldPovLayout.ally(BattlefieldScoreboardLayout.Theme.BF2042);
        int b = BattlefieldPovLayout.enemy(BattlefieldScoreboardLayout.Theme.BF2042);
        c.text(m.leftTickets(), BattlefieldScoreboardLayout.Face.NUMBER, 26.0f, r.x(), y, a, BattlefieldScoreboardLayout.Align.LEFT);
        c.text(m.rightTickets(), BattlefieldScoreboardLayout.Face.NUMBER, 26.0f, r.x() + r.w(), y, b, BattlefieldScoreboardLayout.Align.RIGHT);
        c.text(BattlefieldMatchHudLayout.time(m), BattlefieldScoreboardLayout.Face.TEXT, 13.0f, r.x() + r.w() / 2.0f, y + 6.0f, BattlefieldPovLayout.ink(BattlefieldScoreboardLayout.Theme.BF2042), BattlefieldScoreboardLayout.Align.CENTER);
        BattlefieldMatchHudLayout.gauge(c, m.leftGauge(), r.x(), y + 33.0f, r.w() / 2.0f - 3.0f, 5.0f, a, false);
        BattlefieldMatchHudLayout.gauge(c, m.rightGauge(), r.x() + r.w() / 2.0f + 3.0f, y + 33.0f, r.w() / 2.0f - 3.0f, 5.0f, b, true);
        int count = m.objectives().size();
        float cell = count == 0 ? 0.0f : r.w() / (float)count;
        for (int i = 0; i < count; ++i) {
            BattlefieldScoreboardLayout.Objective o = m.objectives().get(i);
            float cx = r.x() + (float)i * cell;
            float cy = r.y() + r.h() + 5.0f;
            float cw = Math.max(1.0f, cell - 2.0f);
            float ch = 28.0f;
            float amount = Math.max(0.0f, Math.min(1.0f, o.fraction()));
            BattlefieldObjectiveIcon.bar(c, cx, cy, cw, ch, o.code(), amount, BattlefieldMatchHudLayout.pushColor(o, m, BattlefieldScoreboardLayout.Theme.BF2042), 1.0f);
            if (!o.bothPresent()) continue;
            c.line(r.x() + (float)i * cell, r.y() + r.h() + 34.0f, r.x() + (float)(i + 1) * cell - 2.0f, r.y() + r.h() + 34.0f, 1.0f, -10902);
        }
    }

    private static void gauge(BattlefieldPovLayout.Canvas c, BattlefieldScoreboardLayout.Gauge gauge, float x, float y, float w, float h, int color, boolean reverse) {
        BattlefieldMatchHudLayout.gauge(c, gauge, x, y, w, h, color, reverse, -1821476219);
    }

    private static void gauge(BattlefieldPovLayout.Canvas c, BattlefieldScoreboardLayout.Gauge gauge, float x, float y, float w, float h, int color, boolean reverse, int track) {
        c.panel(x, y, w, h, track);
        float fraction = gauge.fraction();
        if (fraction < 0.0f) {
            return;
        }
        c.rect(reverse ? x + w * (1.0f - fraction) : x, y, w * fraction, h, color);
    }

    private static void row(BattlefieldPovLayout.Canvas c, BattlefieldScoreboardLayout.Theme theme, BattlefieldScoreboardLayout.Match match, float center, float y, float spacing, float radius) {
        int count = match.objectives().size();
        float pitch = Math.min(spacing, 400.0f / (float)Math.max(1, count));
        for (int i = 0; i < count; ++i) {
            BattlefieldMatchHudLayout.badge(c, theme, match.objectives().get(i), match, center + ((float)i - (float)(count - 1) / 2.0f) * pitch, y, radius);
        }
    }

    public static int color(BattlefieldScoreboardLayout.Objective o, BattlefieldScoreboardLayout.Match m, BattlefieldScoreboardLayout.Theme theme) {
        BattlefieldScoreboardLayout.Camp self;
        BattlefieldScoreboardLayout.Camp camp = self = m.leftIsCampB() ? BattlefieldScoreboardLayout.Camp.B : BattlefieldScoreboardLayout.Camp.A;
        if (o.owner() == BattlefieldScoreboardLayout.Camp.A || o.owner() == BattlefieldScoreboardLayout.Camp.B) {
            return o.owner() == self ? BattlefieldPovLayout.ally(theme) : (theme == BattlefieldScoreboardLayout.Theme.BF6 ? -29320 : BattlefieldPovLayout.enemy(theme));
        }
        return theme == BattlefieldScoreboardLayout.Theme.BF6 ? -2003064656 : -3814194;
    }

    public static void badge(BattlefieldPovLayout.Canvas c, BattlefieldScoreboardLayout.Theme theme, BattlefieldScoreboardLayout.Objective o, BattlefieldScoreboardLayout.Match m, float x, float y, float radius) {
        BattlefieldScoreboardLayout.Camp self = m.leftIsCampB() ? BattlefieldScoreboardLayout.Camp.B : BattlefieldScoreboardLayout.Camp.A;
        float amount = Math.max(0.0f, Math.min(1.0f, o.fraction()));
        BattlefieldScoreboardLayout.Camp push = o.progressCamp();
        boolean full = amount >= 0.999f;
        boolean mine = push == self;
        BattlefieldObjectiveIcon.Shape shape = BattlefieldObjectiveIcon.shape(full, mine, false);
        BattlefieldObjectiveIcon.render(c, shape, x, y, radius * 2.0f, o.code(), amount, BattlefieldMatchHudLayout.pushColor(o, m, theme), 1.0f);
    }

    public static int pushColor(BattlefieldScoreboardLayout.Objective o, BattlefieldScoreboardLayout.Match m, BattlefieldScoreboardLayout.Theme theme) {
        BattlefieldScoreboardLayout.Camp self = m.leftIsCampB() ? BattlefieldScoreboardLayout.Camp.B : BattlefieldScoreboardLayout.Camp.A;
        BattlefieldScoreboardLayout.Camp pusher = o.progressCamp();
        if (pusher == BattlefieldScoreboardLayout.Camp.A || pusher == BattlefieldScoreboardLayout.Camp.B) {
            return pusher == self ? BattlefieldPovLayout.ally(theme) : (theme == BattlefieldScoreboardLayout.Theme.BF6 ? -29320 : BattlefieldPovLayout.enemy(theme));
        }
        return theme == BattlefieldScoreboardLayout.Theme.BF6 ? -2003064656 : -3814194;
    }

    static {
        for (int i = 0; i <= 24; ++i) {
            BattlefieldMatchHudLayout.CIRCLE_X[i] = (float)Math.cos((double)i * Math.PI / 12.0);
            BattlefieldMatchHudLayout.CIRCLE_Y[i] = (float)Math.sin((double)i * Math.PI / 12.0);
        }
    }
}


