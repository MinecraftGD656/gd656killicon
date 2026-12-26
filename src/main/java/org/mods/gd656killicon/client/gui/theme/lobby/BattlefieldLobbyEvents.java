package org.mods.gd656killicon.client.gui.theme.lobby;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import org.mods.gd656killicon.client.gui.theme.BattlefieldDisplayScreen;
import org.mods.gd656killicon.client.gui.theme.BattlefieldButton;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid="gd656killicon",value=Dist.CLIENT,bus=Mod.EventBusSubscriber.Bus.FORGE)
public final class BattlefieldLobbyEvents {
 @SubscribeEvent public static void initialized(ScreenEvent.Init.Post event){
  var screen=event.getScreen();int width=Math.min(140,screen.width-16),x=screen.width-width-8;
  if(screen instanceof PauseScreen){
   event.addListener(new BattlefieldButton(x,8,width,20,net.minecraft.network.chat.Component.literal("风格化界面设置"),b->net.minecraft.client.Minecraft.getInstance().setScreen(new BattlefieldDisplayScreen(screen))));
   event.addListener(new BattlefieldButton(x,32,width,20,BattlefieldDisplayScreen.switchLabel(),b->BattlefieldDisplayScreen.switchInterface()));
  }else if(org.mods.gd656killicon.client.gui.theme.BattlefieldAccessibility.classic()&&screen instanceof TitleScreen)
   event.addListener(new BattlefieldButton(x,8,width,20,BattlefieldDisplayScreen.switchLabel(),b->BattlefieldDisplayScreen.switchInterface()));
 }
 @SubscribeEvent public static void opening(ScreenEvent.Opening event){
  if(org.mods.gd656killicon.client.gui.theme.BattlefieldAccessibility.classic())return;
  if(event.getNewScreen() instanceof BattlefieldLobbyScreen.ReturnTarget target)event.setNewScreen(BattlefieldLobbyScreen.returnTo(target));
  else if(event.getNewScreen() instanceof TitleScreen)event.setNewScreen(new BattlefieldLobbyScreen(null,BattlefieldLobbyLayout.Section.PLAY));
 }
}
