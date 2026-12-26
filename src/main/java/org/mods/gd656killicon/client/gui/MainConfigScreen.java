package org.mods.gd656killicon.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import org.mods.gd656killicon.client.gui.theme.BattlefieldUiTheme;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.Util;
import org.mods.gd656killicon.client.KeyBindings;
import org.mods.gd656killicon.client.config.ClientConfigManager;
import org.mods.gd656killicon.client.config.ConfigManager;
import org.mods.gd656killicon.client.gui.elements.GDButton;
import org.mods.gd656killicon.client.gui.elements.PromptDialog;
import org.mods.gd656killicon.client.gui.tabs.ConfigTabContent;
import org.mods.gd656killicon.client.render.HudElementManager;
import org.mods.gd656killicon.client.render.IHudRenderer;
import java.net.URI;

public class MainConfigScreen extends Screen {
    private final Screen parent;
    private static final ResourceLocation BACKGROUND_TEXTURE = ResourceLocation.fromNamespaceAndPath("minecraft", "textures/block/gilded_blackstone.png");
    private final ConfigScreenHeader header;
    private boolean quickScoreboardMode = false;
    
    private GDButton btnExitNoSave;
    private GDButton btnCancel;
    private GDButton btnSaveExit;
    private boolean showExitConfirmation = false;
    private Runnable pendingExitAction;
    private Runnable lobbyExitAction;
    private final java.util.List<Button> footerButtons=new java.util.ArrayList<>();

    public MainConfigScreen(Screen parent) {
        super(Component.translatable("gd656killicon.client.gui.config.title"));
        this.parent = parent;
        header = new ConfigScreenHeader();
        ConfigManager.startEditing();
    }

    public MainConfigScreen(Screen parent, int initialTabIndex) {
        this(parent);
        header.setSelectedTab(initialTabIndex);
    }

    public MainConfigScreen(Screen parent, int initialTabIndex, boolean quickScoreboardMode) {
        this(parent);
        this.quickScoreboardMode = quickScoreboardMode;
        header.setSelectedTab(initialTabIndex);
    }

    public void requestExitTo(Runnable destination){lobbyExitAction=destination;onClose();}
    private void finishExit(){Runnable action=lobbyExitAction;lobbyExitAction=null;if(action!=null)action.run();else minecraft.setScreen(parent);}
    public Screen getParentScreen() {
        return parent;
    }
    private void footer(String label,int x,int buttonWidth,Runnable action,boolean enabled){
        var button=new org.mods.gd656killicon.client.gui.theme.BattlefieldButton(x,height-24,buttonWidth,20,Component.literal(label),b->action.run());button.active=enabled;footerButtons.add(addRenderableWidget(button));
    }

