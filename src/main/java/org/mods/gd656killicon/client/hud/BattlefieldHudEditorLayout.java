package org.mods.gd656killicon.client.hud;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.mods.gd656killicon.client.gui.theme.BattlefieldDeploymentLayout.Canvas;
import org.mods.gd656killicon.client.gui.theme.BattlefieldPovLayout;
import static org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.*;
import static org.mods.gd656killicon.client.gui.theme.BattlefieldPovLayout.Rect;
import static org.mods.gd656killicon.client.hud.BattlefieldHudConfig.*;
import org.mods.gd656killicon.client.hud.BattlefieldHudConfig.Module;

/** Editable controls and their hit geometry share this production composition with the offline preview. */
public final class BattlefieldHudEditorLayout {
    public record Hit(String id,String label,Rect box){}
    public static final int[] COLORS={0xffffff,0x34ffe1,0x71ecfc,0xc2e59a,0xffbe62,0xff8365};
    private BattlefieldHudEditorLayout(){}
    public static List<Hit> controls(boolean panel){
        return controls(panel,Module.MINIMAP);
    }
    public static List<Hit> controls(boolean panel,Module selected){
        if(!panel)return List.of(new Hit("panel","显示面板 · H",new Rect(815,1032,290,36)));
        var hits=new ArrayList<Hit>();
        hits.add(new Hit("theme","切换主题 · F6",new Rect(1198,24,224,42)));
        hits.add(new Hit("panel",panel?"隐藏面板 · H":"显示面板 · H",new Rect(1434,24,194,42)));
        hits.add(new Hit("cancel","取消 · Esc",new Rect(1640,24,120,42)));
        hits.add(new Hit("save","保存",new Rect(1772,24,112,42)));
        float cell=1800f/Module.values().length;
        for(Module m:Module.values())hits.add(new Hit("module:"+m.name(),m.label,new Rect(60+m.ordinal()*cell,88,cell-10,36)));
        String[] ids=selected==Module.CHAT?new String[]{"scale","chatWidth","chatHeight","chatFont","background","frame","content"}:new String[]{"scale","background","frame","content"};
        String[] names=selected==Module.CHAT?new String[]{"整体缩放","聊天宽度","聊天高度","聊天字号","背景不透明度","边框不透明度","文字不透明度"}:new String[]{"缩放","背景不透明度","边框不透明度","文字图标不透明度"};
        for(int row=0;row<ids.length;row++){
            String id=ids[row];
            hits.add(new Hit(id+":minus","减少"+names[row],new Rect(1008,473+row*49,38,34)));
            hits.add(new Hit(id+":plus","增加"+names[row],new Rect(1144,473+row*49,38,34)));
        }
        int extra=selected==Module.CHAT?147:0;
        hits.add(new Hit("color:theme","主题原色",new Rect(736,686+extra,112,33)));
        for(int i=0;i<COLORS.length;i++)hits.add(new Hit("color:"+i,"边框颜色 "+String.format(Locale.ROOT,"#%06X",COLORS[i]),new Rect(862+i*48,686+extra,36,33)));
        hits.add(new Hit("hex","输入六位颜色",new Rect(965,732+extra,217,34)));
        hits.add(new Hit("snap","切换边缘吸附",new Rect(736,786+extra,136,34)));
        hits.add(new Hit("reset","重置当前模块",new Rect(883,786+extra,148,34)));
        hits.add(new Hit("resetTheme","重置当前主题",new Rect(1042,786+extra,140,34)));
        return List.copyOf(hits);
    }
    public static boolean inside(Rect r,float x,float y){return x>=r.x()&&x<r.x()+r.w()&&y>=r.y()&&y<r.y()+r.h();}
    public static void render(Canvas c,Theme theme,Module selected,Setting value,boolean panel,boolean snap,String hex,boolean typing,String message,String hovered){
        int ink=BattlefieldPovLayout.ink(theme),accent=theme==Theme.BF2042?0xff34ffe1:theme==Theme.BF1?0xffe7e8e1:0xffc3d1d8;
        int fill=theme==Theme.BF2042?0xf0092228:theme==Theme.BF1?0xef171a1e:0xf0111b23;
        if(!panel){Rect r=controls(false).get(0).box();c.rect(r.x(),r.y(),r.w(),r.h(),fill);c.fitted("显示面板 · H",Face.TEXT,18,r,ink,Align.CENTER);return;}
        c.rect(24,17,1872,57,fill);c.rect(24,74,1872,1,0x90667d82);
        c.fitted("HUD 自定义",Face.HEADING,28,new Rect(42,24,280,40),ink,Align.LEFT);
        c.text(theme.name()+"  /  "+selected.label,Face.TEXT,17,329,38,0xffa6bac1,Align.LEFT);
        if(panel){
            int extra=selected==Module.CHAT?147:0;
            c.rect(714,407,484,428+extra,fill);c.rect(714,407,484,2,accent);
            c.fitted(selected.label,Face.HEADING,27,new Rect(736,425,300,35),ink,Align.LEFT);
            Rect base=BattlefieldHudConfig.bounds(theme,selected);if(selected==Module.CHAT)base=new Rect(base.x(),base.y(),base.w()*value.chatWidth(),base.h()*value.chatHeight());
            Transform position=BattlefieldHudTilt.clamp(theme,selected,BattlefieldHudConfig.transform(value,base,BattlefieldHudConfig.inset(selected)));
            c.text(Math.round(position.rect().x())+" / "+Math.round(position.rect().y()),Face.NUMBER,15,1182,438,0xffa6bac1,Align.RIGHT);
            String[] names=selected==Module.CHAT?new String[]{"整体缩放","聊天宽度","聊天高度","聊天字号","背景不透明度","边框不透明度","文字不透明度"}:new String[]{"缩放",selected==Module.MINIMAP?"地形不透明度":"背景不透明度","边框不透明度","文字 / 图标不透明度"};
            float[] values=selected==Module.CHAT?new float[]{position.scale(),value.chatWidth(),value.chatHeight(),value.chatFontScale(),value.backgroundOpacity(),value.frameOpacity(),value.contentOpacity()}:new float[]{position.scale(),value.backgroundOpacity(),value.frameOpacity(),value.contentOpacity()};
            for(int i=0;i<values.length;i++){
                c.text(names[i],Face.TEXT,18,736,480+i*49,ink,Align.LEFT);
                c.text(Math.round(values[i]*100)+"%",Face.NUMBER,19,1095,479+i*49,ink,Align.CENTER);
                c.rect(736,512+i*49,446,1,0x366a898e);
            }
            c.text("边框颜色",Face.TEXT,18,736,739+extra,ink,Align.LEFT);
            c.rect(965,732+extra,217,34,typing?0xff263b41:0xff09151b);
            c.text((typing?"#"+hex+"_":value.frameColor()<0?"主题原色":String.format(Locale.ROOT,"#%06X",value.frameColor())),Face.NUMBER,20,978,738+extra,ink,Align.LEFT);
        }
        for(Hit hit:controls(panel,selected)){
            Rect r=hit.box();String id=hit.id();boolean active=id.equals("module:"+selected.name())||id.equals("snap")&&snap||id.equals("hex")&&typing;
            boolean hot=id.equals(hovered);
            if(id.startsWith("color:")&&!id.equals("color:theme")){
                int color=COLORS[Integer.parseInt(id.substring(6))];c.rect(r.x(),r.y(),r.w(),r.h(),0xff000000|color);
                if(value.frameColor()==color)outline(c,new Rect(r.x()-3,r.y()-3,r.w()+6,r.h()+6),ink,2);continue;
            }
            if(id.equals("hex")){outline(c,r,hot||active?accent:0x70738789,1);continue;}
            c.rect(r.x(),r.y(),r.w(),r.h(),active||hot?accent:0x99314349);
            if(theme==Theme.BF1)c.rect(r.x(),r.y()+r.h()-1,r.w(),1,active||hot?ink:0x70738789);
            String label=id.endsWith(":minus")?"−":id.endsWith(":plus")?"+":id.equals("snap")?"吸附 "+(snap?"开":"关"):hit.label();
            c.fitted(label,Face.TEXT,id.contains(":minus")||id.contains(":plus")?26:18,new Rect(r.x()+5,r.y(),r.w()-10,r.h()),active||hot?0xff0b2026:ink,Align.CENTER);
        }
        c.rect(564,1035,792,32,0xd5111a20);
        c.fitted(message.isBlank()?"拖动模块  ·  滚轮缩放  ·  方向键微调  ·  Shift 暂停吸附":message,Face.TEXT,17,new Rect(578,1036,764,29),message.isBlank()?ink:0xffffbd76,Align.CENTER);
    }
    public static void outline(Canvas c,Rect r,int color,float weight){c.rect(r.x(),r.y(),r.w(),weight,color);c.rect(r.x(),r.y()+r.h()-weight,r.w(),weight,color);c.rect(r.x(),r.y(),weight,r.h(),color);c.rect(r.x()+r.w()-weight,r.y(),weight,r.h(),color);}
}
