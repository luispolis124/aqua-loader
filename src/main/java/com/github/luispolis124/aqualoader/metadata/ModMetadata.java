package com.github.luispolis124.aqualoader.metadata;

import java.util.List;

/**
 * Represents the contents of an {@code aqua.mod.json} metadata file.
 */
public record ModMetadata(
        String id,
        String name,
        String version,
        String description,
        List<String> authors,
        String entrypoint
) {
    public boolean isValid() {
        return id != null && !id.isBlank()
                && version != null && !version.isBlank()
                && entrypoint != null && !entrypoint.isBlank();
    }
}
