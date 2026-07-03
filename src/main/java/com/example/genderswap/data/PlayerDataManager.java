package com.example.genderswap.data;

import com.example.genderswap.GenderSwapMod;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.WorldSavePath;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Loads and saves all player data as JSON inside the world save folder
 * ({@code <world>/data/gender_swap_challenge.json}), so it survives death,
 * logout and server restarts in both singleplayer and multiplayer.
 */
public final class PlayerDataManager {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Type DATA_TYPE = new TypeToken<Map<UUID, PlayerData>>() {}.getType();

	private static Map<UUID, PlayerData> players = new HashMap<>();
	private static Path dataFile;

	private PlayerDataManager() {
	}

	public static void load(MinecraftServer server) {
		dataFile = server.getSavePath(WorldSavePath.ROOT).resolve("data").resolve(GenderSwapMod.MOD_ID + ".json");
		players = new HashMap<>();
		if (Files.exists(dataFile)) {
			try (Reader reader = Files.newBufferedReader(dataFile)) {
				Map<UUID, PlayerData> loaded = GSON.fromJson(reader, DATA_TYPE);
				if (loaded != null) {
					players = loaded;
				}
			} catch (IOException e) {
				GenderSwapMod.LOGGER.error("Failed to load player data", e);
			}
		}
	}

	public static void save() {
		if (dataFile == null) {
			return;
		}
		try {
			Files.createDirectories(dataFile.getParent());
			try (Writer writer = Files.newBufferedWriter(dataFile)) {
				GSON.toJson(players, DATA_TYPE, writer);
			}
		} catch (IOException e) {
			GenderSwapMod.LOGGER.error("Failed to save player data", e);
		}
	}

	public static PlayerData get(PlayerEntity player) {
		return get(player.getUuid());
	}

	public static PlayerData get(UUID uuid) {
		return players.computeIfAbsent(uuid, key -> new PlayerData());
	}

	/** Call after modifying a {@link PlayerData} so changes hit the disk. */
	public static void markDirty() {
		save();
	}
}
