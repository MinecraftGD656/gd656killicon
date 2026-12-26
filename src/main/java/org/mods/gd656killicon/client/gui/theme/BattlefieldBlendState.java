package org.mods.gd656killicon.client.gui.theme;

import com.mojang.blaze3d.shaders.BlendMode;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;

/** Preserve Minecraft's shader blend cache alongside the GL state around temporary scene passes. */
public final class BattlefieldBlendState {
    private static final Field APPLIED=appliedField();
    private BattlefieldBlendState() {}
    private static Field appliedField(){
        // The field has the same unique type in named and SRG Minecraft 1.20.1.
        var fields=Arrays.stream(BlendMode.class.getDeclaredFields()).filter(f->Modifier.isStatic(f.getModifiers())&&f.getType()==BlendMode.class).toList();
        if(fields.size()!=1)throw new IllegalStateException("Expected Minecraft 1.20.1's single BlendMode cache");
        Field field=fields.get(0);field.setAccessible(true);return field;
    }
    public static BlendMode capture(){
        try{return (BlendMode)APPLIED.get(null);}
        catch(IllegalAccessException error){throw new IllegalStateException("Cannot capture shader blend state",error);}
    }
    public static void restore(BlendMode state){
        try{APPLIED.set(null,state);}
        catch(IllegalAccessException error){throw new IllegalStateException("Cannot restore shader blend state",error);}
    }
}
