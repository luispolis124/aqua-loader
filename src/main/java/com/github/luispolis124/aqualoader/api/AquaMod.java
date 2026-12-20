package com.github.luispolis124.aqualoader.api;

/**
 * Base entrypoint interface implemented by all mods loaded by Aqua Loader.
 */
public interface AquaMod {

    /**
     * Called when Aqua Loader initializes the mod.
     */
    void onInitialize();
}
