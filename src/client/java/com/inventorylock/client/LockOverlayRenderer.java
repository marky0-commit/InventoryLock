package com.inventorylock.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.HumanoidArm;

public final class LockOverlayRenderer {
	private LockOverlayRenderer() {
	}

	public static void renderHotbarLocks(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.player.isSpectator()) {
			return;
		}

		InventoryLockConfig cfg = InventoryLockConfig.get();
		int screenWidth = graphics.guiWidth();
		int screenHeight = graphics.guiHeight();
		int hotbarLeft = screenWidth / 2 - 91;
		int slotY = screenHeight - 19;

		for (int i = 0; i < 9; i++) {
			if (LockManager.isLocked(i)) {
				renderSlotOverlay(graphics, hotbarLeft + 3 + i * 20, slotY, cfg);
			}
		}

		if (LockManager.isLocked(40)) {
			HumanoidArm offhandSide = mc.player.getMainArm().getOpposite();
			int offhandX = offhandSide == HumanoidArm.LEFT
					? hotbarLeft - 29 + 3
					: screenWidth / 2 + 91 + 9 + 3;
			renderSlotOverlay(graphics, offhandX, slotY, cfg);
		}
	}

	public static void renderSlotOverlay(GuiGraphicsExtractor graphics, int x, int y, InventoryLockConfig cfg) {
		int baseRgb = cfg.lockColor.argb() & 0x00FFFFFF;

		if (cfg.tintOpacityPercent > 0) {
			int alpha = Math.round(cfg.tintOpacityPercent * 255.0f / 100.0f);
			graphics.fill(x, y, x + 16, y + 16, (alpha << 24) | baseRgb);
		}

		if (cfg.showBorder) {
			graphics.outline(x, y, 16, 16, 0xFF000000 | baseRgb);
		}

		if (cfg.showIcon) {
			int iconX = switch (cfg.iconPosition) {
				case TOP_LEFT, BOTTOM_LEFT -> x + 1;
				case TOP_RIGHT, BOTTOM_RIGHT -> x + 8;
			};
			int iconY = switch (cfg.iconPosition) {
				case TOP_LEFT, TOP_RIGHT -> y + 1;
				case BOTTOM_LEFT, BOTTOM_RIGHT -> y + 7;
			};
			drawLockIcon(graphics, iconX, iconY, 0xFF000000 | baseRgb);
		}
	}

	private static void drawLockIcon(GuiGraphicsExtractor graphics, int x, int y, int color) {
		int shadow = 0xAA000000;
		int shackle = 0xFFE6E6E6;
		int keyhole = 0xFF1A1A1A;

		// Drop shadow behind 7x8 padlock
		graphics.fill(x + 1, y + 3, x + 7, y + 8, shadow);
		// Shackle (arch)
		graphics.fill(x + 2, y, x + 5, y + 1, shackle);
		graphics.fill(x + 1, y + 1, x + 2, y + 3, shackle);
		graphics.fill(x + 5, y + 1, x + 6, y + 3, shackle);
		// Lock body (6x4)
		graphics.fill(x, y + 3, x + 6, y + 7, color);
		// Keyhole
		graphics.fill(x + 2, y + 4, x + 4, y + 6, keyhole);
	}
}
