package org.mods.gd656killicon.client.profile;

import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import org.mods.gd656killicon.client.gui.theme.*;
import org.mods.gd656killicon.profile.*;
import static org.mods.gd656killicon.client.gui.theme.BattlefieldPovLayout.Rect;
import static org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.*;

/** Embedded profile editor. Draft values survive theme switches; acknowledgement commits the view. */
public final class ProfileScreen extends Screen {
    private final Screen parent;
    private EditBox name;
    private Button edit,refresh,save,cancel,importImage,hud;
    private Button previous,next;
    private final java.util.Map<ProfileLayout.Section,Button> tabs=new java.util.EnumMap<>(ProfileLayout.Section.class);
    private ProfileLayout.Section section=ProfileLayout.Section.OVERVIEW;
    private int page;
    private boolean editing;
    private int savedRevision;
    private String message="";
    private float viewScale=1f,viewOffX=0f,viewOffY=0f;
    public ProfileScreen(Screen parent){super(Component.literal("个人档案"));this.parent=parent;}
    /** 以 960×450 逻辑画布等比铺满窗口：内嵌（大厅页面）时尺寸本就是 960×450，缩放为 1；独立打开时按窗口分辨率等比缩放。 */
    private void updateViewport(){float s=Math.min(width/960f,height/450f);viewScale=s>0?s:1f;viewOffX=(width-960f*viewScale)/2f;viewOffY=(height-450f*viewScale)/2f;}
    private double toViewX(double x){return (x-viewOffX)/viewScale;}
    private double toViewY(double y){return (y-viewOffY)/viewScale;}
    @Override protected void init(){
        String draft=name==null?null:name.getValue();savedRevision=ProfileClient.savedRevision();
        name=new EditBox(font,374,208,500,19,Component.literal("显示 ID"));name.setMaxLength(BattlefieldProfile.MAX_NAME*2);name.setBordered(false);
        name.setValue(draft!=null?draft:ProfileClient.self()==null?"":ProfileClient.self().displayName());addRenderableWidget(name);
        refresh=addRenderableWidget(new ProfileButton(736,12,88,30,"刷新",()->{message="";ProfileClient.refresh();}));
        hud=addRenderableWidget(new ProfileButton(622,12,104,30,"HUD 自定义",()->minecraft.setScreen(new org.mods.gd656killicon.client.hud.BattlefieldHudEditorScreen(minecraft.screen))));
        edit=addRenderableWidget(new ProfileButton(834,12,94,30,"编辑资料",()->{editing=true;resetDraft();updateWidgets();}));
        importImage=addRenderableWidget(new ProfileButton(370,300,292,25,"头像链接与审核",()->minecraft.setScreen(new AvatarScreen(minecraft.screen,false))));
        save=addRenderableWidget(new ProfileButton(370,365,140,28,"保存资料",()->{
            try{String value=ProfileStore.normalizeName(name.getValue());message="";ProfileClient.save(value,new byte[0]);updateWidgets();}
            catch(IllegalArgumentException e){message=e.getMessage();}
        }));
        cancel=addRenderableWidget(new ProfileButton(522,365,140,28,"取消",()->{editing=false;resetDraft();updateWidgets();}));
        tabs.clear();for(var value:ProfileLayout.Section.values()){
            tabs.put(value,addRenderableWidget(new ProfileButton(0,0,120,27,value.label,()->{section=value;page=0;updateWidgets();},()->section==value)));
        }
        previous=addRenderableWidget(new ProfileButton(728,391,88,22,"上一页",()->{page--;updateWidgets();}));
        next=addRenderableWidget(new ProfileButton(828,391,88,22,"下一页",()->{page++;updateWidgets();}));
        updateWidgets();ProfileClient.refresh();
    }
    private void resetDraft(){ProfileClient.dismissEditError();var value=ProfileClient.self();name.setValue(value==null?"":value.displayName());message="";}
    private void updateWidgets(){
        boolean supported=ProfileClient.supported(),pending=ProfileClient.saving();
        name.visible=editing;name.active=false;/* 显示 ID 由服务器锁定：只做展示，不接受点击与键盘输入 */
        name.setTextColor(BattlefieldPovLayout.ink(BattlefieldUiTheme.current()));
        edit.visible=!editing;edit.active=supported&&ProfileClient.loaded();refresh.visible=!editing;refresh.active=supported;
        hud.visible=!editing;
        for(Button b:List.of(save,cancel,importImage)){b.visible=editing;b.active=!pending&&supported;}
        importImage.active=importImage.active&&AvatarClient.supported();
        int pages=ProfileLayout.pages(section,ProfileClient.history());page=Math.max(0,Math.min(page,pages-1));
        previous.visible=next.visible=!editing&&pages>1;previous.active=page>0;next.active=page+1<pages;
        for(var e:tabs.entrySet()){var r=ProfileLayout.sectionBox(BattlefieldUiTheme.current(),e.getKey());var b=e.getValue();b.setX((int)r.x());b.setY((int)r.y());b.setWidth((int)r.w());b.setHeight((int)r.h());b.visible=!editing;}
    }
    @Override public void tick(){
        name.tick();if(savedRevision!=ProfileClient.savedRevision()){savedRevision=ProfileClient.savedRevision();editing=false;resetDraft();message="资料已保存";}
        updateWidgets();
    }
    @Override public void render(GuiGraphics g,int mx,int my,float partialTick){
        String state=!ProfileClient.supported()?"当前服务器尚未提供个人档案，请安装配套服务端组件":ProfileClient.saving()?"正在保存资料":!message.isEmpty()?message:!ProfileClient.error().isEmpty()?ProfileClient.error():ProfileClient.career()==null?"正在读取服务器档案":"";
        updateViewport();
        g.pose().pushPose();g.pose().translate(viewOffX,viewOffY,0);g.pose().scale(viewScale,viewScale,1);
        var canvas=new Canvas(g);ProfileLayout.render(canvas,BattlefieldUiTheme.current(),ProfileClient.self(),ProfileClient.career(),ProfileClient.history(),section,page,editing,state);
        super.render(g,(int)Math.round(toViewX(mx)),(int)Math.round(toViewY(my)),partialTick);
        g.pose().popPose();
    }
    private final class Canvas extends BattlefieldPovOverlay.GameCanvas implements ProfileLayout.Canvas {
        Canvas(GuiGraphics g){super(g,BattlefieldUiTheme.current());}
        public void avatar(BattlefieldProfile.Identity value,Rect box){
            if(value==null)return;
            ProfileClient.avatar(g,value,box);
        }
        public void soldier(Rect box){
            if(minecraft.player==null)return;g.flush();
            net.minecraft.client.gui.screens.inventory.InventoryScreen.renderEntityInInventoryFollowsMouse(g,Math.round(box.x()+box.w()/2),Math.round(box.y()+box.h()),Math.round(box.h()*.46f),20,-8,minecraft.player);
            g.flush();
        }
        public void weapon(String id,Rect box){ProfileMedia.weapon(g,id,box);}
        public void honor(String id,Rect box){ProfileMedia.honor(g,id,box);}
        public String weaponName(String id){return ProfileMedia.weaponName(id);}
        public String honorName(String id){return ProfileMedia.honorName(id);}
    }
    private static final class ProfileButton extends Button {
        private final java.util.function.BooleanSupplier selected;
        ProfileButton(int x,int y,int w,int h,String text,Runnable action){this(x,y,w,h,text,action,()->false);}
        ProfileButton(int x,int y,int w,int h,String text,Runnable action,java.util.function.BooleanSupplier selected){super(x,y,w,h,Component.literal(text),b->action.run(),DEFAULT_NARRATION);this.selected=selected;}
        @Override protected void renderWidget(GuiGraphics g,int x,int y,float tick){
            var c=new BattlefieldPovOverlay.GameCanvas(g,BattlefieldUiTheme.current());
            ProfileLayout.button(c,BattlefieldUiTheme.current(),BattlefieldUiTheme.palette(),getMessage().getString(),new Rect(getX(),getY(),width,height),active,isHoveredOrFocused(),selected.getAsBoolean());
        }
    }
    @Override public boolean mouseClicked(double x,double y,int button){updateViewport();return super.mouseClicked(toViewX(x),toViewY(y),button);}
    @Override public boolean mouseReleased(double x,double y,int button){updateViewport();return super.mouseReleased(toViewX(x),toViewY(y),button);}
    @Override public boolean mouseDragged(double x,double y,int button,double dx,double dy){updateViewport();return super.mouseDragged(toViewX(x),toViewY(y),button,dx/viewScale,dy/viewScale);}
    @Override public boolean mouseScrolled(double x,double y,double delta){updateViewport();return super.mouseScrolled(toViewX(x),toViewY(y),delta);}
    @Override public boolean keyPressed(int key,int scan,int modifiers){if(key==GLFW.GLFW_KEY_F6){BattlefieldUiTheme.cycle();updateWidgets();return true;}return super.keyPressed(key,scan,modifiers);}
    public boolean canLeave(){return ProfileClient.canLeave();}
    @Override public void onClose(){if(!canLeave())return;if(editing){editing=false;resetDraft();updateWidgets();}else minecraft.setScreen(parent);}
    @Override public boolean isPauseScreen(){return false;}
}
