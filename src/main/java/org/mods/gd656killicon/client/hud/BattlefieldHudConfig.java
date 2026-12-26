package org.mods.gd656killicon.client.hud;

import java.util.EnumMap;
import java.util.Map;
import static org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.Theme;
import static org.mods.gd656killicon.client.gui.theme.BattlefieldPovLayout.Rect;

/** Per-theme layout values in the same 1920 x 1080 composition used by the production HUD. */
public final class BattlefieldHudConfig {
    public static final float WIDTH=1920,HEIGHT=1080,SAFE=8;
    public enum Module {
        MINIMAP("小地图"),SQUAD("小队"),HEALTH("生命与护甲"),STATUS("武器与装备"),MATCH("兵力与据点"),
        FOCUS("占领提示"),COUNTDOWN("开局读秒"),COMPASS("罗盘方位"),KILL_FEED("击杀记录"),CHAT("聊天"),DOWNED("倒地与死亡");
        public final String label;
        Module(String label){this.label=label;}
    }
    /** x/y are viewport fractions relative to the theme's authored position; -1 frameColor selects theme colors. */
    public record Setting(float x,float y,float scale,int frameColor,float frameOpacity,float backgroundOpacity,float contentOpacity,float chatWidth,float chatHeight,float chatFontScale) {
        public Setting(float x,float y,float scale,int frameColor,float frameOpacity,float backgroundOpacity,float contentOpacity){this(x,y,scale,frameColor,frameOpacity,backgroundOpacity,contentOpacity,1,1,1);}
        public static final Setting DEFAULT=new Setting(0,0,1,-1,1,1,1);
        public Setting {
            x=finiteClamp(x,-1,1,0);y=finiteClamp(y,-1,1,0);scale=finiteClamp(scale,.5f,1.6f,1);
            frameColor=frameColor<0?-1:frameColor&0xffffff;
            frameOpacity=finiteClamp(frameOpacity,0,1,1);backgroundOpacity=finiteClamp(backgroundOpacity,0,1,1);contentOpacity=finiteClamp(contentOpacity,0,1,1);
            chatWidth=finiteClamp(chatWidth,.5f,2,1);chatHeight=finiteClamp(chatHeight,.5f,2,1);chatFontScale=finiteClamp(chatFontScale,.5f,2,1);
        }
        public Setting position(float px,float py){return new Setting(px,py,scale,frameColor,frameOpacity,backgroundOpacity,contentOpacity,chatWidth,chatHeight,chatFontScale);}
        public Setting zoom(float value){return new Setting(x,y,value,frameColor,frameOpacity,backgroundOpacity,contentOpacity,chatWidth,chatHeight,chatFontScale);}
        public Setting color(int value){return new Setting(x,y,scale,value,frameOpacity,backgroundOpacity,contentOpacity,chatWidth,chatHeight,chatFontScale);}
        public Setting opacity(float background,float frame,float content){return new Setting(x,y,scale,frameColor,frame,background,content,chatWidth,chatHeight,chatFontScale);}
        public Setting chat(float width,float height,float fontScale){return new Setting(x,y,scale,frameColor,frameOpacity,backgroundOpacity,contentOpacity,width,height,fontScale);}
        public int background(int argb){return alpha(argb,backgroundOpacity);}
        public int frame(int argb){return alpha(frameColor<0?argb:(argb&0xff000000)|frameColor,frameOpacity);}
        public int content(int argb){return alpha(argb,contentOpacity);}
    }
    public record Transform(Rect base,Rect rect,float scale) {
        public float x(float value){return rect.x()+(value-base.x())*scale;}
        public float y(float value){return rect.y()+(value-base.y())*scale;}
        public float inverseX(float value){return base.x()+(value-rect.x())/scale;}
        public float inverseY(float value){return base.y()+(value-rect.y())/scale;}
    }
    private final EnumMap<Theme,EnumMap<Module,Setting>> themes=new EnumMap<>(Theme.class);
    private BattlefieldHudViewport viewport=BattlefieldHudViewport.REFERENCE;
    public boolean viewport(BattlefieldHudViewport value){if(viewport.equals(value))return false;viewport=value;return true;}
    public BattlefieldHudConfig(){for(Theme t:Theme.values())themes.put(t,new EnumMap<>(Module.class));}
    public Setting get(Theme theme,Module module){return themes.get(theme).getOrDefault(module,Setting.DEFAULT);}
    public void set(Theme theme,Module module,Setting setting){if(setting.equals(Setting.DEFAULT))themes.get(theme).remove(module);else themes.get(theme).put(module,setting);}
    public void reset(Theme theme){themes.get(theme).clear();}
    public BattlefieldHudConfig copy(){var copy=new BattlefieldHudConfig();copy.viewport=viewport;for(Theme t:Theme.values())copy.themes.get(t).putAll(themes.get(t));return copy;}
    public Map<Module,Setting> entries(Theme theme){return Map.copyOf(themes.get(theme));}
    /** BF1/2042 place health between ammo and inventory. Each module keeps its own scale and saved offset. */
    private static float healthRowSpace(Theme theme){return theme==Theme.BF2042?29:theme==Theme.BF1?73:0;}
    public float weaponUpperOffset(Theme theme){return healthRowSpace(theme)*(get(theme,Module.STATUS).scale()-get(theme,Module.HEALTH).scale())/get(theme,Module.STATUS).scale();}
    public Rect layoutBounds(Theme theme,Module module){return layoutBounds(theme,module,get(theme,module));}
    private Rect layoutBounds(Theme theme,Module module,Setting value){
        Rect base=bounds(theme,module);
        if(module==Module.CHAT)return new Rect(base.x(),base.y(),base.w()*value.chatWidth(),base.h()*value.chatHeight());
        if(theme!=Theme.BF6&&module==Module.STATUS){float extra=Math.min(0,healthRowSpace(theme)*(value.scale()-get(theme,Module.HEALTH).scale())/value.scale());return new Rect(base.x(),base.y()+extra,base.w(),base.h()-extra);}
        return base;
    }
    public Transform transform(Theme theme,Module module){return transform(theme,module,get(theme,module));}
    private Transform transform(Theme theme,Module module,Setting value){
        Rect base=layoutBounds(theme,module,value);
        if(theme!=Theme.BF6&&module==Module.HEALTH){
            Setting status=get(theme,Module.STATUS).position(0,0);
            Transform inventory=transform(status,layoutBounds(theme,Module.STATUS,status),inset(Module.STATUS));
            float right=base.x()+base.w(),bottom=base.y()+base.h(),join=theme==Theme.BF2042?943:1045;
            float dx=inventory.x(right)-right,dy=inventory.y(join)+(bottom-join)*value.scale()-bottom;
            value=value.position(value.x()+dx/viewport.bounds().w(),value.y()+dy/viewport.bounds().h());
        }
        return BattlefieldHudTilt.clamp(theme,module,transformInViewport(value,base,inset(module)),viewport.bounds());
    }
    public Setting move(Theme theme,Module module,float x,float y,boolean snap){
        Setting value=get(theme,module);Transform current=transform(theme,module),origin=transform(theme,module,value.position(0,0));
        Rect visible=viewport.bounds();
        if(snap){x=visible.x()+snap(x-visible.x(),current.rect().w(),visible.w());y=visible.y()+snap(y-visible.y(),current.rect().h(),visible.h());}
        return value.position((x-origin.rect().x())/visible.w(),(y-origin.rect().y())/visible.h());
    }
    public Transform transformInViewport(Setting value,Rect base,float inset){return transform(value,base,inset,viewport);}
    public static float inset(Module module){return module==Module.MINIMAP?22:module==Module.COMPASS?0:SAFE;}
    public static Transform transform(Setting value,Rect base){
        return transform(value,base,SAFE);
    }
    public static Transform transform(Setting value,Rect base,float inset){
        return transform(value,base,inset,BattlefieldHudViewport.REFERENCE);
    }
    private static Transform transform(Setting value,Rect base,float inset,BattlefieldHudViewport viewport){
        Rect visible=viewport.bounds();
        float scale=Math.min(value.scale(),Math.min((visible.w()-inset*2)/base.w(),(visible.h()-inset*2)/base.h()));
        float width=base.w()*scale,height=base.h()*scale;
        float anchorX=base.x()+base.w()/2<WIDTH/3?0:base.x()+base.w()/2>WIDTH*2/3?1:.5f;
        float anchorY=base.y()+base.h()/2<HEIGHT/3?0:base.y()+base.h()/2>HEIGHT*2/3?1:.5f;
        float x=clamp(base.x()+base.w()*anchorX-width*anchorX+viewport.anchorX(anchorX)+value.x()*visible.w(),visible.x()+inset,visible.x()+visible.w()-inset-width);
        float y=clamp(base.y()+base.h()*anchorY-height*anchorY+viewport.anchorY(anchorY)+value.y()*visible.h(),visible.y()+inset,visible.y()+visible.h()-inset-height);
        return new Transform(base,new Rect(x,y,width,height),scale);
    }
    public static Setting move(Setting value,Rect base,float x,float y,boolean snap){
        if(snap){x=snap(x,base.w()*value.scale(),WIDTH);y=snap(y,base.h()*value.scale(),HEIGHT);}
        float s=transform(value.position(0,0),base).scale();
        float anchorX=base.x()+base.w()/2<WIDTH/3?0:base.x()+base.w()/2>WIDTH*2/3?1:.5f;
        float anchorY=base.y()+base.h()/2<HEIGHT/3?0:base.y()+base.h()/2>HEIGHT*2/3?1:.5f;
        float originX=base.x()+base.w()*anchorX-base.w()*s*anchorX,originY=base.y()+base.h()*anchorY-base.h()*s*anchorY;
        return value.position((x-originX)/WIDTH,(y-originY)/HEIGHT);
    }
    private static float snap(float p,float length,float viewport){
        for(float target:new float[]{SAFE,(viewport-length)/2,viewport-SAFE-length})if(Math.abs(p-target)<14)return target;
        return Math.round(p/8)*8;
    }
    public static Rect bounds(Theme theme,Module module){
        return switch(module){
            case MINIMAP->switch(theme){case BF1->new Rect(42,835,195,195);case BF2042->new Rect(45,809,221,221);case BF6->new Rect(32,792,255,255);};
            case SQUAD->switch(theme){case BF1->new Rect(42,662,310,153);case BF2042->new Rect(290,808,270,224);case BF6->new Rect(311,813,265,172);};
            case HEALTH->switch(theme){case BF1->new Rect(1650,972,244,69);case BF2042->new Rect(1433,915,430,29);case BF6->new Rect(298,995,296,77);};
            case STATUS->switch(theme){case BF1->new Rect(1628,740,280,332);case BF2042->new Rect(1408,821,477,251);case BF6->new Rect(1432,913,457,159);};
            case MATCH->BattlefieldMatchHudLayout.bounds(theme);
            case FOCUS->new Rect(820,theme==Theme.BF6?158:theme==Theme.BF2042?119:120,280,162);
            case COUNTDOWN->org.mods.gd656killicon.client.gui.theme.BattlefieldCountdownLayout.bounds(theme);
            case COMPASS->BattlefieldCompassLayout.bounds(theme);
            case DOWNED->org.mods.gd656killicon.client.downed.DownedLayout.bounds(theme);
            case KILL_FEED->switch(theme){case BF1->new Rect(1274,138,610,216);case BF2042->new Rect(1224,136,660,240);case BF6->new Rect(1264,142,620,228);};
            case CHAT->switch(theme){case BF1->new Rect(36,148,650,248);case BF2042->new Rect(34,146,700,282);case BF6->new Rect(36,150,620,266);};
        };
    }
    public static int alpha(int argb,float factor){return (Math.round((argb>>>24)*factor)<<24)|(argb&0xffffff);}
    private static float finiteClamp(float v,float min,float max,float fallback){return Float.isFinite(v)?clamp(v,min,max):fallback;}
    private static float clamp(float v,float min,float max){return Math.max(min,Math.min(max,v));}
}
