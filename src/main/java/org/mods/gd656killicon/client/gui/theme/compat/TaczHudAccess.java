package org.mods.gd656killicon.client.gui.theme.compat;

import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.item.IAmmo;
import com.tacz.guns.api.item.IAmmoBox;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.gun.FireMode;
import com.tacz.guns.client.resource.index.ClientGunIndex;
import com.tacz.guns.resource.pojo.data.gun.Bolt;
import com.tacz.guns.resource.pojo.data.gun.GunData;
import com.tacz.guns.util.AttachmentDataUtils;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import java.util.Optional;

/** Compile-only TACZ adapter. Call only after the host confirms ModList.isLoaded("tacz"). */
public final class TaczHudAccess {
    public record Snapshot(ResourceLocation gunId, String name, ResourceLocation icon,
            int loaded, int reserve, int magazineCapacity, FireMode fireMode,
            boolean inventoryFed, boolean dummyReserve, boolean infiniteReserve,
            boolean overheated) {}
    private ItemStack lastStack;
    private long nextInventoryRead;
    private int reserve;
    private int capacity;

    public Optional<Snapshot> read(LocalPlayer player) {
        if (player == null) return Optional.empty();
        ItemStack stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof IGun gun)) return Optional.empty();
        ResourceLocation id = gun.getGunId(stack);
        GunData data = TimelessAPI.getClientGunIndex(id).map(ClientGunIndex::getGunData).orElse(null);
        var display = TimelessAPI.getGunDisplay(stack).orElse(null);
        if (data == null || display == null) return Optional.empty();
        boolean inventoryFed = gun.useInventoryAmmo(stack);
        boolean dummy = gun.useDummyAmmo(stack);
        boolean checksAmmo = IGunOperator.fromLivingEntity(player).needCheckAmmo();
        long now = System.nanoTime();
        if (lastStack != stack || now >= nextInventoryRead) {
            lastStack = stack;
            nextInventoryRead = now + 50_000_000L;
            capacity = AttachmentDataUtils.getAmmoCountWithAttachment(stack, data);
            reserve = !checksAmmo ? 9999 : dummy ? gun.getDummyAmmoAmount(stack) : inventoryAmmo(player, stack);
            // The original GunHudOverlay performs this client-side synchronization on the same 50 ms cadence.
            if (inventoryFed) gun.setCurrentAmmoCount(stack, reserve);
        }
        int chamber = gun.hasBulletInBarrel(stack) && data.getBolt() != Bolt.OPEN_BOLT ? 1 : 0;
        int loaded = Math.min(9999, (inventoryFed ? reserve : gun.getCurrentAmmoCount(stack)) + chamber);
        return Optional.of(new Snapshot(id, stack.getHoverName().getString(), display.getHUDTexture(),
            loaded, reserve, capacity, IGun.getMainHandFireMode(player), inventoryFed, dummy,
            data.getReloadData().isInfinite() || !checksAmmo,
            data.hasHeatData() && gun.isOverheatLocked(stack)));
    }

    public static ResourceLocation sideView(ItemStack stack){
        if(!(stack.getItem() instanceof IGun))return null;
        return TimelessAPI.getGunDisplay(stack).map(v->v.getHUDTexture()).orElse(null);
    }
    public static String slotAmmo(LocalPlayer player,ItemStack stack){
        if(!(stack.getItem() instanceof IGun gun))return "";
        GunData data=TimelessAPI.getClientGunIndex(gun.getGunId(stack)).map(ClientGunIndex::getGunData).orElse(null);if(data==null)return "";
        if(data.getReloadData().isInfinite()||!IGunOperator.fromLivingEntity(player).needCheckAmmo())return "∞";
        int reserve=gun.useDummyAmmo(stack)?gun.getDummyAmmoAmount(stack):inventoryAmmo(player,stack);
        int chamber=gun.hasBulletInBarrel(stack)&&data.getBolt()!=Bolt.OPEN_BOLT?1:0;
        return Integer.toString(gun.useInventoryAmmo(stack)?reserve:gun.getCurrentAmmoCount(stack)+chamber+reserve);
    }
    private static int inventoryAmmo(LocalPlayer player, ItemStack gunStack) {
        int result = 0;
        var inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack item = inventory.getItem(i);
            if (item.getItem() instanceof IAmmo ammo && ammo.isAmmoOfGun(gunStack, item)) result += item.getCount();
            if (item.getItem() instanceof IAmmoBox box && box.isAmmoBoxOfGun(gunStack, item)) {
                if (box.isAllTypeCreative(item) || box.isCreative(item)) return 9999;
                result += box.getAmmoCount(item);
            }
        }
        return result;
    }

    /** Call from a Forge RenderGuiOverlayEvent.Pre subscriber after preparing the replacement snapshot. */
    public static void cancelOriginal(RenderGuiOverlayEvent.Pre event, boolean ammoReady, boolean killReady) {
        ResourceLocation id = event.getOverlay().id();
        if (!"tacz".equals(id.getNamespace())) return;
        if (ammoReady && "tac_gun_hud_overlay".equals(id.getPath())
                || killReady && "tac_kill_amount_overlay".equals(id.getPath())) event.setCanceled(true);
    }
}
