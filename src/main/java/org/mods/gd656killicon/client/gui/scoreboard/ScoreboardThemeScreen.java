package org.mods.gd656killicon.client.gui.scoreboard;

import com.mojang.logging.LogUtils;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.glfw.GLFW;
import org.mods.gd656killicon.client.gui.tabs.ScoreboardTab;
import org.mods.gd656killicon.client.gui.scoreboard.ScoreboardPresentation.SortType;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import static org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.Theme;

/** In-game theme and native display controls; the parent owns the same live data session. */
public final class ScoreboardThemeScreen extends Screen {
    private final BattlefieldScoreboardScreen parent;
    private final Consumer<Theme> selection;
    private Theme selected;
    private SortType selectedSort;
    private boolean ascending;
    private String error="";
    private float panelScale=1,panelLeft,panelTop;
    private final List<Button> sortButtons=new ArrayList<>();
    private static final String[] SORT_NAMES={"姓名","得分","击杀","死亡","助攻","救援","延迟"};
    private static final String[] THEMES={"BATTLEFIELD 6","BATTLEFIELD 2042","BATTLEFIELD 1"};
    public ScoreboardThemeScreen(BattlefieldScoreboardScreen parent,Theme selected,Consumer<Theme> selection) {
        super(Component.literal("计分板样式"));this.parent=parent;this.selected=selected;this.selection=selection;
        selectedSort=parent.currentSort();ascending=parent.currentAscending();
    }
    private ResourceLocation fontId() {
        return ResourceLocation.fromNamespaceAndPath("gd656killicon","scoreboard/"+switch(selected){case BF6->"bf6_text";case BF2042->"bf2042_text";case BF1->"bf1_text";});
    }
    private Component text(String value){return Component.literal(value).withStyle(Style.EMPTY.withFont(fontId()));}
    private Button button(int x,int y,int w,int h,String label,Button.OnPress action) {
        return addRenderableWidget(new Button(Math.round(panelLeft+x*panelScale),Math.round(panelTop+y*panelScale),
            Math.round(w*panelScale),Math.round(h*panelScale),text(label),action,supplier->supplier.get()) {
            @Override public void renderWidget(GuiGraphics g,int mouseX,int mouseY,float partialTick) {
                int accent=selected==Theme.BF2042?0xff49f3df:selected==Theme.BF6?0xff70c9ed:0xffe1e1db;
                g.fill(getX(),getY(),getX()+getWidth(),getY()+getHeight(),isHoveredOrFocused()?0xee2a414b:0xee101d23);
                g.fill(getX(),getY()+getHeight()-1,getX()+getWidth(),getY()+getHeight(),isHoveredOrFocused()?accent:0xff45616c);
                g.pose().pushPose();g.pose().translate(getX()+getWidth()/2f,getY()+getHeight()/2f,0);g.pose().scale(panelScale,panelScale,1);
                g.drawCenteredString(font,getMessage(),0,-8,isHoveredOrFocused()?accent:0xffc8d7dd);g.pose().popPose();
            }
        });
    }
    @Override protected void init() {
        sortButtons.clear();
        panelScale=Math.min(1,Math.min((width-24)/496f,(height-24)/310f));
        panelLeft=(width-496*panelScale)/2;panelTop=(height-310*panelScale)/2+50*panelScale;
        int left=0,top=0;
        for(int i=0;i<3;i++) {
            final int index=i;Theme value=Theme.values()[i];
            button(left+i*168,top,160,38,(value==selected?"• ":"")+THEMES[i],b->choose(Theme.values()[index]));
        }
        for(int i=0;i<SortType.values().length;i++) {
            final int index=i;
            sortButtons.add(button(left+(i%4)*126,top+79+(i/4)*37,118,30,sortLabel(i),b->{
                selectedSort=SortType.values()[index];parent.sortAll(selectedSort,ascending);
                for(int j=0;j<sortButtons.size();j++)sortButtons.get(j).setMessage(text(sortLabel(j)));
            }));
        }
        button(left+3*126,top+116,118,30,ascending?"升序 ↑":"降序 ↓",b->{
            ascending=!ascending;parent.sortAll(selectedSort,ascending);b.setMessage(text(ascending?"升序 ↑":"降序 ↓"));
        });
        button(left,top+170,244,32,ScoreboardTab.isOfflineHidden()?"离线记录：隐藏":"离线记录：显示",b->{
            ScoreboardTab.toggleOfflineVisibility();b.setMessage(text(ScoreboardTab.isOfflineHidden()?"离线记录：隐藏":"离线记录：显示"));
        });
        button(left+252,top+170,244,32,"统计与管理",b->parent.openNativeControls());
        button(158,top+226,180,30,"返回计分板",b->onClose());
    }
    private String sortLabel(int index){return (SortType.values()[index]==selectedSort?"• ":"")+SORT_NAMES[index];}
    private void choose(Theme value) {
        try{ScoreboardThemeSettings.save(value);selected=value;selection.accept(value);minecraft.setScreen(parent);}
        catch(IOException e){error="保存失败，请重试";LogUtils.getLogger().warn("Could not save scoreboard theme",e);}
    }
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float partialTick) {
        if(selected!=ScoreboardThemeSettings.load()){selected=ScoreboardThemeSettings.load();rebuildWidgets();}
        g.fill(0,0,width,height,0xe8061016);
        g.pose().pushPose();g.pose().translate(panelLeft,panelTop,0);g.pose().scale(panelScale,panelScale,1);
        g.drawCenteredString(font,text("计分板样式"),248,-49,0xffdfebee);
        g.drawCenteredString(font,text("点击即时切换 · 1 / 2 / 3 · F6 轮换"),248,-25,0xff94adb6);
        g.drawString(font,text("全部列表排序"),0,53,0xff94adb6,false);
        if(!error.isEmpty())g.drawCenteredString(font,text(error),248,207,0xffff816d);
        g.pose().popPose();
        super.render(g,mouseX,mouseY,partialTick);
    }
    @Override public boolean keyPressed(int key,int scanCode,int modifiers) {
        if(key>=GLFW.GLFW_KEY_1&&key<=GLFW.GLFW_KEY_3){choose(Theme.values()[key-GLFW.GLFW_KEY_1]);return true;}
        if(key==GLFW.GLFW_KEY_F6){choose(Theme.values()[(selected.ordinal()+1)%3]);return true;}
        return super.keyPressed(key,scanCode,modifiers);
    }
    @Override public boolean isPauseScreen(){return false;}
    public Screen getParentScreen(){return parent;}
    @Override public void onClose(){minecraft.setScreen(parent);}
}
