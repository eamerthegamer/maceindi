package com.example.macedisplay;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Settings stored in .minecraft/config/macedisplay.json (edited through Mod Menu). */
public class Config {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("macedisplay.json");
	private static Config instance = new Config();

	// General
	public boolean enabled = true;
	public boolean onlyWithMace = true;
	public boolean hundredths = true;
	public boolean brackets = true;

	// Height colors (RGB) and where each one starts, in blocks fallen
	public int lowColor = 0xFF5555;
	public int middleColor = 0xFFAA00;
	public int highColor = 0x55FF55;
	public double middleFrom = 3.0;
	public double highFrom = 8.0;

	/** Hide the display until you have fallen at least this far (1.5 is when a smash becomes possible). */
	public double minHeight = 1.5;
	/** Keep showing the last values this long after landing, in milliseconds (a mace hit always clears them at once). */
	public int lingerMs = 0;

	// Layout: size in percent, x/y offset from the screen center in pixels
	public int size = 100;
	public int x = 0;
	public int y = 30;

	// Totem pop prediction
	public boolean showTotemPop = true;
	public boolean showNoPop = true;
	public boolean showDamage = true;
	public int popColor = 0x55FFFF;
	public int killColor = 0xFF5555;
	public int noPopColor = 0xAAAAAA;

	// Elytra pitch readout (only drawn while gliding)
	public boolean showPitch = true;
	public boolean pitchBrackets = true;
	public int pitchColor = 0xFFFFFF;
	public int pitchSize = 100;
	public int pitchX = 0;
	public int pitchY = 30;

	public static Config get() {
		return instance;
	}

	public static void load() {
		if (!Files.exists(FILE)) {
			save();
			return;
		}
		try {
			Config loaded = GSON.fromJson(Files.readString(FILE), Config.class);
			if (loaded != null) {
				instance = loaded;
			}
			save(); // writes any options added in newer versions
		} catch (IOException | RuntimeException e) {
			System.err.println("[macedisplay] Could not read config: " + e);
		}
	}

	public static void save() {
		try {
			Files.writeString(FILE, GSON.toJson(instance));
		} catch (IOException e) {
			System.err.println("[macedisplay] Could not save config: " + e);
		}
	}
}
