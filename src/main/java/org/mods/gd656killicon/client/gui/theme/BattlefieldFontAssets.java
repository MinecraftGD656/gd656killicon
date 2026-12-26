package org.mods.gd656killicon.client.gui.theme;
import java.util.*;
import static org.mods.gd656killicon.client.gui.scoreboard.BattlefieldScoreboardLayout.*;
public final class BattlefieldFontAssets {
 private BattlefieldFontAssets(){}
 public static String family(Theme theme,Face face){return switch(theme){case BF6->face==Face.NUMBER?"bf6_number":face==Face.HEADING?"bf6_heading":"bf6_text";case BF2042->face==Face.LIGHT?"bf2042_light":"bf2042_text";case BF1->face==Face.LIGHT?"bf1_light":"bf1_heading";};}
 public static List<String> chain(Theme theme,Face face){var names=new ArrayList<String>();names.add(family(theme,face));if(theme==Theme.BF1){names.add("bf1_cjk_tc");names.add("bf1_cjk_sc");}else if(theme==Theme.BF6&&face==Face.HEADING)names.add("bf6_cjk_heading");names.add("cjk");return List.copyOf(names);}
}
