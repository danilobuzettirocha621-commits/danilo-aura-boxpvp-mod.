package com.boxpvp.viewmodel;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Configuracao salva em .minecraft/config/boxpvp_viewmodel.json
 */
public class ViewmodelConfig {

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("boxpvp_viewmodel.json");

	private static ViewmodelConfig instance = new ViewmodelConfig();

	/** Liga/desliga todo o mod sem precisar tirar da pasta mods. */
	public boolean enabled = true;

	public HandConfig mainHand = new HandConfig();
	public HandConfig offHand = new HandConfig();

	public static class HandConfig {
		// Posicao (em blocos, relativo a posicao padrao do item)
		public float x = 0f;
		public float y = 0f;
		public float z = 0f;
		// Rotacao em graus
		public float rotX = 0f;
		public float rotY = 0f;
		public float rotZ = 0f;
		// Tamanho (1.0 = normal)
		public float scale = 1f;

		public void reset() {
			x = 0f;
			y = 0f;
			z = 0f;
			rotX = 0f;
			rotY = 0f;
			rotZ = 0f;
			scale = 1f;
		}
	}

	public static ViewmodelConfig get() {
		return instance;
	}

	public static void load() {
		if (!Files.exists(FILE)) {
			save();
			return;
		}
		try (Reader reader = Files.newBufferedReader(FILE)) {
			ViewmodelConfig loaded = GSON.fromJson(reader, ViewmodelConfig.class);
			if (loaded != null) {
				if (loaded.mainHand == null) loaded.mainHand = new HandConfig();
				if (loaded.offHand == null) loaded.offHand = new HandConfig();
				instance = loaded;
			}
		} catch (Exception e) {
			ViewmodelMod.LOGGER.error("Falha ao ler a config, usando valores padrao", e);
		}
	}

	public static void save() {
		try (Writer writer = Files.newBufferedWriter(FILE)) {
			GSON.toJson(instance, writer);
		} catch (IOException e) {
			ViewmodelMod.LOGGER.error("Falha ao salvar a config", e);
		}
	}
}
