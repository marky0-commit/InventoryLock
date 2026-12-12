package com.inventorylock.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public class InventoryLockConfigScreen extends Screen {
	private final Screen parent;
	private final InventoryLockConfig config;

	public InventoryLockConfigScreen(Screen parent) {
		super(Component.translatable("screen.inventorylock.config.title"));
		this.parent = parent;
		this.config = InventoryLockConfig.get();
	}

	@Override
	protected void init() {
		int centerX = this.width / 2;
		int startY = 48;
		int rowHeight = 24;
		int buttonWidth = 210;
		int x = centerX - buttonWidth / 2;

		addRenderableWidget(CycleButton.<InventoryLockConfig.LockColor>builder(
						c -> Component.literal(c.label()), config.lockColor)
				.withValues(InventoryLockConfig.LockColor.values())
				.create(x, startY, buttonWidth, 20,
						Component.translatable("screen.inventorylock.config.color"),
						(btn, value) -> config.lockColor = value));

		addRenderableWidget(CycleButton.onOffBuilder(config.showIcon)
				.create(x, startY + rowHeight, buttonWidth, 20,
						Component.translatable("screen.inventorylock.config.show_icon"),
						(btn, value) -> config.showIcon = value));

		addRenderableWidget(CycleButton.onOffBuilder(config.showBorder)
				.create(x, startY + rowHeight * 2, buttonWidth, 20,
						Component.translatable("screen.inventorylock.config.show_border"),
						(btn, value) -> config.showBorder = value));

		addRenderableWidget(new OpacitySlider(x, startY + rowHeight * 3, buttonWidth, 20, config));

		addRenderableWidget(CycleButton.<InventoryLockConfig.IconPosition>builder(
						p -> Component.literal(p.label()), config.iconPosition)
				.withValues(InventoryLockConfig.IconPosition.values())
				.create(x, startY + rowHeight * 4, buttonWidth, 20,
						Component.translatable("screen.inventorylock.config.icon_position"),
						(btn, value) -> config.iconPosition = value));

		addRenderableWidget(CycleButton.onOffBuilder(config.playSound)
				.create(x, startY + rowHeight * 5, buttonWidth, 20,
						Component.translatable("screen.inventorylock.config.play_sound"),
						(btn, value) -> config.playSound = value));

		addRenderableWidget(CycleButton.onOffBuilder(config.persistLocks)
				.create(x, startY + rowHeight * 6, buttonWidth, 20,
						Component.translatable("screen.inventorylock.config.persist_locks"),
						(btn, value) -> config.persistLocks = value));

		addRenderableWidget(Button.builder(
						Component.translatable("screen.inventorylock.config.clear_locks"),
						btn -> {
							LockManager.clearAll();
							if (this.minecraft != null && this.minecraft.player != null) {
								this.minecraft.player.sendOverlayMessage(
										Component.translatable("message.inventorylock.cleared"));
							}
						})
				.bounds(x, startY + rowHeight * 7, buttonWidth, 20)
				.build());

		addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, btn -> onClose())
				.bounds(centerX - 100, this.height - 28, 200, 20)
				.build());
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		super.extractRenderState(graphics, mouseX, mouseY, a);
		graphics.centeredText(this.font, this.title, this.width / 2, 16, 0xFFFFFFFF);
		graphics.centeredText(this.font,
				Component.translatable("screen.inventorylock.config.keybinds_hint"),
				this.width / 2, this.height - 42, 0xFFA0A0A0);

		// Live slot preview next to the title/top
		int previewX = this.width / 2 + 116;
		int previewY = 48;
		graphics.fill(previewX - 1, previewY - 1, previewX + 17, previewY + 17, 0xFF373737);
		graphics.fill(previewX, previewY, previewX + 16, previewY + 16, 0xFF8B8B8B);
		LockOverlayRenderer.renderSlotOverlay(graphics, previewX, previewY, config);
	}

	@Override
	public void onClose() {
		InventoryLockConfig.save();
		if (this.minecraft != null) {
			this.minecraft.gui.setScreen(parent);
		}
	}

	private static class OpacitySlider extends AbstractSliderButton {
		private final InventoryLockConfig config;

		OpacitySlider(int x, int y, int width, int height, InventoryLockConfig config) {
			super(x, y, width, height, Component.empty(), config.tintOpacityPercent / 80.0);
			this.config = config;
			updateMessage();
		}

		@Override
		protected void updateMessage() {
			setMessage(Component.translatable("screen.inventorylock.config.tint_opacity", config.tintOpacityPercent));
		}

		@Override
		protected void applyValue() {
			config.tintOpacityPercent = (int) Math.round(this.value * 80.0);
		}
	}
}
