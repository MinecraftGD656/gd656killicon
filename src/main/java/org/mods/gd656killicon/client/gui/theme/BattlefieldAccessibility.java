package org.mods.gd656killicon.client.gui.theme;

import com.google.gson.*;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.*;
import net.minecraftforge.fml.loading.FMLPaths;

/** Local display choices, independent of the player's theme and saved HUD positions. */
public final class BattlefieldAccessibility {
    private static final Path FILE=FMLPaths.CONFIGDIR.get().resolve("gd656-display.json");
    private static JsonObject source;
    private static boolean classic,personalHud=true;
    private static float textScale=1;
    /* 已停用：击杀图标预设不再随界面主题改写。两个旧字段仅保留读写，避免覆盖玩家已有的 gd656-display.json。 */
    private static boolean themedFeedback;
    private static String classicPreset="00001";
    private static String menuBackground="";
    public enum FontMode { MODERN("Modern UI / 游戏字体"), PIXEL("MC 像素字体"), RESOURCE("外挂字体资源包");
        public final String label;FontMode(String label){this.label=label;}
    }
    private static FontMode fontMode=FontMode.MODERN;
    private BattlefieldAccessibility() {}
    private static void load(){
        if(source!=null)return;source=new JsonObject();
        if(!Files.exists(FILE))return;
        try(var reader=Files.newBufferedReader(FILE)){
            source=JsonParser.parseReader(reader).getAsJsonObject();
            if(source.has("classic"))classic=source.get("classic").getAsBoolean();
            if(source.has("personalHud"))personalHud=source.get("personalHud").getAsBoolean();
            if(source.has("classicPreset"))classicPreset=source.get("classicPreset").getAsString();
            if(source.has("menuBackground"))menuBackground=source.get("menuBackground").getAsString();
            if(source.has("themedFeedback"))themedFeedback=source.get("themedFeedback").getAsBoolean();
            if(source.has("fontMode"))try{fontMode=FontMode.valueOf(source.get("fontMode").getAsString());}catch(IllegalArgumentException ignored){fontMode=FontMode.MODERN;}
            if(source.has("textScale")){float value=source.get("textScale").getAsFloat();textScale=Float.isFinite(value)?Math.max(.75f,Math.min(1.5f,value)):1;}
        }catch(IOException|JsonParseException|IllegalStateException|IllegalArgumentException|UnsupportedOperationException e){LogUtils.getLogger().warn("Could not read 656 display preferences",e);}
    }
    public static boolean classic(){load();return classic;}
    public static boolean personalHud(){load();return personalHud;}
    public static float textScale(){load();return textScale;}
    public static FontMode fontMode(){load();return fontMode;}
    public static String menuBackground(){load();return menuBackground;}
    public static void menuBackground(String name){load();menuBackground=name;save();}
    public static void fontMode(FontMode value){load();fontMode=java.util.Objects.requireNonNull(value);save();}
    public static void classic(boolean value){
        load();classic=value;save();BattlefieldCombatTheme.synchronize();
    }
    public static void personalHud(boolean value){load();personalHud=value;save();}
    public static void textScale(float value){load();if(!Float.isFinite(value))throw new IllegalArgumentException("字号倍率必须是有限数值");textScale=Math.max(.75f,Math.min(1.5f,value));save();}
    private static void save(){
        source.addProperty("classic",classic);source.addProperty("personalHud",personalHud);source.addProperty("textScale",textScale);source.addProperty("classicPreset",classicPreset);
        source.addProperty("fontMode",fontMode.name());
        source.addProperty("themedFeedback",themedFeedback);
        source.addProperty("menuBackground",menuBackground);
        try{Files.createDirectories(FILE.getParent());Files.writeString(FILE,new GsonBuilder().setPrettyPrinting().create().toJson(source));}
        catch(IOException e){LogUtils.getLogger().warn("Could not save 656 display preferences",e);var player=net.minecraft.client.Minecraft.getInstance().player;if(player!=null)player.displayClientMessage(net.minecraft.network.chat.Component.literal("显示设置已生效；配置保存失败，请检查目录权限。"),false);}
    }
}
