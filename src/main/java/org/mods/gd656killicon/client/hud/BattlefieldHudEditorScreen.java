package org.mods.gd656killicon.client.hud;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import org.mods.gd656killicon.client.gui.theme.*;
import static org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.*;
import static org.mods.gd656killicon.client.gui.theme.BattlefieldPovLayout.*;
import static org.mods.gd656killicon.client.hud.BattlefieldHudConfig.*;
import org.mods.gd656killicon.client.hud.BattlefieldHudConfig.Module;

/** Fullscreen editor; the world and native map keep rendering while the local draft is edited. */
public final class BattlefieldHudEditorScreen extends Screen {
    private final Screen parent;
    private Module selected=Module.MINIMAP;
    private boolean started,finished,panel=true,snap=true,dragging,typing;
    private float dragX,dragY,scale,ox,oy;
    private Rect shownMap;
    private String hex="",message="";
    private final List<Control> controls=new ArrayList<>();
    public BattlefieldHudEditorScreen(Screen parent){super(Component.literal("HUD 自定义"));this.parent=parent;}
    @Override protected void init(){
        if(!started){BattlefieldHud.beginEdit();started=true;message=BattlefieldHud.error();}
        var viewport=BattlefieldHud.viewport(width,height);scale=viewport.scale();ox=viewport.offsetX();oy=viewport.offsetY();
        rebuild();
    }
    private void rebuild(){
        clearWidgets();controls.clear();
        for(var hit:BattlefieldHudEditorLayout.controls(panel,selected)){
            var button=new Control(hit);controls.add(button);addRenderableWidget(button);
        }
    }
    private Theme theme(){return BattlefieldUiTheme.current();}
    private Setting value(){return BattlefieldHud.setting(theme(),selected);}
    private void set(Setting value){BattlefieldHud.set(theme(),selected,value);message="";}
    private void action(String id){
        if(id.startsWith("module:")){selected=Module.valueOf(id.substring(7));typing=false;rebuild();return;}
        if(id.equals("theme")){typing=false;BattlefieldUiTheme.cycle();return;}
        if(id.equals("panel")){panel=!panel;typing=false;rebuild();return;}
        if(id.equals("save")){save();return;}
        if(id.equals("cancel")){onClose();return;}
        if(id.equals("snap")){snap=!snap;return;}
        if(id.equals("reset")){set(Setting.DEFAULT);return;}
        if(id.equals("resetTheme")){BattlefieldHud.reset(theme());message="当前主题已恢复默认；保存后保留";return;}
        if(id.equals("hex")){typing=true;hex=value().frameColor()<0?"":String.format(Locale.ROOT,"%06X",value().frameColor());return;}
        if(id.equals("color:theme")){typing=false;set(value().color(-1));return;}
        if(id.startsWith("color:")){typing=false;set(value().color(BattlefieldHudEditorLayout.COLORS[Integer.parseInt(id.substring(6))]));return;}
        String[] part=id.split(":");float delta=part[1].equals("plus")?.05f:-.05f;Setting v=value();
        set(switch(part[0]){case "scale"->v.zoom(v.scale()+delta);case "chatWidth"->v.chat(v.chatWidth()+delta,v.chatHeight(),v.chatFontScale());case "chatHeight"->v.chat(v.chatWidth(),v.chatHeight()+delta,v.chatFontScale());case "chatFont"->v.chat(v.chatWidth(),v.chatHeight(),v.chatFontScale()+delta);case "background"->v.opacity(v.backgroundOpacity()+delta,v.frameOpacity(),v.contentOpacity());case "frame"->v.opacity(v.backgroundOpacity(),v.frameOpacity()+delta,v.contentOpacity());case "content"->v.opacity(v.backgroundOpacity(),v.frameOpacity(),v.contentOpacity()+delta);default->v;});
    }
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float partialTick){
        if(minecraft.level==null){g.fill(0,0,width,height,theme()==Theme.BF2042?0xff0e272c:0xff1a242a);}
        if(org.mods.gd656killicon.client.downed.DownedClient.active())org.mods.gd656killicon.client.downed.DownedClient.render(g);
        g.pose().pushPose();g.pose().translate(ox,oy,0);g.pose().scale(scale,scale,1);
        var canvas=new BattlefieldPovOverlay.GameCanvas(g,theme());
        shownMap=canvas.mapVisible()?canvas.mapBounds(theme()):null;
        float mx=(mouseX-ox)/scale,my=(mouseY-oy)/scale;
        if(minecraft.level==null){
            Rect map=BattlefieldHud.transform(theme(),Module.MINIMAP).rect();canvas.rect(map.x(),map.y(),map.w(),map.h(),BattlefieldHud.background(theme(),Module.MINIMAP,0xdd0b171c));
            canvas.fitted("进入世界显示地形",Face.TEXT,18,new Rect(map.x()+12,map.y()+map.h()/2-15,map.w()-24,30),0xffa9b9be,Align.CENTER);
            BattlefieldPovLayout.render(canvas,theme(),preview());
            BattlefieldCompassLayout.render(canvas.module(theme(),Module.COMPASS),theme(),45);
        }
        for(Module module:Module.values()){
            Rect r=moduleRect(module);boolean chosen=module==selected;
            BattlefieldHudTilt.outline(canvas,theme(),module,r,chosen?0xfff2d47b:0x607f9a9f,chosen?2:1);
            if(chosen)canvas.text(module.label,Face.TEXT,15,r.x()+3,Math.max(128,r.y()-19),0xfff2d47b,Align.LEFT);
        }
        if(dragging){canvas.line(960,128,960,1030,1,0x607ad0c5);canvas.line(24,540,1896,540,1,0x607ad0c5);}
        String hover="";for(Control button:controls)if(BattlefieldHudEditorLayout.inside(button.hit.box(),mx,my)||button.isFocused())hover=button.hit.id();
        BattlefieldHudEditorLayout.render(canvas,theme(),selected,value(),panel,snap,hex,typing,message,hover);
        g.pose().popPose();super.render(g,mouseX,mouseY,partialTick);
    }
    @Override public boolean mouseClicked(double mouseX,double mouseY,int button){
        if(super.mouseClicked(mouseX,mouseY,button))return true;
        if(button!=0)return false;
        float x=((float)mouseX-ox)/scale,y=((float)mouseY-oy)/scale;
        if(panel&&BattlefieldHudEditorLayout.inside(new Rect(714,407,484,selected==Module.CHAT?575:428),x,y))return true;
        // Small modules win overlapping bounds; the top tabs always offer an explicit selection.
        Module pick=null;float area=Float.MAX_VALUE;
        for(Module module:Module.values()){Rect r=moduleRect(module);if(BattlefieldHudTilt.inside(theme(),module,r,x,y)&&r.w()*r.h()<area){pick=module;area=r.w()*r.h();}}
        if(pick==null)return false;
        selected=pick;rebuild();Rect r=moduleRect(selected);dragX=x-r.x();dragY=BattlefieldHudTilt.inverseY(BattlefieldHudTilt.shear(theme(),selected),r,x,y)-r.y();dragging=true;typing=false;setFocused(null);return true;
    }
    private Rect moduleRect(Module module){return module==Module.MINIMAP&&shownMap!=null?shownMap:BattlefieldHud.transform(theme(),module).rect();}
    @Override public boolean mouseDragged(double mouseX,double mouseY,int button,double dx,double dy){
        if(!dragging||button!=0)return super.mouseDragged(mouseX,mouseY,button,dx,dy);
        float rise=BattlefieldHudTilt.shear(theme(),selected)*(dragX-moduleRect(selected).w()/2);
        set(BattlefieldHud.move(theme(),selected,((float)mouseX-ox)/scale-dragX,((float)mouseY-oy)/scale-dragY-rise,snap&&!hasShiftDown()));return true;
    }
    @Override public boolean mouseReleased(double x,double y,int button){boolean was=dragging;dragging=false;return super.mouseReleased(x,y,button)||was;}
    @Override public boolean mouseScrolled(double x,double y,double amount){set(value().zoom(value().scale()+(amount>0?.05f:-.05f)));return true;}
    @Override public boolean charTyped(char ch,int modifiers){
        if(!typing)return super.charTyped(ch,modifiers);
        if(Character.digit(ch,16)>=0&&hex.length()<6){hex+=Character.toUpperCase(ch);if(hex.length()==6)set(value().color(Integer.parseInt(hex,16)));}return true;
    }
    @Override public boolean keyPressed(int key,int scan,int modifiers){
        if(typing){
            if(key==GLFW.GLFW_KEY_BACKSPACE){if(!hex.isEmpty())hex=hex.substring(0,hex.length()-1);return true;}
            if(key==GLFW.GLFW_KEY_ENTER||key==GLFW.GLFW_KEY_KP_ENTER){typing=false;if(hex.length()!=6)message="颜色使用六位十六进制，例如 34FFE1";return true;}
            if(key==GLFW.GLFW_KEY_ESCAPE){typing=false;return true;}
        }
        if(key==GLFW.GLFW_KEY_F6){action("theme");return true;}
        if(key==GLFW.GLFW_KEY_H){action("panel");return true;}
        if(key==GLFW.GLFW_KEY_S&&hasControlDown()){save();return true;}
        if(key==GLFW.GLFW_KEY_EQUAL||key==GLFW.GLFW_KEY_KP_ADD){action("scale:plus");return true;}
        if(key==GLFW.GLFW_KEY_MINUS||key==GLFW.GLFW_KEY_KP_SUBTRACT){action("scale:minus");return true;}
        int dx=key==GLFW.GLFW_KEY_LEFT?-1:key==GLFW.GLFW_KEY_RIGHT?1:0,dy=key==GLFW.GLFW_KEY_UP?-1:key==GLFW.GLFW_KEY_DOWN?1:0;
        if(dx!=0||dy!=0){Rect r=BattlefieldHud.transform(theme(),selected).rect();float step=hasShiftDown()?10:1;set(BattlefieldHud.move(theme(),selected,r.x()+dx*step,r.y()+dy*step,false));return true;}
        return super.keyPressed(key,scan,modifiers);
    }
    private void save(){try{BattlefieldHud.save();finished=true;minecraft.setScreen(parent);}catch(IOException e){message=e.getMessage();}}
    @Override public void onClose(){BattlefieldHud.cancel();finished=true;minecraft.setScreen(parent);}
    @Override public void removed(){if(!finished)BattlefieldHud.cancel();}
    @Override public boolean isPauseScreen(){return false;}
    private final class Control extends Button {
        final BattlefieldHudEditorLayout.Hit hit;
        Control(BattlefieldHudEditorLayout.Hit hit){super(Math.round(ox+hit.box().x()*scale),Math.round(oy+hit.box().y()*scale),Math.max(1,Math.round(hit.box().w()*scale)),Math.max(1,Math.round(hit.box().h()*scale)),Component.literal(hit.label()),b->action(hit.id()),DEFAULT_NARRATION);this.hit=hit;}
        @Override protected void renderWidget(GuiGraphics g,int x,int y,float partialTick){}
    }
    private static Data preview(){
        var slots=new ArrayList<Slot>();for(int i=0;i<9;i++)slots.add(new Slot(i,i==0?"M4A1":"",i<2?1:0,i>1,i==0));
        var match=new Match("CONQUEST","", "剩余 29:21",new Gauge(871,1000,""),new Gauge(857,1000,""),List.of(new Objective("A","中央庭院",Camp.A,Camp.NEUTRAL,100,ProgressKind.CAPTURE_AXIS,2,0),new Objective("B","缺口",Camp.B,Camp.A,65,ProgressKind.CAPTURE_AXIS,1,2)),true,false);
        return new Data("PLAYER",20,20,20,10,slots,new Weapon("M4A1","31","186","AUTO",false),match,true,"B",List.of(new Member("ALPHA","assault",20f,20f,false),new Member("BRAVO","support",14f,20f,false)),"A",false,-1);
    }
}
