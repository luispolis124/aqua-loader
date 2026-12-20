package com.github.luispolis124.aqualoader;

import com.github.luispolis124.aqualoader.api.AquaMod;
import com.github.luispolis124.aqualoader.bootstrap.GameLauncher;
import com.github.luispolis124.aqualoader.metadata.ModMetadata;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.stream.Stream;

/**
 * Core bootstrap class for Aqua Loader.
 */
public final class AquaLoader {

    private static final Logger LOGGER = LoggerFactory.getLogger("AquaLoader");
    private static final Gson GSON = new GsonBuilder().create();
    private static final String METADATA_FILE = "aqua.mod.json";

    private final Path modsDir;
    private final List<ModMetadata> loadedMods = new ArrayList<>();

    public AquaLoader(Path modsDir) {
        this.modsDir = modsDir;
    }

    public void loadMods() {
        try {
            Files.createDirectories(modsDir);
        } catch (IOException e) {
            LOGGER.error("Failed to create mods directory at {}", modsDir, e);
            return;
        }

        List<Path> jarFiles;
        try (Stream<Path> stream = Files.list(modsDir)) {
            jarFiles = stream
                    .filter(path -> Files.isRegularFile(path) && path.toString().endsWith(".jar"))
                    .toList();
        } catch (IOException e) {
            LOGGER.error("Failed to scan mods directory at {}", modsDir, e);
            return;
        }

        if (jarFiles.isEmpty()) {
            LOGGER.info("No mods found in {}", modsDir.toAbsolutePath());
            return;
        }

        LOGGER.info("Found {} mod archive(s) in {}", jarFiles.size(), modsDir.toAbsolutePath());
        for (Path jarPath : jarFiles) {
            loadSingleMod(jarPath);
        }
    }

    private void loadSingleMod(Path jarPath) {
        try (JarFile jarFile = new JarFile(jarPath.toFile())) {
            JarEntry entry = jarFile.getJarEntry(METADATA_FILE);
            if (entry == null) {
                LOGGER.warn("Skipping {} (missing {})", jarPath.getFileName(), METADATA_FILE);
                return;
            }

            ModMetadata metadata;
            try (InputStreamReader reader = new InputStreamReader(
                    jarFile.getInputStream(entry), StandardCharsets.UTF_8)) {
                metadata = GSON.fromJson(reader, ModMetadata.class);
            }

            if (metadata == null || !metadata.isValid()) {
                LOGGER.error("Invalid {} in {}", METADATA_FILE, jarPath.getFileName());
                return;
            }

            URL[] urls = new URL[]{jarPath.toUri().toURL()};
            URLClassLoader modClassLoader = new URLClassLoader(urls, AquaLoader.class.getClassLoader());
            Class<?> entrypointClass = Class.forName(metadata.entrypoint(), true, modClassLoader);

            if (!AquaMod.class.isAssignableFrom(entrypointClass)) {
                LOGGER.error("Entrypoint {} in mod '{}' does not implement AquaMod",
                        metadata.entrypoint(), metadata.id());
                return;
            }

            AquaMod mod = (AquaMod) entrypointClass.getDeclaredConstructor().newInstance();
            mod.onInitialize();
            loadedMods.add(metadata);

            LOGGER.info("Loaded mod '{}' ({}) v{}", metadata.name(), metadata.id(), metadata.version());
        } catch (Exception e) {
            LOGGER.error("Failed to load mod from {}", jarPath.getFileName(), e);
        }
    }

    public List<ModMetadata> getLoadedMods() {
        return Collections.unmodifiableList(loadedMods);
    }

    public static void main(String[] args) {
        Path modsDir = Path.of("mods");
        LOGGER.info("Starting Aqua Loader prototype...");
        new AquaLoader(modsDir).loadMods();
        GameLauncher.launch(args);
    }
}