    @Override
    protected void init() {
        super.init();
        footerButtons.clear();int shortcutWidth=Math.min(100,(width-32)/3),shortcutLeft=(width-shortcutWidth*3-16)/2;
        footer("个人档案",shortcutLeft,shortcutWidth,()->requestExitTo(()->minecraft.setScreen(new org.mods.gd656killicon.client.profile.ProfileScreen(new MainConfigScreen(parent)))),minecraft.player!=null);
        footer("组队与好友",shortcutLeft+shortcutWidth+8,shortcutWidth,()->requestExitTo(()->minecraft.setScreen(org.mods.gd656killicon.client.gui.theme.lobby.BattlefieldLobbySource.provider().page("social",new MainConfigScreen(parent)))),minecraft.player!=null&&org.mods.gd656killicon.client.gui.theme.lobby.BattlefieldLobbySource.provider()!=null);
        footer("显示与兼容",shortcutLeft+(shortcutWidth+8)*2,shortcutWidth,()->requestExitTo(()->minecraft.setScreen(new org.mods.gd656killicon.client.gui.theme.BattlefieldDisplayScreen(parent))),true);
        
        int btnWidth = 100;
        int btnHeight = GuiConstants.ROW_HEADER_HEIGHT;
        int spacing = 1;
        int totalWidth = btnWidth * 3 + spacing * 2;
        int startX = (width - totalWidth) / 2;
        
        int textHeight = font.lineHeight;
        int gap = 5;
        int groupHeight = textHeight + gap + btnHeight;
        int groupY = (height - groupHeight) / 2;
        int btnY = groupY + textHeight + gap;
        
        btnExitNoSave = new GDButton(startX, btnY, btnWidth, btnHeight, Component.translatable("gd656killicon.client.gui.config.exit_dialog.exit_no_save"), (btn) -> {
            pendingExitAction = () -> {
                ConfigManager.discardChanges();
                finishExit();
            };
        });
        
        btnCancel = new GDButton(startX + btnWidth + spacing, btnY, btnWidth, btnHeight, Component.translatable("gd656killicon.client.gui.config.exit_dialog.return"), (btn) -> {
            showExitConfirmation = false;
            lobbyExitAction = null;
        });
        
        btnSaveExit = new GDButton(startX + (btnWidth + spacing) * 2, btnY, btnWidth, btnHeight, Component.translatable("gd656killicon.client.gui.config.exit_dialog.save_exit"), (btn) -> {
            pendingExitAction = () -> {
                boolean showAceLogo = ClientConfigManager.isEnableAceLag()
                    && ClientConfigManager.isAceLagConfigChangedInEdit();
                ConfigManager.saveChanges();
                finishExit();
                if (showAceLogo) {
                    HudElementManager.trigger("global", "ace_logo", IHudRenderer.TriggerContext.of(0, -1));
                }
            };
        });

        String languageCode = minecraft.options.languageCode;
        boolean languageChanged = ClientConfigManager.checkLanguageChangedAndUpdate(languageCode);
        ConfigTabContent activeTab = header.getSelectedTabContent();
        if (activeTab != null) {
            PromptDialog dialog = activeTab.getPromptDialog();
            boolean versionChanged = ClientConfigManager.checkModVersionChangedAndUpdate(GuiConstants.MOD_VERSION);
            Runnable showVersionPrompt = null;
            if (versionChanged) {
                String message = I18n.get("gd656killicon.client.gui.prompt.version_updated", getVersionColorText(GuiConstants.MOD_VERSION));
                showVersionPrompt = () -> dialog.showWithActionsCentered(
                    message,
                    PromptDialog.PromptType.INFO,
                    I18n.get("gd656killicon.client.gui.prompt.version_confirm"),
                    I18n.get("gd656killicon.client.gui.prompt.version_view"),
                    null,
                    () -> Util.getPlatform().openUri(URI.create(resolveOnlineVersionUrl()))
                );
            }
            Runnable showVersionPromptFinal = showVersionPrompt;
            if (ClientConfigManager.shouldShowConfigIntro()) {
                ClientConfigManager.markConfigIntroShown();
                Runnable showThird = () -> dialog.show(I18n.get("gd656killicon.client.gui.prompt.config_intro_3"), PromptDialog.PromptType.INFO, showVersionPromptFinal);
                Runnable showSecond = () -> dialog.show(I18n.get("gd656killicon.client.gui.prompt.config_intro_2"), PromptDialog.PromptType.INFO, showThird);
                Runnable showFirst = () -> dialog.show(I18n.get("gd656killicon.client.gui.prompt.config_intro_1"), PromptDialog.PromptType.INFO, showSecond);
                if (languageChanged) {
                    dialog.show(I18n.get("gd656killicon.client.gui.prompt.language_changed"), PromptDialog.PromptType.INFO, showFirst);
                } else {
                    showFirst.run();
                }
            } else if (languageChanged) {
                dialog.show(I18n.get("gd656killicon.client.gui.prompt.language_changed"), PromptDialog.PromptType.INFO, showVersionPromptFinal);
            } else if (showVersionPromptFinal != null) {
                showVersionPromptFinal.run();
            }
        }
    }

    private String resolveOnlineVersionUrl() {
        return GuiConstants.MOD_ONLINE_VERSION;
    }

    private String getVersionColorText(String version) {
        if (version == null) {
            return "";
        }
        if (version.endsWith("Alpha")) {
            return "§c" + version;
        }
        if (version.endsWith("Beta")) {
            return "§6" + version;
        }
        if (version.endsWith("Release")) {
            return "§a" + version;
        }
        return "§f" + version;
    }

