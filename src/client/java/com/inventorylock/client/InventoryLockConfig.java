package com.inventorylock.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

public class InventoryLockConfig {
	private static final Logger LOGGER = LoggerFactory.getLogger("inventorylock");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("inventorylock.json");
	private static InventoryLockConfig instance;

	public LockColor lockColor = LockColor.GOLD;
	public IconPosition iconPosition = IconPosition.TOP_LEFT;
	public boolean showIcon = true;
	public boolean showBorder = true;
	public int tintOpacityPercent = 25;
	public boolean playSound = true;
	public boolean persistLocks = true;
	public Set<Integer> lockedSlots = new HashSet<>();

	public enum LockColor {
		GOLD("Gold", 0xFFFFB800),
		RED("Red", 0xFFFF4444),
		CYAN("Cyan", 0xFF00D4FF),
		GREEN("Green", 0xFF44DD55),
		PURPLE("Purple", 0xFFBB66FF),
		WHITE("White", 0xFFFFFFFF);

		private final String label;
		private final int argb;

		LockColor(String label, int argb) {
			this.label = label;
			this.argb = argb;
		}

		public String label() {
			return label;
		}

		public int argb() {
			return argb;
		}
	}

	public enum IconPosition {
		TOP_LEFT("Top Left"),
		TOP_RIGHT("Top Right"),
		BOTTOM_LEFT("Bottom Left"),
		BOTTOM_RIGHT("Bottom Right");

		private final String label;

		IconPosition(String label) {
			this.label = label;
		}

		public String label() {
			return label;
		}
	}

	public static InventoryLockConfig get() {
		if (instance == null) {
			load();
		}
		return instance;
	}

	public static void load() {
		if (Files.exists(CONFIG_PATH)) {
			try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
				InventoryLockConfig loaded = GSON.fromJson(reader, InventoryLockConfig.class);
				if (loaded != null) {
					if (loaded.lockColor == null) loaded.lockColor = LockColor.GOLD;
					if (loaded.iconPosition == null) loaded.iconPosition = IconPosition.TOP_LEFT;
					if (loaded.lockedSlots == null) loaded.lockedSlots = new HashSet<>();
					loaded.tintOpacityPercent = Math.clamp(loaded.tintOpacityPercent, 0, 80);
					instance = loaded;
					return;
				}
			} catch (Exception e) {
				LOGGER.warn("Failed to read InventoryLock config, using defaults", e);
			}
		}
		instance = new InventoryLockConfig();
		save();
	}

	public static void save() {
		InventoryLockConfig cfg = get();
		try {
			Files.createDirectories(CONFIG_PATH.getParent());
			try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
				GSON.toJson(cfg, writer);
			}
		} catch (IOException e) {
			LOGGER.warn("Failed to save InventoryLock config", e);
		}
	}
}
