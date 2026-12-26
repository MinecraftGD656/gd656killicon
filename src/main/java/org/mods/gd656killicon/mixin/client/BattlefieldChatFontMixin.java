package org.mods.gd656killicon.mixin.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.FontSet;
import net.minecraft.resources.ResourceLocation;
import org.mods.gd656killicon.client.chat.ChatFontLookup;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** Uses the live font manager lookup so resource reloads and missing-glyph fallback stay native. */
@Mixin(value=Font.class,remap=false)
public abstract class BattlefieldChatFontMixin implements ChatFontLookup {
    @Shadow(aliases={"m_92863_"},remap=false) abstract FontSet getFontSet(ResourceLocation id);
    @Override public FontSet bf656$fontSet(ResourceLocation id){return getFontSet(id);}
}
