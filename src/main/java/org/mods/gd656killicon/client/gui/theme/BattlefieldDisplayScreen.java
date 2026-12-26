package org.mods.gd656killicon.client.gui.theme;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;

/** Display preferences remain reachable from both classic and themed interfaces. */
public final class BattlefieldDisplayScreen extends Screen {
    private final Screen parent;
    public BattlefieldDisplayScreen(Screen parent){super(Component.literal("显示与兼容"));this.parent=parent;}
    @Override protected void init(){
        int w=Math.min(400,width-32),x=(width-w)/2,y=top(),step=step(),h=Math.min(24,step-4);
        addRenderableWidget(new BattlefieldButton(x,y,w,h,switchLabel(),b->switchInterface()));
        addRenderableWidget(new BattlefieldButton(x,y+step,w,h,hudLabel(),b->{BattlefieldAccessibility.personalHud(!BattlefieldAccessibility.personalHud());b.setMessage(hudLabel());}));
        addRenderableWidget(new BattlefieldButton(x,y+step*2,w,h,fontLabel(),b->{var modes=BattlefieldAccessibility.FontMode.values();BattlefieldAccessibility.fontMode(modes[(BattlefieldAccessibility.fontMode().ordinal()+1)%modes.length]);b.setMessage(fontLabel());}));
        var modern=new BattlefieldButton(x,y+step*3,(w-8)/2,h,Component.literal("Modern UI 字体设置"),b->openModernSettings());
        modern.active=net.minecraftforge.fml.ModList.get().isLoaded("modernui");addRenderableWidget(modern);
        addRenderableWidget(new BattlefieldButton(x+(w+8)/2,y+step*3,(w-8)/2,h,Component.literal("选择字体资源包"),b->minecraft.setScreen(new net.minecraft.client.gui.screens.packs.PackSelectionScreen(minecraft.getResourcePackRepository(),packs->{minecraft.options.updateResourcePacks(packs);minecraft.setScreen(this);},minecraft.getResourcePackDirectory(),Component.translatable("resourcePack.title")))));
        addRenderableWidget(new AbstractSliderButton(x,y+step*4,w,h,Component.empty(),(BattlefieldAccessibility.textScale()-.75)/.75){
            {updateMessage();}
            protected void updateMessage(){setMessage(Component.literal("文字大小  "+Math.round((.75+value*.75)*100)+"%"));}
            protected void applyValue(){BattlefieldAccessibility.textScale((float)(.75+value*.75));}
            @Override public void renderWidget(GuiGraphics g,int mx,int my,float tick){
                var label=getMessage();setMessage(Component.empty());super.renderWidget(g,mx,my,tick);setMessage(label);
                BattlefieldUiTheme.centered(g,label,getX()+width/2,getY()+(height-BattlefieldUiTheme.textHeight())/2,BattlefieldUiTheme.palette().text());
            }
        });
        addRenderableWidget(new BattlefieldButton(x,y+step*6,(w-8)/2,h,Component.literal("重置文字大小"),b->{BattlefieldAccessibility.textScale(1);rebuildWidgets();}));
        addRenderableWidget(new BattlefieldButton(x+(w+8)/2,y+step*6,(w-8)/2,h,Component.literal("配置键：").append(org.mods.gd656killicon.client.KeyBindings.OPEN_CONFIG.getTranslatedKeyMessage()),b->minecraft.setScreen(new net.minecraft.client.gui.screens.controls.KeyBindsScreen(this,minecraft.options))));
        addRenderableWidget(new BattlefieldButton(x,y+step*7,(w-8)/2,h,Component.literal("菜单背景"),b->minecraft.setScreen(new BattlefieldBackgroundScreen(this))));
        addRenderableWidget(new BattlefieldButton(x+(w+8)/2,y+step*7,(w-8)/2,h,Component.literal("完成"),b->onClose()));
    }
    private int top(){return Math.max(26,(height-260)/2);}
    private int step(){return Math.min(32,(height-top()-4)/8);}
    private Component fontLabel(){return Component.literal("界面字体："+BattlefieldAccessibility.fontMode().label);}
    private void openModernSettings(){
        net.minecraftforge.fml.ModList.get().getModContainerById("modernui").flatMap(mod->mod.getCustomExtension(net.minecraftforge.client.ConfigScreenHandler.ConfigScreenFactory.class)).ifPresent(factory->minecraft.setScreen(factory.screenFunction().apply(minecraft,this)));
    }
    public static Component switchLabel(){return Component.literal(BattlefieldAccessibility.classic()?"切换为新UI":"切换为原版经典界面");}
    public static void switchInterface(){
        BattlefieldAccessibility.classic(!BattlefieldAccessibility.classic());
        var mc=net.minecraft.client.Minecraft.getInstance();
        mc.setScreen(mc.level==null?new TitleScreen():BattlefieldAccessibility.classic()?new org.mods.gd656killicon.client.gui.MainConfigScreen(null):new org.mods.gd656killicon.client.gui.theme.lobby.BattlefieldLobbyScreen(null,org.mods.gd656killicon.client.gui.theme.lobby.BattlefieldLobbyLayout.Section.SETTINGS));
    }
    private Component hudLabel(){return Component.literal("个人 HUD："+(BattlefieldAccessibility.personalHud()?"656":"原版 Minecraft"));}
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        BattlefieldUiTheme.background(g,width,height);BattlefieldUiTheme.centered(g,title,width/2,8,0xffeeeeee);super.render(g,mx,my,partial);
        BattlefieldTextRenderer.draw(g,BattlefieldUiTheme.current(),org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.Face.TEXT,10,"文字预览  656 / 配装 / 123456789",width/2,top()+step()*5+3,0xffeeeeee,org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.Align.CENTER);
    }
    @Override public void onClose(){minecraft.setScreen(parent);}
}
