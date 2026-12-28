package com.universalclient.core;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public final class Config {
	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("vesper.json");
	}

	public static void save() {
		JsonObject root = new JsonObject();
		for (Module m : Modules.ALL) {
			JsonObject o = new JsonObject();
			o.addProperty("enabled", m.enabled);
			o.addProperty("key", m.key);
			o.addProperty("keyName", m.keyName);
			for (Setting s : m.settings) o.addProperty(s.name, s.value);
			root.add(m.name, o);
		}
		try {
			Files.writeString(file(), new GsonBuilder().setPrettyPrinting().create().toJson(root));
		} catch (Exception e) {
			System.err.println("[Vesper] could not save config: " + e);
		}
	}

	public static void load() {
		if (!Files.exists(file())) return;
		try {
			JsonObject root = JsonParser.parseString(Files.readString(file())).getAsJsonObject();
			for (Module m : Modules.ALL) {
				JsonObject o = root.getAsJsonObject(m.name);
				if (o == null) continue;
				if (o.has("enabled")) m.enabled = o.get("enabled").getAsBoolean();
				if (o.has("key")) m.key = o.get("key").getAsInt();
				if (o.has("keyName")) m.keyName = o.get("keyName").getAsString();
				for (Setting s : m.settings) if (o.has(s.name)) s.set(o.get(s.name).getAsDouble());
			}
		} catch (Exception e) {
			System.err.println("[Vesper] could not load config: " + e);
		}
	}
}
