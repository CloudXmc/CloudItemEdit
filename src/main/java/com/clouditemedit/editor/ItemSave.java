package com.clouditemedit.editor;

import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import com.clouditemedit.compat.VersionCompat;

/** 在客户端线程核对编辑前的物品和数量，防止背包同步或切换槽位后写错目标。 */
public final class ItemSave {
    private ItemSave() {}

    public static int packetSlot(int slot) {
        if (slot == 40) return 45;
        if (slot < 0 || slot >= 36) return -1;
        return slot < 9 ? slot + 36 : slot;
    }

    public static boolean submit(Minecraft client, int slot, ItemStack before, ItemStack after) {
        if (client.player == null || client.gameMode == null || !client.player.hasInfiniteMaterials()) return false;
        var inventory = client.player.getInventory();
        if (slot == -1) slot = inventory.getSelectedSlot();
        int target = packetSlot(slot);
        if (target < 0 || before.isEmpty() || !ItemStack.matches(inventory.getItem(slot), before)) return false;
        VersionCompat.get().sanitizeForCreativeSave(after);
        client.gameMode.handleCreativeModeItemAdd(after.copy(), target);
        inventory.setItem(slot, after.copy());
        return true;
    }
}
