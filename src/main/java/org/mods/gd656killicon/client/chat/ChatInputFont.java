package org.mods.gd656killicon.client.chat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.FormattedCharSequence;
import org.joml.Matrix4f;
import org.mods.gd656killicon.client.gui.theme.BattlefieldUiTheme;

/** One font mapping for native input drawing, cursor measurement and command suggestions. */
public final class ChatInputFont extends Font {
    public ChatInputFont(Font original,boolean filterFishyGlyphs){
        super(id->((ChatFontLookup)original).bf656$fontSet(id.equals(Minecraft.DEFAULT_FONT)?RichChatFont.id(BattlefieldUiTheme.current()):id),filterFishyGlyphs);
    }
    @Override public int drawInBatch(String text,float x,float y,int color,boolean shadow,Matrix4f pose,MultiBufferSource buffers,DisplayMode mode,int background,int light){
        return super.drawInBatch(text,x,y,color,false,pose,buffers,mode,background,light);
    }
    @Override public int drawInBatch(FormattedCharSequence text,float x,float y,int color,boolean shadow,Matrix4f pose,MultiBufferSource buffers,DisplayMode mode,int background,int light){
        return super.drawInBatch(text,x,y,color,false,pose,buffers,mode,background,light);
    }
}
