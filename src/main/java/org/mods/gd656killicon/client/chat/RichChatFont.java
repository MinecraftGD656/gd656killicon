package org.mods.gd656killicon.client.chat;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import static org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.Theme;

/** Copies only the root font; nested colours, click/hover events and translations retain their styles. */
public final class RichChatFont {
    private static final ResourceLocation BF1=font("bf1"),BF2042=font("bf2042"),BF6=font("bf6");
    private static ResourceLocation font(String name){return ResourceLocation.fromNamespaceAndPath("gd656killicon","chat/"+name);}
    private RichChatFont() {}
    public static ResourceLocation id(Theme theme){return net.minecraft.client.Minecraft.DEFAULT_FONT;}
    public static FormattedText apply(FormattedText text,Theme theme){
        if(!(text instanceof Component component))return text;
        return component.copy();
    }
}
