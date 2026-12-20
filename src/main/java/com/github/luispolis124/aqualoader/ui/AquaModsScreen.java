package com.github.luispolis124.aqualoader.ui;

import com.github.luispolis124.aqualoader.metadata.ModMetadata;

import java.util.List;
import java.util.Objects;

/**
 * Conceptual UI model for the Aqua Loader mod list screen.
 * Designed to stay decoupled from obfuscated Minecraft rendering classes.
 */
public final class AquaModsScreen {

    public static final String BUTTON_LABEL = "Aqua Mods";
    public static final String SCREEN_TITLE = "Aqua Loader — Mods";

    private final List<ModMetadata> mods;
    private int selectedIndex;

    public AquaModsScreen(List<ModMetadata> mods) {
        this.mods = List.copyOf(Objects.requireNonNull(mods, "mods"));
        this.selectedIndex = this.mods.isEmpty() ? -1 : 0;
    }

    public String getButtonLabel() {
        return BUTTON_LABEL;
    }

    public String getScreenTitle() {
        return SCREEN_TITLE;
    }

    public List<ModMetadata> getMods() {
        return mods;
    }

    public ModMetadata getSelectedMod() {
        if (selectedIndex < 0 || selectedIndex >= mods.size()) {
            return null;
        }
        return mods.get(selectedIndex);
    }

    public void selectMod(int index) {
        if (index >= 0 && index < mods.size()) {
            this.selectedIndex = index;
        }
    }

    public String buildDetailsSummary() {
        ModMetadata mod = getSelectedMod();
        if (mod == null) {
            return "Nenhum mod carregado na pasta mods/.";
        }

        String authors = (mod.authors() == null || mod.authors().isEmpty())
                ? "Desconhecido"
                : String.join(", ", mod.authors());

        return """
                Nome: %s
                ID: %s
                Versão: %s
                Autores: %s
                Entrypoint: %s
                Descrição: %s
                """.formatted(
                mod.name(),
                mod.id(),
                mod.version(),
                authors,
                mod.entrypoint(),
                mod.description() == null ? "" : mod.description()
        );
    }
}
