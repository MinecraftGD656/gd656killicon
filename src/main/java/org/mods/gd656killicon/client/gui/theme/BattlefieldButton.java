package org.mods.gd656killicon.client.gui.theme;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import org.mods.gd656killicon.client.gui.elements.GDButton;

/** Native focus, keyboard and narration with the existing scalable 656 button painter. */
public final class BattlefieldButton extends Button {
    private final GDButton painter;
    public BattlefieldButton(int x,int y,int width,int height,Component text,OnPress action){
        super(x,y,width,height,text,action,DEFAULT_NARRATION);
        painter=new GDButton(x,y,width,height,text,ignored->{});
    }
    @Override protected void renderWidget(GuiGraphics g,int mx,int my,float tick){
        painter.setX(getX());painter.setY(getY());painter.setWidth(width);painter.setHeight(height);painter.active=active;
        if(!painter.getMessage().equals(getMessage()))painter.setMessage(getMessage());
        painter.render(g,isFocused()?getX()+1:mx,isFocused()?getY()+1:my,tick);
    }
}
