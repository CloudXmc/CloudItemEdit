/* Derived from AnkiNBT by Ankiw. Modified by xiaota888 for CloudItemEdit, 2026-12-21. GPL-3.0-only. */
package com.clouditemedit.keybind;

import com.clouditemedit.config.AnkiConfig;
import com.clouditemedit.editor.SpawnEggEditorHelper;
import com.clouditemedit.gui.AnkiConfigScreen;
import com.clouditemedit.gui.EntityEditorScreen;
import com.clouditemedit.gui.ImeSupport;
import com.clouditemedit.gui.InventoryEditorOverlay;
import com.clouditemedit.gui.NbtEditorScreen;
import com.clouditemedit.gui.SimpleEditorScreen;
import com.clouditemedit.gui.VillagerTradeEditorScreen;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.lang.reflect.Field;

import java.util.Locale;

public class KeyBindings {

    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(Identifier.parse("clouditemedit:keybinds"));
    private static KeyMapping openItemEditorKey;
    private static KeyMapping openEntityEditorKey;
    private static KeyMapping openConfigMenuKey;
    private static Field hoveredSlotField;

    public static void register() {
        int entityKeyCode = normalizeEntityEditorKeyCode(AnkiConfig.getOpenEntityEditorKeyCode());
        if (entityKeyCode != AnkiConfig.getOpenEntityEditorKeyCode()) {
            AnkiConfig.setOpenEntityEditorKeyCode(entityKeyCode);
        }
        if (entityKeyCode != AnkiConfig.getOpenVillagerEditorKeyCode()) {
            AnkiConfig.setOpenVillagerEditorKeyCode(entityKeyCode);
        }
        openItemEditorKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.clouditemedit.open_editor",
                InputConstants.Type.KEYBOARD,
                AnkiConfig.getOpenItemEditorKeyCode(),
                CATEGORY
        ));
        openEntityEditorKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.clouditemedit.open_entity_editor",
                InputConstants.Type.KEYBOARD,
                entityKeyCode,
                CATEGORY
        ));
        openConfigMenuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.clouditemedit.open_config_menu",
                InputConstants.Type.KEYBOARD,
                AnkiConfig.getOpenConfigMenuKeyCode(),
                CATEGORY
        ));

        try {
            hoveredSlotField = AbstractContainerScreen.class.getDeclaredField("hoveredSlot");
            hoveredSlotField.setAccessible(true);
        } catch (NoSuchFieldException e) {
            try {
                for (Field f : AbstractContainerScreen.class.getDeclaredFields()) {
                    if (f.getType() == Slot.class) {
                        hoveredSlotField = f;
                        hoveredSlotField.setAccessible(true);
                        break;
                    }
                }
            } catch (Exception ignored) {
            }
        }

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openConfigMenuKey.consumeClick()) {
                client.setScreenAndShow(new AnkiConfigScreen(client.gui.screen()));
            }

            if (client.player == null) return;
            if (client.gui.screen() != null) {
                // Container overlays receive the physical key event themselves.
                // Drain the key-mapping click here so it cannot reopen the held
                // item after the container closes.
                drainScreenEditorClicks();
                return;
            }

            while (openItemEditorKey.consumeClick()) {
                HeldItem held = getHeldItem(client);
                if (held.stack().isEmpty()) {
                    client.player.sendOverlayMessage(
                            net.minecraft.network.chat.Component.translatable("clouditemedit.message.no_item"));
                    continue;
                }
                openItemEditor(held.stack(), held.slot());
            }

            while (openEntityEditorKey.consumeClick()) {
                Entity looked = getLookedEntity(client);
                if (looked != null) {
                    openSmartEntityEditor(client, looked, ItemStack.EMPTY, -1, client.gui.screen());
                    continue;
                }

                HeldItem held = getHeldItem(client);
                if (SpawnEggEditorHelper.isSpawnEgg(held.stack())) {
                    openSmartEntityEditor(client, null, held.stack(), held.slot(), client.gui.screen());
                    continue;
                }

                client.player.sendOverlayMessage(
                        net.minecraft.network.chat.Component.translatable("clouditemedit.entity.target_hint"));
            }
        });

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (ImeSupport.isAnkiScreen(screen)) {
                ImeSupport.screenOpened(screen);
                ScreenEvents.remove(screen).register(ImeSupport::screenRemoved);
                ScreenMouseEvents.afterMouseClick(screen).register((scr, event, doubled) -> {
                    ImeSupport.updateCursorArea(event.x(), event.y());
                    return true;
                });
            }
            if (screen instanceof AbstractContainerScreen<?> containerScreen) {
                InventoryEditorOverlay.attach(containerScreen, openItemEditorKey);
                ScreenKeyboardEvents.beforeKeyPress(screen).register((scr, keyEvent) -> {
                    if (openConfigMenuKey.matches(keyEvent)) {
                        InventoryEditorOverlay.openModal(containerScreen, new AnkiConfigScreen(screen));
                        return;
                    }

                    Slot hoveredSlot = getHoveredSlot(containerScreen);
                    if (hoveredSlot == null
                            || !hoveredSlot.hasItem()
                            || client.player == null
                            || hoveredSlot.container != client.player.getInventory()
                            || hoveredSlot.getContainerSlot() < 0
                            || (hoveredSlot.getContainerSlot() >= 36 && hoveredSlot.getContainerSlot() != 40)) return;
                    ItemStack stack = hoveredSlot.getItem();
                    int slotIndex = hoveredSlot.getContainerSlot();

                    if (openEntityEditorKey.matches(keyEvent) && SpawnEggEditorHelper.isSpawnEgg(stack)) {
                        openSmartEntityEditor(client, null, stack, slotIndex, screen);
                    }
                });
            }
        });
    }

    private static void openSmartEntityEditor(Minecraft client, Entity looked, ItemStack spawnEgg, int slot, net.minecraft.client.gui.screens.Screen parent) {
        boolean smart = AnkiConfig.isSmartEntityEditorKey();

        if (looked != null) {
            if (smart && isVillagerEntity(looked)) {
                client.setScreenAndShow(VillagerTradeEditorScreen.forEntity(looked, parent));
            } else {
                client.setScreenAndShow(EntityEditorScreen.forEntity(looked, parent));
            }
            return;
        }

        if (!spawnEgg.isEmpty()) {
            if (smart && SpawnEggEditorHelper.isVillagerSpawnEgg(spawnEgg)) {
                client.setScreenAndShow(VillagerTradeEditorScreen.forSpawnEgg(spawnEgg, slot, parent));
            } else {
                client.setScreenAndShow(EntityEditorScreen.forSpawnEgg(spawnEgg, slot, parent));
            }
        }
    }

    private static Slot getHoveredSlot(AbstractContainerScreen<?> screen) {
        if (hoveredSlotField != null) {
            try {
                return (Slot) hoveredSlotField.get(screen);
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    private static Entity getLookedEntity(Minecraft client) {
        if (client.hitResult instanceof net.minecraft.world.phys.EntityHitResult ehr) {
            return ehr.getEntity();
        }
        return null;
    }

    private static boolean isVillagerEntity(Entity entity) {
        if (entity == null) return false;
        String type = entity.getType().toString().toLowerCase(Locale.ROOT);
        return type.contains("villager") || type.contains("wandering_trader");
    }

    private static HeldItem getHeldItem(Minecraft client) {
        ItemStack held = client.player.getMainHandItem();
        if (!held.isEmpty()) {
            return new HeldItem(held, getHeldInventorySlot(client));
        }
        ItemStack offhand = client.player.getOffhandItem();
        return new HeldItem(offhand, offhand.isEmpty() ? -1 : 40);
    }

    private static int getHeldInventorySlot(Minecraft client) {
        if (client.player == null) {
            return -1;
        }
        ItemStack mainHand = client.player.getMainHandItem();
        if (mainHand.isEmpty()) {
            return -1;
        }
        net.minecraft.world.entity.player.Inventory inventory = client.player.getInventory();
        for (int i = 0; i < 36; ++i) {
            if (inventory.getItem(i) == mainHand) {
                return i;
            }
        }
        int matchedSlot = -1;
        for (int i = 0; i < 36; ++i) {
            ItemStack candidate = inventory.getItem(i);
            if (candidate.getCount() == mainHand.getCount() && ItemStack.isSameItemSameComponents(candidate, mainHand)) {
                if (matchedSlot >= 0) {
                    matchedSlot = -1;
                    break;
                }
                matchedSlot = i;
            }
        }
        if (matchedSlot >= 0) {
            return matchedSlot;
        }
        int selected = com.clouditemedit.compat.VersionCompat.get().getSelectedSlot(inventory);
        if (selected >= 0 && selected < 36) {
            ItemStack selectedStack = inventory.getItem(selected);
            if (selectedStack.getCount() == mainHand.getCount() && ItemStack.isSameItemSameComponents(selectedStack, mainHand)) {
                return selected;
            }
        }
        return -1;
    }

    private static void openItemEditor(ItemStack stack, int slot) {
        Minecraft mc = Minecraft.getInstance();
        if ("advanced".equalsIgnoreCase(AnkiConfig.getPreferredItemEditor())) {
            mc.setScreenAndShow(new NbtEditorScreen(stack, slot));
        } else {
            mc.setScreenAndShow(new SimpleEditorScreen(stack, slot));
        }
    }

    private static int normalizeEntityEditorKeyCode(int keyCode) {
        if (keyCode == InputConstants.KEY_M || keyCode == InputConstants.KEY_V) {
            return InputConstants.KEY_COMMA;
        }
        return keyCode;
    }

    private static void drainScreenEditorClicks() {
        while (openItemEditorKey != null && openItemEditorKey.consumeClick()) {
            // The current container's overlay has already handled this key press.
        }
        while (openEntityEditorKey != null && openEntityEditorKey.consumeClick()) {
            // Entity/spawn-egg container handling is performed by screen events.
        }
    }

    private record HeldItem(ItemStack stack, int slot) {
    }

    public static boolean syncConfigFromKeyMappings() {
        boolean changed = false;
        int itemCode = keyCode(openItemEditorKey, AnkiConfig.getOpenItemEditorKeyCode());
        if (itemCode != AnkiConfig.getOpenItemEditorKeyCode()) {
            AnkiConfig.setOpenItemEditorKeyCode(itemCode);
            changed = true;
        }

        int entityCode = keyCode(openEntityEditorKey, AnkiConfig.getOpenEntityEditorKeyCode());
        if (entityCode != AnkiConfig.getOpenEntityEditorKeyCode()) {
            AnkiConfig.setOpenEntityEditorKeyCode(entityCode);
            changed = true;
        }
        if (entityCode != AnkiConfig.getOpenVillagerEditorKeyCode()) {
            AnkiConfig.setOpenVillagerEditorKeyCode(entityCode);
            changed = true;
        }

        int menuCode = keyCode(openConfigMenuKey, AnkiConfig.getOpenConfigMenuKeyCode());
        if (menuCode != AnkiConfig.getOpenConfigMenuKeyCode()) {
            AnkiConfig.setOpenConfigMenuKeyCode(menuCode);
            changed = true;
        }
        return changed;
    }

    public static void resetToDefaults() {
        setKey(openItemEditorKey, InputConstants.KEY_N);
        setKey(openEntityEditorKey, InputConstants.KEY_COMMA);
        setKey(openConfigMenuKey, InputConstants.KEY_O);
        KeyMapping.resetMapping();

        AnkiConfig.setOpenItemEditorKeyCode(InputConstants.KEY_N);
        AnkiConfig.setOpenEntityEditorKeyCode(InputConstants.KEY_COMMA);
        AnkiConfig.setOpenVillagerEditorKeyCode(InputConstants.KEY_COMMA);
        AnkiConfig.setOpenConfigMenuKeyCode(InputConstants.KEY_O);

        Minecraft client = Minecraft.getInstance();
        if (client != null && client.options != null) client.options.save();
    }

    private static void setKey(KeyMapping mapping, int keyCode) {
        if (mapping != null) mapping.setKey(InputConstants.Type.KEYBOARD.getOrCreate(keyCode));
    }

    private static int keyCode(KeyMapping mapping, int fallback) {
        if (mapping == null) return fallback;
        var key = KeyMappingHelper.getBoundKeyOf(mapping);
        return key.getType() == InputConstants.Type.KEYBOARD ? key.getValue() : fallback;
    }
}
