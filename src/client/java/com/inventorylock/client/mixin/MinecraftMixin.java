package com.inventorylock.client.mixin;

import com.inventorylock.client.LockManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.LocalPlayer;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
	@Shadow
	@Nullable
	public LocalPlayer player;

	@Shadow
	@Final
	public Options options;

	@Inject(method = "handleKeybinds", at = @At("HEAD"))
	private void inventorylock$onHandleKeybinds(CallbackInfo ci) {
		if (this.player == null) {
			return;
		}
		int selected = this.player.getInventory().getSelectedSlot();
		if (LockManager.isLocked(selected)) {
			while (this.options.keyDrop.consumeClick()) {
				// Drain drop key presses when the selected hotbar slot is locked
			}
		}
		if (LockManager.isLocked(selected) || LockManager.isLocked(40)) {
			while (this.options.keySwapOffhand.consumeClick()) {
				// Drain offhand swap key presses when either mainhand or offhand slot is locked
			}
		}
	}
}
