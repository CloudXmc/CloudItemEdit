/* Derived from AnkiNBT by Ankiw. Modified by xiaota888 for CloudItemEdit, 2026-12-21. GPL-3.0-only. */
package com.clouditemedit;

import com.clouditemedit.config.AnkiConfig;
import com.clouditemedit.keybind.KeyBindings;
import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CloudItemEditFabric implements ClientModInitializer {
    public static final String MOD_ID = "clouditemedit";
    public static final Logger LOGGER = LoggerFactory.getLogger("CloudItemEdit");

    @Override
    public void onInitializeClient() {
        AnkiConfig.init();
        KeyBindings.register();
        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLevelEvents.AFTER_CLIENT_LEVEL_CHANGE.register(
                (client, level) -> {
                    com.clouditemedit.gui.VillagerTradeEditorScreen.clearWorldCache();
                    com.clouditemedit.gui.InventoryEditorOverlay.clearWorldState();
                });
        LOGGER.info("CloudItemEdit (Fabric) loaded - Press N to open NBT editor");
    }
}
