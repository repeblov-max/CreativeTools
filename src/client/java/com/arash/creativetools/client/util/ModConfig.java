package com.arash.creativetools.client.util;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Persists the toggle flags between game sessions. */
public final class ModConfig {
    private static final Gson GSON = new Gson();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("creativetools.json");

    private ModConfig() {
    }

    public static void load() {
        if (!Files.exists(FILE)) {
            return;
        }
        try (Reader reader = Files.newBufferedReader(FILE, StandardCharsets.UTF_8)) {
            JsonObject json = GSON.fromJson(reader, JsonObject.class);
            if (json == null) {
                return;
            }
            ModState.copyEnabled = bool(json, "copy", false);
            ModState.sortEnabled = bool(json, "sort", false);
            ModState.deleteEnabled = bool(json, "delete", false);
        } catch (Exception ignored) {
            // A broken config should never prevent the game from starting.
        }
    }

    public static void save() {
        try {
            JsonObject json = new JsonObject();
            json.addProperty("copy", ModState.copyEnabled);
            json.addProperty("sort", ModState.sortEnabled);
            json.addProperty("delete", ModState.deleteEnabled);
            Files.createDirectories(FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(FILE, StandardCharsets.UTF_8)) {
                GSON.toJson(json, writer);
            }
        } catch (Exception ignored) {
            // Best effort only.
        }
    }

    private static boolean bool(JsonObject json, String key, boolean fallback) {
        return json.has(key) && json.get(key).isJsonPrimitive() && json.get(key).getAsBoolean();
    }
}
