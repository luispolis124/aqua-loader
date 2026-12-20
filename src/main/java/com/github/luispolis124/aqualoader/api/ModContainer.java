package com.github.luispolis124.aqualoader.api;

import com.github.luispolis124.aqualoader.metadata.ModMetadata;

import java.nio.file.Path;
import java.util.Objects;

/**
 * Holds metadata, source archive path, and classloader for a loaded mod.
 */
public record ModContainer(
        ModMetadata metadata,
        Path jarPath,
        ClassLoader classLoader,
        AquaMod instance
) {
    public ModContainer {
        Objects.requireNonNull(metadata, "metadata");
        Objects.requireNonNull(jarPath, "jarPath");
        Objects.requireNonNull(classLoader, "classLoader");
        Objects.requireNonNull(instance, "instance");
    }

    public String id() {
        return metadata.id();
    }
}
