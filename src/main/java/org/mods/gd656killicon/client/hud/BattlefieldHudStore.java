package org.mods.gd656killicon.client.hud;

import com.google.gson.*;
import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;
import static org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.Theme;
import static org.mods.gd656killicon.client.hud.BattlefieldHudConfig.*;
import org.mods.gd656killicon.client.hud.BattlefieldHudConfig.Module;

/** Local UUID files. Unknown fields survive edits; saves replace the file after the complete JSON is written. */
public final class BattlefieldHudStore {
    private static final Gson JSON=new GsonBuilder().setPrettyPrinting().create();
    private final Path file;
    private JsonObject source=new JsonObject();
    public BattlefieldHudStore(Path directory,UUID player){file=directory.resolve(player+".json");}
    public Path file(){return file;}
    public BattlefieldHudConfig read()throws IOException{
        var result=new BattlefieldHudConfig();
        source=new JsonObject();
        if(!Files.exists(file))return result;
        try(var reader=Files.newBufferedReader(file)){
            JsonElement parsed=JsonParser.parseReader(reader);
            if(!parsed.isJsonObject())throw new IOException("HUD 配置根节点需要对象");
            source=parsed.getAsJsonObject();
            int version=(int)number(source,"version",1);
            if(version>1)throw new IOException("HUD 配置版本高于当前客户端");
            JsonObject themes=object(source,"themes");
            for(Theme theme:Theme.values()){
                JsonObject modules=object(themes,theme.name());
                for(Module module:Module.values()){
                    JsonObject v=object(modules,module.name());if(v.size()==0)continue;
                    result.set(theme,module,new Setting(number(v,"x",0),number(v,"y",0),number(v,"scale",1),
                        (int)number(v,"frameColor",-1),number(v,"frameOpacity",1),number(v,"backgroundOpacity",1),number(v,"contentOpacity",1),number(v,"chatWidth",1),number(v,"chatHeight",1),number(v,"chatFontScale",1)));
                }
            }
            return result;
        }catch(JsonParseException|IllegalStateException|NumberFormatException e){throw new IOException("HUD 配置格式有误: "+file.getFileName(),e);}
    }
    public void save(BattlefieldHudConfig config)throws IOException{
        JsonObject output=source.deepCopy();output.addProperty("version",1);
        JsonObject themes=object(output,"themes");output.add("themes",themes);
        for(Theme theme:Theme.values()){
            JsonObject modules=object(themes,theme.name());themes.add(theme.name(),modules);
            for(Module module:Module.values()){
                Setting s=config.get(theme,module);JsonObject v=object(modules,module.name());modules.add(module.name(),v);
                v.addProperty("x",s.x());v.addProperty("y",s.y());v.addProperty("scale",s.scale());v.addProperty("frameColor",s.frameColor());
                v.addProperty("frameOpacity",s.frameOpacity());v.addProperty("backgroundOpacity",s.backgroundOpacity());v.addProperty("contentOpacity",s.contentOpacity());
                if(module==Module.CHAT){v.addProperty("chatWidth",s.chatWidth());v.addProperty("chatHeight",s.chatHeight());v.addProperty("chatFontScale",s.chatFontScale());}
            }
        }
        Files.createDirectories(file.getParent());Path staging=Files.createTempFile(file.getParent(),"hud-",".tmp");
        try{
            Files.writeString(staging,JSON.toJson(output));
            try{Files.move(staging,file,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}
            catch(AtomicMoveNotSupportedException e){Files.move(staging,file,StandardCopyOption.REPLACE_EXISTING);}
            source=output;
        }finally{Files.deleteIfExists(staging);}
    }
    private static JsonObject object(JsonObject owner,String key){var value=owner.get(key);return value!=null&&value.isJsonObject()?value.getAsJsonObject():new JsonObject();}
    private static float number(JsonObject object,String key,float fallback){var value=object.get(key);return value!=null&&value.isJsonPrimitive()&&value.getAsJsonPrimitive().isNumber()?value.getAsFloat():fallback;}
}
