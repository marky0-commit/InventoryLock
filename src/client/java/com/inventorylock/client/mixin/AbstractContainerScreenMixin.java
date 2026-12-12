package com.inventorylock.client.mixin;

import com.inventorylock.client.InventoryLockClient;
import com.inventorylock.client.InventoryLockConfig;
import com.inventorylock.client.InventoryLockConfigScreen;
import com.inventorylock.client.LockManager;
import com.inventorylock.client.LockOverlayRenderer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin extends Screen {
	@Shadow
	@Nullable
	protected Slot hoveredSlot;

	protected AbstractContainerScreenMixin(Component title) {
		super(title);
	}

	@Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
	private void inventorylock$onKeyPressed(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
		if (this.minecraft == null || this.minecraft.player == null) {
			return;
		}
		// Don't hijack typing in search/rename fields (Anvil, Creative search, etc.)
		if (this.getFocused() instanceof EditBox editBox && editBox.canConsumeInput()) {
			return;
		}
		if ((Object) this instanceof CreativeModeInventoryScreen creative && creative.isInventoryOpen()) {
			// Creative survival inventory tab is fine; search tab has EditBox focused above.
		}

		if (InventoryLockClient.LOCK_SLOT_KEY.matches(event)) {
			if (this.hoveredSlot != null && this.hoveredSlot.container == this.minecraft.player.getInventory()) {
				LockManager.toggleSlot(this.hoveredSlot.getContainerSlot(), this.minecraft);
				cir.setReturnValue(true);
				return;
			}
		}

		if (InventoryLockClient.OPEN_CONFIG_KEY.matches(event)) {
			this.minecraft.gui.setScreen(new InventoryLockConfigScreen(this));
			cir.setReturnValue(true);
		}
	}

	@Inject(method = "slotClicked(Lnet/minecraft/world/inventory/Slot;IILnet/minecraft/world/inventory/ContainerInput;)V", at = @At("HEAD"), cancellable = true)
	private void inventorylock$onSlotClicked(
			@Nullable Slot slot, int slotId, int buttonNum, ContainerInput containerInput, CallbackInfo ci) {
		if (this.minecraft == null || this.minecraft.player == null) {
			return;
		}

		if (LockManager.isLockedSlot(slot, this.minecraft.player)) {
			ci.cancel();
			return;
		}

		// Prevent hotbar number-key (1-9) or offhand (F / 40) swap with a locked slot
		if (containerInput == ContainerInput.SWAP && LockManager.isLocked(buttonNum)) {
			ci.cancel();
		}
	}

	@Inject(method = "extractSlot", at = @At("TAIL"))
	private void inventorylock$onExtractSlot(
			GuiGraphicsExtractor graphics, Slot slot, int mouseX, int mouseY, CallbackInfo ci) {
		if (this.minecraft != null && LockManager.isLockedSlot(slot, this.minecraft.player)) {
			LockOverlayRenderer.renderSlotOverlay(graphics, slot.x, slot.y, InventoryLockConfig.get());
		}
	}
}
