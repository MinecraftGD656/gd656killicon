package org.mods.gd656killicon.client.gui.scoreboard;

import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.Theme;

public final class ScoreboardThemeSettings {
    private static Theme current;
    private ScoreboardThemeSettings() {}
    private static Path path() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("config/gd656killicon/scoreboard-theme.json");
    }
    public static Theme load() {
        if (current == null) current = read();
        return current;
    }
    private static Theme read() {
        Path file=path();
        if(!Files.exists(file))return Theme.BF6;
        try(var reader=Files.newBufferedReader(file,StandardCharsets.UTF_8)) {
            var object=JsonParser.parseReader(reader);
            if(!object.isJsonObject())throw new JsonParseException("Theme config must be an object");
            var value=object.getAsJsonObject().get("theme");
            if(value==null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString())throw new JsonParseException("theme must be a string");
            return Theme.valueOf(value.getAsString());
        } catch(IOException | JsonParseException | IllegalArgumentException e) {
            LogUtils.getLogger().warn("Could not read scoreboard theme; using BF6",e);
            return Theme.BF6;
        }
    }
    public static void save(Theme theme) throws IOException {
        current = java.util.Objects.requireNonNull(theme);
        Path file=path();Files.createDirectories(file.getParent());
        Files.writeString(file,"{\n  \"theme\": \""+theme.name()+"\"\n}\n",StandardCharsets.UTF_8);
    }
}
