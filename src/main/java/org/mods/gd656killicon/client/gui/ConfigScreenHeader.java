package org.mods.gd656killicon.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import org.mods.gd656killicon.client.gui.theme.BattlefieldUiTheme;
import org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.Theme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import org.mods.gd656killicon.client.config.ConfigManager;
import org.mods.gd656killicon.client.gui.elements.GDButton;
import org.mods.gd656killicon.client.gui.elements.GDRowRenderer;
import org.mods.gd656killicon.client.gui.tabs.*;

import java.util.ArrayList;
import java.util.List;

import static org.mods.gd656killicon.client.gui.GuiConstants.*;

/**
 * Handles the rendering and logic for the configuration screen header.
 * Designed to be reusable and distinct from the main screen logic.
 */
public class ConfigScreenHeader {
    
    private final Minecraft minecraft;
    private final Component title;
    private final Component subtitle;
    
    private long openTime;
    private long lastRenderTime;
    
    private int splitPoint;     private double scrollX;
    private double targetScrollX;
    private double maxScroll;
    private boolean isDragging;
    private boolean isPressed;
    private double lastMouseX;
    
    private final List<Tab> tabs = new ArrayList<>();
    private Tab selectedTab;

    private GDButton saveExitButton;
    private int themeButtonX;

    private ConfigTabContent overrideContent;

    public ConfigScreenHeader() {
        this.minecraft = Minecraft.getInstance();
        this.title = Component.translatable("gd656killicon.client.gui.config.title");
        this.subtitle = Component.translatable("gd656killicon.client.gui.config.subtitle");
        this.openTime = System.currentTimeMillis();
        this.lastRenderTime = System.currentTimeMillis();
        
        initTabs();
    }

    private void initTabs() {
        tabs.add(new Tab(new HomeTab(minecraft)));
        tabs.add(new Tab(new GlobalConfigTab(minecraft)));
        
        PresetConfigTab presetTab = new PresetConfigTab(minecraft);
        presetTab.setHeader(this);
        tabs.add(new Tab(presetTab));
        
        tabs.add(new Tab(new ScoreboardTab(minecraft)));
        tabs.add(new Tab(new HelpTab(minecraft)));
        
        if (!tabs.isEmpty()) {
            selectedTab = tabs.get(0);
            selectedTab.isSelected = true;
        }
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && mouseY >= 0 && mouseY < HEADER_HEIGHT && mouseX >= themeButtonX) {
            BattlefieldUiTheme.cycle(); return true;
        }
        if (saveExitButton != null && overrideContent == null && saveExitButton.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }

