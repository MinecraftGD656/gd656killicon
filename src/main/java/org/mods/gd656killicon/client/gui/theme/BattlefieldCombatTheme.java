package org.mods.gd656killicon.client.gui.theme;

import org.mods.gd656killicon.client.config.ConfigManager;
import org.mods.gd656killicon.client.config.ElementConfigManager;
import org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.Theme;

/**
 * Existing kill/score renderers consume their native event queues under the preset the player picked.
 * UI theme switches only change colours: the player's kill icon preset is never rewritten.
 */
public final class BattlefieldCombatTheme {
    private static String applied;
    private BattlefieldCombatTheme() {}
    /** 界面主题切换只刷新渲染配置，不改写玩家选择的击杀图标预设；theme 参数仅保留调用签名兼容。 */
    public static void select(Theme theme){
        if(BattlefieldAccessibility.classic())return;
        applied=null;applyCurrent();
    }
    public static void synchronize() {
        if(BattlefieldAccessibility.classic()){applied=null;return;}
        applyCurrent();
    }
    private static void applyCurrent(){
        String preset=ConfigManager.getCurrentPresetId();
        if(preset==null||preset.isBlank()||preset.equals(applied))return;
        if(!ElementConfigManager.getPresetIds().contains(preset))return;
        var kill=ElementConfigManager.getElementConfig(preset,"subtitle/kill_feed");
        var bonus=ElementConfigManager.getElementConfig(preset,"subtitle/bonus_list");
        var score=ElementConfigManager.getElementConfig(preset,"subtitle/score");
        if(kill!=null)org.mods.gd656killicon.client.render.impl.SubtitleRenderer.getInstance().loadConfig(kill);
        if(bonus!=null)org.mods.gd656killicon.client.render.impl.BonusListRenderer.getInstance().loadConfig(bonus);
        if(score!=null)org.mods.gd656killicon.client.render.impl.ScoreSubtitleRenderer.getInstance().loadConfig(score);
        var icons=ElementConfigManager.getElementConfig(preset,"kill_icon/scrolling");
        var honor=ElementConfigManager.getElementConfig(preset,"kill_icon/honor");
        var hits=ElementConfigManager.getElementConfig(preset,"subtitle/hit_info");
        if(icons!=null)org.mods.gd656killicon.client.render.impl.ScrollingIconRenderer.getInstance().loadConfig(icons);
        if(honor!=null)org.mods.gd656killicon.client.render.impl.HonorRenderer.getInstance().loadConfig(honor);
        if(hits!=null)org.mods.gd656killicon.client.render.impl.HitInfoRenderer.getInstance().loadConfig(hits);
        applied=preset;
    }
}
