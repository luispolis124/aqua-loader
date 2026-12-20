package com.github.luispolis124.aqualoader.bootstrap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Method;

/**
 * Hands off execution to the target Minecraft main class after mods are loaded.
 */
public final class GameLauncher {

    private static final Logger LOGGER = LoggerFactory.getLogger("AquaLoader");
    private static final String DEFAULT_MAIN_CLASS = "net.minecraft.client.main.Main";

    private GameLauncher() {
    }

    public static void launch(String[] args) {
        launch(DEFAULT_MAIN_CLASS, args);
    }

    public static void launch(String mainClassName, String[] args) {
        try {
            Class<?> mainClass = Class.forName(mainClassName);
            Method mainMethod = mainClass.getMethod("main", String[].class);

            LOGGER.info("Handing off execution to {}", mainClassName);
            mainMethod.invoke(null, (Object) args);
        } catch (ClassNotFoundException e) {
            LOGGER.warn("Target game class '{}' not found on classpath. Running in standalone mode.", mainClassName);
        } catch (ReflectiveOperationException e) {
            LOGGER.error("Failed to invoke game entrypoint '{}'", mainClassName, e);
        }
    }
}
