package com.inventorylock.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;

import java.util.HashSet;
import java.util.Set;

public final class LockManager {
	private static final Set<Integer> LOCKED_SLOTS = new HashSet<>();

	private LockManager() {
	}

	public static void init() {
		InventoryLockConfig cfg = InventoryLockConfig.get();
		LOCKED_SLOTS.clear();
		if (cfg.persistLocks && cfg.lockedSlots != null) {
			LOCKED_SLOTS.addAll(cfg.lockedSlots);
		}
	}

	public static boolean isLocked(int inventorySlot) {
		return LOCKED_SLOTS.contains(inventorySlot);
	}

	public static boolean isLockedSlot(Slot slot, Player player) {
		if (slot == null || player == null) {
			return false;
		}
		return slot.container == player.getInventory() && isLocked(slot.getContainerSlot());
	}

	public static void toggleSlot(int inventorySlot, Minecraft mc) {
		if (inventorySlot < 0) {
			return;
		}
		boolean nowLocked;
		if (LOCKED_SLOTS.contains(inventorySlot)) {
			LOCKED_SLOTS.remove(inventorySlot);
			nowLocked = false;
		} else {
			LOCKED_SLOTS.add(inventorySlot);
			nowLocked = true;
		}

		InventoryLockConfig cfg = InventoryLockConfig.get();
		if (cfg.persistLocks) {
			cfg.lockedSlots.clear();
			cfg.lockedSlots.addAll(LOCKED_SLOTS);
			InventoryLockConfig.save();
		}

		if (cfg.playSound && mc != null) {
			mc.getSoundManager().play(SimpleSoundInstance.forUI(
					SoundEvents.UI_BUTTON_CLICK.value(), nowLocked ? 1.35F : 0.85F, 0.45F));
		}

		if (mc != null && mc.player != null) {
			mc.player.sendOverlayMessage(
					Component.translatable(nowLocked ? "message.inventorylock.locked" : "message.inventorylock.unlocked"));
		}
	}

	public static void clearAll() {
		LOCKED_SLOTS.clear();
		InventoryLockConfig cfg = InventoryLockConfig.get();
		cfg.lockedSlots.clear();
		InventoryLockConfig.save();
	}
}
