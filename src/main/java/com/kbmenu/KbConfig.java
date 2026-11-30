package com.kbmenu;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class KbConfig {
	public enum Direction {
		RIGHT("Rechts", 90f),
		LEFT("Links", -90f),
		BACK("Hinten", 180f);

		public final String label;
		public final float degrees;

		Direction(String label, float degrees) {
			this.label = label;
			this.degrees = degrees;
		}
	}

	private static final Logger LOGGER = LoggerFactory.getLogger("kbmenu");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("kbmenu.json");
	private static KbConfig instance = new KbConfig();

	public boolean enabled = true;
	public Direction direction = Direction.BACK;
	public int delayTicks = 1;
	/** GLFW-Code der gebundenen Taste oder Maustaste, -1 = nicht gebunden. */
	public int keyCode = -1;
	public boolean mouse = false;

	public static KbConfig get() {
		return instance;
	}

	public static void load() {
		if (!Files.exists(PATH)) {
			instance.save();
			return;
		}
		try {
			KbConfig loaded = GSON.fromJson(Files.readString(PATH), KbConfig.class);
			if (loaded != null) {
				if (loaded.direction == null) loaded.direction = Direction.BACK;
				loaded.delayTicks = Math.max(1, Math.min(3, loaded.delayTicks));
				instance = loaded;
			}
		} catch (Exception e) {
			LOGGER.error("Konnte kbmenu.json nicht lesen, benutze Standardwerte", e);
		}
	}

	public void save() {
		try {
			Files.writeString(PATH, GSON.toJson(this));
		} catch (IOException e) {
			LOGGER.error("Konnte kbmenu.json nicht speichern", e);
		}
	}
}
