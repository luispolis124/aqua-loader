package com.github.luispolis124.aqualoader.metadata;

import com.google.gson.Gson;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModMetadataTest {

    private final Gson gson = new Gson();

    @Test
    void parsesValidMetadata() {
        String json = """
                {
                  "id": "examplemod",
                  "name": "Example Mod",
                  "version": "1.0.0",
                  "description": "A test mod for Aqua Loader.",
                  "authors": ["Luis Felipe"],
                  "entrypoint": "com.example.ExampleMod"
                }
                """;

        ModMetadata metadata = gson.fromJson(json, ModMetadata.class);

        assertTrue(metadata.isValid());
        assertEquals("examplemod", metadata.id());
        assertEquals("Example Mod", metadata.name());
        assertEquals("1.0.0", metadata.version());
        assertEquals("com.example.ExampleMod", metadata.entrypoint());
    }

    @Test
    void rejectsMissingRequiredFields() {
        String json = """
                {
                  "name": "Broken Mod",
                  "version": "1.0.0"
                }
                """;

        ModMetadata metadata = gson.fromJson(json, ModMetadata.class);

        assertFalse(metadata.isValid());
    }

    @Test
    void rejectsBlankEntrypoint() {
        String json = """
                {
                  "id": "blankentry",
                  "name": "Blank Entry",
                  "version": "0.1.0",
                  "entrypoint": "   "
                }
                """;

        ModMetadata metadata = gson.fromJson(json, ModMetadata.class);

        assertFalse(metadata.isValid());
    }
}