    @Override
    public void onClose() {
        // 关闭配置界面时统一清除所有 HUD 渲染器的显示状态(预览/触发残留)
        org.mods.gd656killicon.client.render.HudElementManager.clearAllPreviews();
        if (ConfigManager.hasUnsavedChanges()) {
            showExitConfirmation = true;
        } else {
            ConfigManager.discardChanges();
            finishExit();
        }
    }

    @Override
    public boolean isPauseScreen() {
        return !quickScoreboardMode;
    }

    public boolean isQuickScoreboardMode() {
        return quickScoreboardMode;
    }

    @Override
    public void tick() {
        super.tick();
    }

    public boolean shouldCloseQuickScoreboardOnRelease() {
        if (!quickScoreboardMode || showExitConfirmation) {
            return false;
        }
        ConfigTabContent activeTab = header.getSelectedTabContent();
        if (activeTab == null) {
            return true;
        }
        if (!(activeTab instanceof org.mods.gd656killicon.client.gui.tabs.ScoreboardTab)) {
            return false;
        }
        if (activeTab.getChoiceListDialog().isVisible()) {
            return false;
        }
        if (activeTab.getTextInputDialog().isVisible()) {
            return false;
        }
        if (activeTab.getColorPickerDialog().isVisible()) {
            return false;
        }
        if (activeTab.getPromptDialog().isVisible()) {
            return false;
        }
        return true;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        if (showExitConfirmation) return false;
        return !quickScoreboardMode;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        GuiConstants.COLOR_GOLD = BattlefieldUiTheme.palette().accent();
        GuiConstants.COLOR_GOLD_ORANGE = BattlefieldUiTheme.palette().accent();
        GuiConstants.COLOR_DARK_GOLD_ORANGE = BattlefieldUiTheme.palette().muted();
        GuiConstants.COLOR_BLACK = BattlefieldUiTheme.palette().panel();
        if (showExitConfirmation) {
            if (minecraft.level == null) {
                renderGildedBlackstoneBackground(guiGraphics);
            } else {
                BattlefieldUiTheme.background(guiGraphics,width,height);
            }
            
            int textHeight = font.lineHeight;
            int gap = 5;
            int groupHeight = textHeight + gap + GuiConstants.ROW_HEADER_HEIGHT;
            int groupY = (height - groupHeight) / 2;
            BattlefieldUiTheme.centered(guiGraphics, Component.translatable("gd656killicon.client.gui.config.exit_dialog.title"), width / 2, groupY, GuiConstants.COLOR_WHITE);
            
            if (btnExitNoSave != null) btnExitNoSave.render(guiGraphics, mouseX, mouseY, partialTick);
            if (btnCancel != null) btnCancel.render(guiGraphics, mouseX, mouseY, partialTick);
            if (btnSaveExit != null) btnSaveExit.render(guiGraphics, mouseX, mouseY, partialTick);
            
            return;
        }

        if (minecraft.level == null) {
            renderGildedBlackstoneBackground(guiGraphics);
        } else {
            BattlefieldUiTheme.background(guiGraphics,width,height);
        }
        
        if (minecraft.level == null) BattlefieldUiTheme.background(guiGraphics,width,height);
        header.render(guiGraphics, width, mouseX, mouseY, partialTick);
        
        ConfigTabContent activeTab = header.getSelectedTabContent();
        if (activeTab != null) {
            activeTab.render(guiGraphics, mouseX, mouseY, partialTick, width, height-28, GuiConstants.HEADER_HEIGHT);
        }
        
        guiGraphics.fill(0,height-28,width,height,BattlefieldUiTheme.palette().background());
        guiGraphics.fill(0,height-28,width,height-27,BattlefieldUiTheme.palette().line());
        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (showExitConfirmation) {
            if (btnExitNoSave != null && btnExitNoSave.mouseClicked(mouseX, mouseY, button)) return true;
            if (btnCancel != null && btnCancel.mouseClicked(mouseX, mouseY, button)) return true;
            if (btnSaveExit != null && btnSaveExit.mouseClicked(mouseX, mouseY, button)) return true;
            return true;
        }
        for(Button shortcut:footerButtons)if(shortcut.mouseClicked(mouseX,mouseY,button))return true;
        if (header.mouseClicked(mouseX, mouseY, button)) {
            this.quickScoreboardMode = false;
            return true;
        }
        ConfigTabContent activeTab = header.getSelectedTabContent();
        if (activeTab != null && activeTab.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (showExitConfirmation) {
            if (pendingExitAction != null && button == 0) {
                Runnable action = pendingExitAction;
                pendingExitAction = null;
                action.run();
                return true;
            }
            return true;
        }
        if (header.mouseReleased(mouseX, mouseY, button)) {
            return true;
        }
        ConfigTabContent activeTab = header.getSelectedTabContent();
        if (activeTab != null && activeTab.mouseReleased(mouseX, mouseY, button)) {
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (showExitConfirmation) {
            return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
        }
        if (header.mouseDragged(mouseX, mouseY, button, dragX, dragY)) {
            return true;
        }
        ConfigTabContent activeTab = header.getSelectedTabContent();
        if (activeTab != null && activeTab.mouseDragged(mouseX, mouseY, button, dragX, dragY)) {
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public void onFilesDrop(java.util.List<java.nio.file.Path> paths) {
        if (showExitConfirmation) return;
        ConfigTabContent activeTab = header.getSelectedTabContent();
        if (activeTab != null) {
            activeTab.onFilesDrop(paths);
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (showExitConfirmation) {
            return super.mouseScrolled(mouseX, mouseY, delta);
        }
        ConfigTabContent activeTab = header.getSelectedTabContent();
        if (activeTab instanceof org.mods.gd656killicon.client.gui.tabs.ElementConfigContent elementContent
            && elementContent.isMouseInSecondaryTabArea(mouseX, mouseY)) {
            if (activeTab.mouseScrolled(mouseX, mouseY, delta)) {
                return true;
            }
        }
        if (header.mouseScrolled(mouseX, mouseY, delta)) {
            return true;
        }
        if (activeTab != null && activeTab.mouseScrolled(mouseX, mouseY, delta)) {
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        if (showExitConfirmation) {
            return super.charTyped(codePoint, modifiers);
        }
        ConfigTabContent activeTab = header.getSelectedTabContent();
        if (activeTab != null && activeTab.charTyped(codePoint, modifiers)) {
            return true;
        }
        return super.charTyped(codePoint, modifiers);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (quickScoreboardMode && KeyBindings.matches(KeyBindings.OPEN_SCOREBOARD, keyCode)) return true;
        if (showExitConfirmation) {
            if (keyCode == 256) {                 showExitConfirmation = false;
                return true;
            }
            return super.keyPressed(keyCode, scanCode, modifiers);
        }
        ConfigTabContent activeTab = header.getSelectedTabContent();
        if (activeTab != null && activeTab.keyPressed(keyCode, scanCode, modifiers)) {
            return true;
        }
        if (keyCode == org.lwjgl.glfw.GLFW.GLFW_KEY_F6) { BattlefieldUiTheme.cycle(); return true; }
        if (quickScoreboardMode && keyCode == 256) {
            onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void renderGildedBlackstoneBackground(GuiGraphics guiGraphics) {
        if(org.mods.gd656killicon.client.gui.theme.lobby.BattlefieldLobbyScreen.embedding())return;
        RenderSystem.setShaderTexture(0, resolveBackgroundTexture());
        RenderSystem.setShaderColor(0.25F, 0.25F, 0.25F, 1.0F);         
        int size = 32;         int cols = width / size + 1;
        int rows = height / size + 1;

        for (int x = 0; x < cols; x++) {
            for (int y = 0; y < rows; y++) {
                guiGraphics.blit(resolveBackgroundTexture(), x * size, y * size, 0, 0, size, size, size, size);
            }
        }
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    private ResourceLocation resolveBackgroundTexture() {
        String material = ClientConfigManager.getGuiBackgroundMaterial();
        if (material == null || !material.contains(":")) {
            return BACKGROUND_TEXTURE;
        }
        String[] split = material.split(":", 2);
        if (split.length != 2 || split[0].isEmpty() || split[1].isEmpty()) {
            return BACKGROUND_TEXTURE;
        }
        ResourceLocation texture = ResourceLocation.fromNamespaceAndPath(split[0], "textures/block/" + split[1] + ".png");
        if (minecraft == null || minecraft.getResourceManager().getResource(texture).isEmpty()) {
            return BACKGROUND_TEXTURE;
        }
        return texture;
    }
}