        if (button == 0 && mouseX > splitPoint && mouseX < themeButtonX && mouseY <= HEADER_HEIGHT + HEADER_CLICK_ZONE) {
            double localMouseX = mouseX - splitPoint + scrollX;
            
            for (Tab tab : tabs) {
                if (localMouseX >= tab.x && localMouseX <= tab.x + tab.width && mouseY >= tab.finalY && mouseY <= tab.finalY + tab.height) {
                    if (selectedTab != tab) {
                        selectedTab.isSelected = false;
                        selectedTab = tab;
                        selectedTab.isSelected = true;
                        selectedTab.content.onTabOpen();
                        overrideContent = null;                     }
                    isDragging = false;
                    isPressed = true;
                    lastMouseX = mouseX;
                    return true;
                }
            }
            
            isDragging = false;
            isPressed = true;
            lastMouseX = mouseX;
            return true;
        }
        return false;
    }

    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        isDragging = false;
        isPressed = false;
        return false;
    }

    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (isDragging) {
            targetScrollX -= dragX;
            scrollX = targetScrollX;
            clampScroll();
            return true;
        }

        if (isPressed && mouseY <= HEADER_HEIGHT + HEADER_SCROLL_ZONE && mouseX > splitPoint) {
            isDragging = true;
            targetScrollX -= dragX;
            scrollX = targetScrollX;
            clampScroll();
            return true;
        }
        return false;
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (mouseX > splitPoint && mouseY <= HEADER_HEIGHT + HEADER_SCROLL_ZONE) {
            targetScrollX -= delta * SCROLL_AMOUNT;
            clampScroll();
            return true;
        }
        return false;
    }

    private void clampScroll() {
        targetScrollX = Mth.clamp(targetScrollX, 0, maxScroll);
        if (isDragging) {
            scrollX = targetScrollX;
        }
    }

    public void render(GuiGraphics g, int screenWidth, int mouseX, int mouseY, float partialTick) {
        long now=System.currentTimeMillis();
        float dt=Math.min(.1f,(now-lastRenderTime)/1000f); lastRenderTime=now;
        var active=getSelectedTabContent();
        if(active!=null) active.updateLayout(screenWidth,org.mods.gd656killicon.client.gui.theme.BattlefieldPageViewport.contentHeight());
        calculateLayout(screenWidth); updateScroll(dt); updateFooterButtons(screenWidth,org.mods.gd656killicon.client.gui.theme.BattlefieldPageViewport.contentHeight());
        var p=BattlefieldUiTheme.palette();
        // Original tabs and their callbacks stay attached to the same content objects.
        g.fill(0,0,screenWidth,HEADER_HEIGHT,p.header());
        g.fill(0,HEADER_HEIGHT,screenWidth,HEADER_HEIGHT+1,p.line());
        BattlefieldUiTheme.drawText(g,"GD656 KILLICON",8,4,p.text());
        g.pose().pushPose();g.pose().translate(8,16,0);g.pose().scale(.6f,.6f,1);
        BattlefieldUiTheme.drawText(g,subtitle.getString(),0,0,p.muted());g.pose().popPose();
        org.mods.gd656killicon.client.gui.theme.BattlefieldGuiClip.enable(g,splitPoint,0,themeButtonX-3,HEADER_HEIGHT+1);
        g.pose().pushPose();g.pose().translate(splitPoint-scrollX,0,0);
        double local=mouseX-splitPoint+scrollX;
        for(Tab tab:tabs) {
            boolean selected=tab==selectedTab;
            boolean hovered=mouseX<themeButtonX && local>=tab.x && local<tab.x+tab.width && mouseY<HEADER_HEIGHT;
            BattlefieldUiTheme.tab(g,tab.x,0,tab.width,HEADER_HEIGHT,selected,hovered);
            int color=selected && BattlefieldUiTheme.current()!=Theme.BF6?p.onSelection():selected?p.text():p.muted();
            BattlefieldUiTheme.centered(g,tab.content.getTitle().getString(),tab.x+tab.width/2,8,color);
        }
        g.pose().popPose();g.disableScissor();
        boolean over=mouseX>=themeButtonX && mouseY<HEADER_HEIGHT;
        BattlefieldUiTheme.button(g,themeButtonX,3,screenWidth-themeButtonX-4,HEADER_HEIGHT-6,over,true);
        BattlefieldUiTheme.centered(g,BattlefieldUiTheme.label()+" · F6",themeButtonX+(screenWidth-themeButtonX-4)/2,8,over?p.onSelection():p.text());
        if(saveExitButton!=null && overrideContent==null) saveExitButton.render(g,mouseX,mouseY,partialTick);
        renderRegionBorders(g,screenWidth,org.mods.gd656killicon.client.gui.theme.BattlefieldPageViewport.contentHeight());
    }

    private void updateFooterButtons(int screenWidth, int screenHeight) {
        int area1Right = (screenWidth - 2 * DEFAULT_PADDING) / 3 + DEFAULT_PADDING;
        int x = DEFAULT_PADDING;
        int y = screenHeight - DEFAULT_PADDING - ROW_HEADER_HEIGHT;
        int width = area1Right - DEFAULT_PADDING;
        int height = ROW_HEADER_HEIGHT;
        if (getSelectedTabContent() instanceof ScoreboardTab) width = (width - 4) / 2;

        ConfigTabContent activeTab = getSelectedTabContent();
        if (activeTab != null) {
            float offset = activeTab.getSidebarOffset();
            x += (int)offset;
        }

        if (saveExitButton == null) {
            saveExitButton = new GDButton(x, y, width, height, Component.translatable("gd656killicon.client.gui.config.button.save_and_exit"), (btn) -> {
                ConfigManager.saveChanges();
                if (minecraft.screen != null) {
                    minecraft.screen.onClose();
                }
            });
        }
        
        saveExitButton.setX(x);
        saveExitButton.setY(y);
        saveExitButton.setWidth(width);
        saveExitButton.setHeight(height);
    }
    
    private void renderRegionBorders(GuiGraphics guiGraphics, int screenWidth, int screenHeight) {
        int goldBarBottom = HEADER_HEIGHT + GOLD_BAR_HEIGHT;
        
        int area1Right = (screenWidth - 2 * DEFAULT_PADDING) / 3 + DEFAULT_PADDING;
        
        int area1Bottom;
        float sidebarOffset = 0;
        boolean isSidebarFloating = false;
        
        ConfigTabContent activeTab = getSelectedTabContent();
        if (activeTab != null) {
            area1Bottom = activeTab.getArea1Bottom();
            sidebarOffset = activeTab.getSidebarOffset();
            isSidebarFloating = activeTab.isSidebarFloating();
        } else {
            area1Bottom = goldBarBottom + DEFAULT_PADDING + AREA1_BOTTOM_OFFSET;
        }
        
        int area4Top = screenHeight - DEFAULT_PADDING - REGION_4_HEIGHT;
        
        int translucentGray = BattlefieldUiTheme.palette().line();
        
        int sideX1 = DEFAULT_PADDING + (int)sidebarOffset;
        int sideX2 = area1Right + (int)sidebarOffset;
        
        drawBorderRect(guiGraphics, sideX1, goldBarBottom + DEFAULT_PADDING, sideX2, area1Bottom, translucentGray);
        
        int area2X1 = isSidebarFloating ? DEFAULT_PADDING : (area1Right + DEFAULT_PADDING);
        int area2Top = goldBarBottom + DEFAULT_PADDING;
        if (activeTab instanceof ElementConfigContent elementContent && elementContent.isKillIconElement()) {
            area2Top += elementContent.getSecondaryTabHeight();
            drawBorderRectNoTop(guiGraphics, area2X1, area2Top, screenWidth - DEFAULT_PADDING, screenHeight - DEFAULT_PADDING, translucentGray);
        } else {
            drawBorderRect(guiGraphics, area2X1, area2Top, screenWidth - DEFAULT_PADDING, screenHeight - DEFAULT_PADDING, translucentGray);
        }
        
        drawBorderRect(guiGraphics, sideX1, area1Bottom + DEFAULT_PADDING, sideX2, area4Top - DEFAULT_PADDING, translucentGray);
        
        drawBorderRect(guiGraphics, sideX1, area4Top, sideX2, screenHeight - DEFAULT_PADDING, translucentGray);
    }
    
    private void drawBorderRect(GuiGraphics guiGraphics, int x1, int y1, int x2, int y2, int color) {
        org.mods.gd656killicon.client.gui.theme.BattlefieldRectStroke.hairline(guiGraphics, x1, y1, x2 - x1, y2 - y1, color);
    }

    private void drawBorderRectNoTop(GuiGraphics guiGraphics, int x1, int y1, int x2, int y2, int color) {
        org.mods.gd656killicon.client.gui.theme.BattlefieldRectStroke.stroke(guiGraphics, x1, y1, x2 - x1, y2 - y1, color,
            org.mods.gd656killicon.client.gui.theme.BattlefieldRectStroke.HAIRLINE_SCREEN_PX,
            org.mods.gd656killicon.client.gui.theme.BattlefieldRectStroke.EDGE_ALL
                & ~org.mods.gd656killicon.client.gui.theme.BattlefieldRectStroke.EDGE_TOP);
    }


    private void updateScroll(float dt) {
        if (!isDragging) {
            double diff = targetScrollX - scrollX;
            if (Math.abs(diff) < 0.1) {
                scrollX = targetScrollX;
            } else {
                scrollX += diff * SCROLL_SMOOTHING * dt;
            }
        }
    }

    private void calculateLayout(int screenWidth) {
        splitPoint=Math.min(130,Math.max(104,screenWidth/5));
        themeButtonX=screenWidth-76;
        int currentX=0;
        for(Tab tab:tabs) {
            tab.width=BattlefieldUiTheme.textWidth(tab.content.getTitle())+20;
            tab.x=currentX;tab.finalY=0;tab.height=HEADER_HEIGHT;
            currentX+=tab.width+TAB_SPACING;
        }
        maxScroll=Math.max(0,currentX-(themeButtonX-splitPoint-3));
        targetScrollX=Math.min(targetScrollX,maxScroll);scrollX=Math.min(scrollX,maxScroll);
    }

    public void setSelectedTab(int index) {
        if (index >= 0 && index < tabs.size()) {
            Tab tab = tabs.get(index);
            if (selectedTab != tab) {
                if (selectedTab != null) selectedTab.isSelected = false;
                selectedTab = tab;
                selectedTab.isSelected = true;
                selectedTab.content.onTabOpen();
            }
        }
    }

    public int getTabCount() {
        return tabs.size();
    }

    public ConfigTabContent getTabContent(int index) {
        return (index >= 0 && index < tabs.size()) ? tabs.get(index).content : null;
    }

    public ConfigTabContent getSelectedTabContent() {
        if (overrideContent != null) return overrideContent;
        return selectedTab != null ? selectedTab.content : null;
    }

    public void setOverrideContent(ConfigTabContent content) {
        this.overrideContent = content;
        if (content != null) {
            content.onTabOpen();
        }
    }
    
    public void resetAnimation() {
        openTime = System.currentTimeMillis();
        lastRenderTime = System.currentTimeMillis();
        for (Tab tab : tabs) {
            tab.selectionProgress = 0.0f;
            tab.hoverProgress = 0.0f;
        }
    }

    private static class Tab {
        ConfigTabContent content;
        int x, width, height;
        int finalY;
        boolean isSelected = false;
        float selectionProgress = 0.0f;
        float hoverProgress = 0.0f;
        
        public Tab(ConfigTabContent content) {
            this.content = content;
        }
    }
}
