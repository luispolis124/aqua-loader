package com.github.luispolis124.aqualoader;

import com.github.luispolis124.aqualoader.api.AquaMod;
import com.github.luispolis124.aqualoader.api.ModContainer;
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
import java.util.HashSet;
import java.util.List;
import java.util.Set;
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

    private static volatile AquaLoader activeInstance;

    private final Path modsDir;
    private final List<ModContainer> loadedContainers = new ArrayList<>();
    private final Set<String> loadedModIds = new HashSet<>();

    public AquaLoader(Path modsDir) {
        this.modsDir = modsDir;
    }

    public void loadMods() {
        activeInstance = this;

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
        URLClassLoader modClassLoader = null;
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

            if (loadedModIds.contains(metadata.id())) {
                LOGGER.error("Duplicate mod id '{}' in {} — skipping", metadata.id(), jarPath.getFileName());
                return;
            }

            URL[] urls = new URL[]{jarPath.toUri().toURL()};
            modClassLoader = new URLClassLoader(urls, AquaLoader.class.getClassLoader());
            Class<?> entrypointClass = Class.forName(metadata.entrypoint(), true, modClassLoader);

            if (!AquaMod.class.isAssignableFrom(entrypointClass)) {
                LOGGER.error("Entrypoint {} in mod '{}' does not implement AquaMod",
                        metadata.entrypoint(), metadata.id());
                closeQuietly(modClassLoader);
                return;
            }

            AquaMod mod = (AquaMod) entrypointClass.getDeclaredConstructor().newInstance();
            mod.onInitialize();

            ModContainer container = new ModContainer(metadata, jarPath, modClassLoader, mod);
            loadedContainers.add(container);
            loadedModIds.add(metadata.id());

            LOGGER.info("Loaded mod '{}' ({}) v{}", metadata.name(), metadata.id(), metadata.version());
        } catch (Exception e) {
            closeQuietly(modClassLoader);
            LOGGER.error("Failed to load mod from {}", jarPath.getFileName(), e);
        }
    }

    private static void closeQuietly(URLClassLoader classLoader) {
        if (classLoader != null) {
            try {
                classLoader.close();
            } catch (IOException ignored) {
            }
        }
    }

    public List<ModContainer> getLoadedContainers() {
        return Collections.unmodifiableList(loadedContainers);
    }

    public List<ModMetadata> getLoadedMods() {
        return loadedContainers.stream()
                .map(ModContainer::metadata)
                .toList();
    }

    public static AquaLoader getActiveInstance() {
        return activeInstance;
    }

    public static void main(String[] args) {
        Path modsDir = Path.of("mods");
        LOGGER.info("Starting Aqua Loader prototype...");
        new AquaLoader(modsDir).loadMods();
        GameLauncher.launch(args);
    }
}
