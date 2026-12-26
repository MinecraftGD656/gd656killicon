package org.mods.gd656killicon.client.gui.theme.lobby;
import net.minecraft.client.gui.screens.Screen;
public final class BattlefieldLobbySource {
 public record Identity(String context,String role,String level,boolean admin){}
 public interface Provider {void refresh();Identity identity();Screen page(String id,Screen parent);default boolean deploymentActive(){return false;}default boolean quickJoin(){return false;}}
 private static Provider provider;
 private BattlefieldLobbySource(){}
 public static void register(Provider value){provider=value;}
 public static Provider provider(){return provider;}
}
