package org.mods.gd656killicon.client.gui.elements;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.mods.gd656killicon.client.gui.GuiConstants;
import org.mods.gd656killicon.client.gui.theme.BattlefieldUiTheme;

import java.util.function.Consumer;

/**
 * 自定义按钮类，具有悬停动画效果。
 */
public class GDButton {
    private int x, y, width, height;
    private Component message;
    private final Consumer<GDButton> onPress;
    private final Minecraft minecraft;
    private int textColor = GuiConstants.COLOR_WHITE;
    public boolean active = true;

    private GDTextRenderer textRenderer;

    public GDButton(int x, int y, int width, int height, Component message, Consumer<GDButton> onPress) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.message = message;
        this.onPress = onPress;
        this.minecraft = Minecraft.getInstance();
        
        int textY = y + (height - 9) / 2;
        this.textRenderer = new GDTextRenderer(message.getString(), x + 4, textY, x + width - 4, textY + 9, 1.0f, textColor, false);
        this.textRenderer.setCentered(true);
    }

    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        updateTextRendererBounds();
        boolean hovered = mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
        BattlefieldUiTheme.button(guiGraphics,x,y,width,height,hovered,active);
        int color = hovered && active ? BattlefieldUiTheme.palette().onSelection()
            : !active && textColor == GuiConstants.COLOR_WHITE ? BattlefieldUiTheme.palette().muted()
            : BattlefieldUiTheme.textColor(textColor);
        // Native refresh feedback deliberately disables this button while showing a
        // status message. Preserve its explicit state color and long-label scrolling.
        textRenderer.setOverrideColor(color);
        textRenderer.render(guiGraphics,partialTick);
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (active && button == 0 && mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height) {
            this.onPress.accept(this);
            return true;
        }
        return false;
    }

    public void setX(int x) { 
        this.x = x; 
        updateTextRendererBounds();
    }
    
    public void setY(int y) { 
        this.y = y; 
        updateTextRendererBounds();
    }
    
    public void setWidth(int width) { 
        this.width = width; 
        updateTextRendererBounds();
    }
    
    public void setHeight(int height) { 
        this.height = height; 
        updateTextRendererBounds();
    }
    
    public void setMessage(Component message) { 
        this.message = message; 
        if (textRenderer != null) {
            textRenderer.setText(message.getString());
        }
    }
    
    public void setTextColor(int color) { 
        this.textColor = color; 
        if (textRenderer != null) {
            textRenderer.setColor(color);
        }
    }
    
    private void updateTextRendererBounds() {
        if (textRenderer != null) {
            float scale=Math.min(1f,Math.max(1,height-4)/(float)BattlefieldUiTheme.textHeight());
            int textHeight=Math.max(1,(int)Math.ceil(BattlefieldUiTheme.textHeight()*scale));
            int textY = y + (height - textHeight) / 2;
            textRenderer.setX1(x + 4);
            textRenderer.setY1(textY);
            textRenderer.setX2(x + width - 4);
            textRenderer.setY2(textY + textHeight);
            textRenderer.setFontSize(scale);
        }
    }
    
    public int getX() { return x; }
    public int getY() { return y; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public Component getMessage() { return message; }
}
