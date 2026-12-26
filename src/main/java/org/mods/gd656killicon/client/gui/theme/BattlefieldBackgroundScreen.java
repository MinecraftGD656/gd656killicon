package org.mods.gd656killicon.client.gui.theme;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.Util;
import java.util.List;

/** A plain local-file list, following the resource-pack folder workflow. */
public final class BattlefieldBackgroundScreen extends Screen {
    private final Screen parent;private int offset;
    public BattlefieldBackgroundScreen(Screen parent){super(Component.literal("菜单背景"));this.parent=parent;}
    @Override protected void init(){BattlefieldMenuBackgrounds.refresh();buildList();}
    private int rows(){return Math.max(1,(height-132)/28);}
    private void buildList(){
        clearWidgets();List<String> files=BattlefieldMenuBackgrounds.files();offset=Math.max(0,Math.min(offset,Math.max(0,files.size()-rows())));
        int width=Math.min(500,this.width-32),x=(this.width-width)/2;
        for(int i=0;i<rows()&&i+offset<files.size();i++){
            String name=files.get(i+offset);boolean selected=name.equals(BattlefieldMenuBackgrounds.selected());
            addRenderableWidget(new BattlefieldButton(x,64+i*28,width,24,Component.literal((selected?"已启用  ":"")+name),button->{BattlefieldMenuBackgrounds.select(name);buildList();}));
        }
        int bottom=height-60,part=(width-16)/3;
        addRenderableWidget(new BattlefieldButton(x,bottom,part,22,Component.literal("打开文件夹"),button->Util.getPlatform().openFile(BattlefieldMenuBackgrounds.directory().toFile())));
        addRenderableWidget(new BattlefieldButton(x+part+8,bottom,part,22,Component.literal("刷新"),button->{BattlefieldMenuBackgrounds.refresh();buildList();}));
        addRenderableWidget(new BattlefieldButton(x+(part+8)*2,bottom,part,22,Component.literal("恢复默认"),button->{BattlefieldMenuBackgrounds.select("");buildList();}));
        addRenderableWidget(new BattlefieldButton(x,height-30,width,22,Component.literal("完成"),button->onClose()));
    }
    @Override public boolean mouseScrolled(double x,double y,double delta){offset+=(delta<0?1:-1);buildList();return true;}
    @Override public void render(GuiGraphics g,int x,int y,float partial){
        BattlefieldUiTheme.background(g,width,height);BattlefieldUiTheme.centered(g,title,width/2,14,0xffeeeeee);
        BattlefieldUiTheme.centered(g,"将 PNG / JPG 放入文件夹，刷新后选择启用",width/2,34,BattlefieldUiTheme.palette().muted());
        if(BattlefieldMenuBackgrounds.files().isEmpty())BattlefieldUiTheme.centered(g,"文件夹里还没有背景图片",width/2,height/2,0xffeeeeee);
        if(!BattlefieldMenuBackgrounds.status().isEmpty())BattlefieldUiTheme.centered(g,BattlefieldMenuBackgrounds.status(),width/2,height-78,0xffffba86);
        super.render(g,x,y,partial);
    }
    @Override public void onClose(){minecraft.setScreen(parent);}
}
