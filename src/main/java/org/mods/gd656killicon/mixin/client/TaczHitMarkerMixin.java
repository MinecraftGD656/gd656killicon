package org.mods.gd656killicon.mixin.client;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.gui.GuiGraphics;
import org.mods.gd656killicon.client.gui.theme.BattlefieldPovOverlay;
import org.mods.gd656killicon.client.gui.theme.BattlefieldPovLayout;
import org.mods.gd656killicon.client.gui.theme.BattlefieldUiTheme;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets="com.tacz.guns.client.event.RenderCrosshairEvent",remap=false)
public abstract class TaczHitMarkerMixin {
    @Shadow(remap=false) private static long hitTimestamp;
    @Shadow(remap=false) private static long killTimestamp;
    @Shadow(remap=false) private static long headShotTimestamp;
    @Inject(method="renderHitMarker",at=@At("HEAD"),cancellable=true,remap=false)
    private static void battlefieldHit(GuiGraphics graphics,Window window,CallbackInfo callback) {
        if(!BattlefieldPovOverlay.visible())return;
        callback.cancel();
        long now=System.currentTimeMillis(),age=now-Math.max(hitTimestamp,killTimestamp);
        if(age<0||age>=300)return;
        var theme=BattlefieldUiTheme.current();boolean critical=now-headShotTimestamp<300||now-killTimestamp<300;
        int rgb=critical?BattlefieldPovLayout.enemy(theme):BattlefieldPovLayout.ink(theme);
        int color=((int)(255*(1-age/300f))<<24)|(rgb&0xffffff);
        float scale=window.getGuiScaledHeight()/1080f;
        graphics.pose().pushPose();graphics.pose().translate(window.getGuiScaledWidth()/2f,window.getGuiScaledHeight()/2f,0);graphics.pose().scale(scale,scale,1);
        var canvas=new BattlefieldPovOverlay.GameCanvas(graphics,theme);
        float gap=theme.name().equals("BF1")?5:7,length=critical?10:7;
        for(int x:new int[]{-1,1})for(int y:new int[]{-1,1})canvas.line(x*gap,y*gap,x*(gap+length),y*(gap+length),critical?2:1.5f,color);
        graphics.pose().popPose();
    }
}
