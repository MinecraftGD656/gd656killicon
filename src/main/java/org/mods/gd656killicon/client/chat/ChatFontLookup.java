package org.mods.gd656killicon.client.chat;

import net.minecraft.client.gui.font.FontSet;
import net.minecraft.resources.ResourceLocation;

/** Access to the font manager lookup shared by native chat input and suggestions. */
public interface ChatFontLookup {
    FontSet bf656$fontSet(ResourceLocation id);
}
