package org.mods.gd656killicon.client.gui.theme;

import java.lang.reflect.Field;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import org.mods.gd656killicon.client.gui.scoreboard.ScoreboardMatchSource;
import org.mods.gd656killicon.client.hud.BattlefieldHud;
import org.mods.gd656killicon.client.hud.BattlefieldHudConfig.Module;
import static org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.*;
import static org.mods.gd656killicon.client.gui.theme.BattlefieldCountdownTimeline.*;

/** Observes original server title values and hands their presentation to a theme-independent timeline. */
@Mod.EventBusSubscriber(modid = "gd656killicon", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class BattlefieldCountdownOverlay {
    private static final boolean CONQUEST = ModList.get().isLoaded("gd656conquest");
    private static final BattlefieldCountdownTimeline TIMELINE = new BattlefieldCountdownTimeline();
    private static Object world, player;
    private static boolean opening;
    private static List<Objective> objectives = List.of();
    private static long objectiveRefreshNanos;
    private static final BattlefieldCountdownLayout.Colors COLORS = new BattlefieldCountdownLayout.Colors() {
        public int background(int value) { return BattlefieldHud.background(BattlefieldUiTheme.current(), Module.COUNTDOWN, value); }
        public int frame(int value) { return BattlefieldHud.frame(BattlefieldUiTheme.current(), Module.COUNTDOWN, value); }
        public int content(int value) { return BattlefieldHud.content(BattlefieldUiTheme.current(), Module.COUNTDOWN, value); }
    };
    private static final class Fields {
        static final Field TITLE = ObfuscationReflectionHelper.findField(Gui.class, "f_93001_");
        static final Field SUBTITLE = ObfuscationReflectionHelper.findField(Gui.class, "f_93002_");
        static final Field TIME = ObfuscationReflectionHelper.findField(Gui.class, "f_93000_");
        static final Field IN = ObfuscationReflectionHelper.findField(Gui.class, "f_92970_");
        static final Field STAY = ObfuscationReflectionHelper.findField(Gui.class, "f_92971_");
        static final Field OUT = ObfuscationReflectionHelper.findField(Gui.class, "f_92972_");
    }
    private BattlefieldCountdownOverlay() {}
    public static boolean opening() { return opening; }
    /** The opening title uses measured physical-pixel text; BF1 keeps its light ink readable over sky. */
    public static final class Canvas extends BattlefieldPovOverlay.GameCanvas {
        public Canvas(net.minecraft.client.gui.GuiGraphics g,Theme theme){super(g,theme,true);}
        @Override public void text(String value,Face face,float size,float x,float y,int color,Align align){
            if(theme==Theme.BF1)BattlefieldTextRenderer.shadowPrecise(g,theme,face,size,value,x,y,color,align);
            else super.text(value,face,size,x,y,color,align);
        }
    }

    @SubscribeEvent public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !CONQUEST) return;
        Minecraft mc = Minecraft.getInstance();
        if (world != mc.level || player != mc.player) { reset(); world = mc.level; player = mc.player; }
        if (mc.level == null || mc.player == null || mc.options.hideGui || MenuWorldOverlay.menuActive()) reset();
        else BattlefieldCountdownSound.synchronize(BattlefieldUiTheme.current());
    }

    @SubscribeEvent public static void render(RenderGuiOverlayEvent.Pre event) {
        if (!event.getOverlay().id().toString().equals("minecraft:title_text") || !CONQUEST) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options.hideGui || MenuWorldOverlay.menuActive()) { reset(); return; }
        try {
            Component title = (Component)Fields.TITLE.get(mc.gui), subtitle = (Component)Fields.SUBTITLE.get(mc.gui);
            Title input = new Title(title == null ? null : title.getString(), subtitle == null ? null : subtitle.getString(),
                Fields.TIME.getInt(mc.gui), Fields.IN.getInt(mc.gui), Fields.STAY.getInt(mc.gui), Fields.OUT.getInt(mc.gui));
            if (!input.accepted()) { reset(); return; }
            event.setCanceled(true);
            if (BattlefieldPovOverlay.deploying() && input.message().equals("等待重新部署")) { reset(); return; }
            if (world != mc.level || player != mc.player) { reset(); world = mc.level; player = mc.player; }
            opening = !input.message().equals("等待重新部署");
            long now = System.nanoTime();
            Theme theme = BattlefieldUiTheme.current();
            BattlefieldCountdownSound.play(theme, TIMELINE.observe(input, now));
            if (objectiveRefreshNanos == 0 || now - objectiveRefreshNanos >= 250_000_000L) {
                var team = mc.player.getTeam();
                objectives = ScoreboardMatchSource.read(team == null ? "" : team.getName()).objectives();
                objectiveRefreshNanos = now;
            }
            var g = event.getGuiGraphics();
            float scale = Math.min(g.guiWidth() / 1920f, g.guiHeight() / 1080f);
            g.pose().pushPose();
            try {
            g.pose().translate((g.guiWidth() - 1920 * scale) / 2, (g.guiHeight() - 1080 * scale) / 2, 0);
            g.pose().scale(scale, scale, 1);
            BattlefieldHud.begin(g, theme, Module.COUNTDOWN, BattlefieldCountdownLayout.bounds(theme));
            try {
                BattlefieldCountdownLayout.render(new Canvas(g, theme), theme,
                    TIMELINE.frame(now, event.getPartialTick()), objectives, COLORS);
            } finally {BattlefieldHud.end(g);}
            } finally {g.pose().popPose();}
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Cannot read Minecraft title presentation", e);
        }
    }

    private static void reset() {
        TIMELINE.clear(); BattlefieldCountdownSound.stop(); objectives = List.of(); objectiveRefreshNanos = 0; opening = false;
    }

    /** Settled-frame entry retained for existing layout preview callers. */
    public static void draw(BattlefieldDeploymentLayout.Canvas c, Theme theme, String seconds, String message, float alpha) {
        BattlefieldCountdownLayout.render(c, theme, new Frame(seconds, null, message, Integer.parseInt(seconds), 1, 1, alpha),
            List.of(), BattlefieldCountdownLayout.ORIGINAL_COLORS);
    }
}
