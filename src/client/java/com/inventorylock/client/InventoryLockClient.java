package com.inventorylock.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public class InventoryLockClient implements ClientModInitializer {
	public static final String MOD_ID = "inventorylock";

	public static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
			Identifier.fromNamespaceAndPath(MOD_ID, "main"));

	public static KeyMapping LOCK_SLOT_KEY;
	public static KeyMapping OPEN_CONFIG_KEY;

	@Override
	public void onInitializeClient() {
		InventoryLockConfig.load();
		LockManager.init();

		LOCK_SLOT_KEY = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.inventorylock.lock_slot",
				InputConstants.Type.KEYBOARD,
				InputConstants.KEY_L,
				CATEGORY));

		OPEN_CONFIG_KEY = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.inventorylock.open_config",
				InputConstants.Type.KEYBOARD,
				InputConstants.KEY_K,
				CATEGORY));

		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			while (LOCK_SLOT_KEY.consumeClick()) {
				if (mc.player != null && mc.gui.screen() == null) {
					LockManager.toggleSlot(mc.player.getInventory().getSelectedSlot(), mc);
				}
			}
			while (OPEN_CONFIG_KEY.consumeClick()) {
				if (mc.gui.screen() == null) {
					mc.gui.setScreen(new InventoryLockConfigScreen(null));
				}
			}
		});

		HudElementRegistry.attachElementAfter(
				VanillaHudElements.HOTBAR,
				Identifier.fromNamespaceAndPath(MOD_ID, "hotbar_locks"),
				LockOverlayRenderer::renderHotbarLocks);
	}
}
