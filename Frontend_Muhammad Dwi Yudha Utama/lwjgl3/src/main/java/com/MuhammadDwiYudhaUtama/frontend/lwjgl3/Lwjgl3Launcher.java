
package com.MuhammadDwiYudhaUtama.frontend.lwjgl3;

import com.MuhammadDwiYudhaUtama.frontend.Main;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;

public class Lwjgl3Launcher {

    public static void main(String[] args) {
        if (StartupHelper.startNewJvmIfRequired()) {
            return;
        }

        createApplication();
    }

    private static Lwjgl3Application createApplication() {
        return new Lwjgl3Application(
            new Main(),
            getDefaultConfiguration()
        );
    }

    private static Lwjgl3ApplicationConfiguration
    getDefaultConfiguration() {

        Lwjgl3ApplicationConfiguration configuration =
            new Lwjgl3ApplicationConfiguration();

        configuration.setTitle(
            "MuhammadDwiYudhaUtama_OOP_FE"
        );

        configuration.useVsync(true);

        configuration.setForegroundFPS(
            Lwjgl3ApplicationConfiguration
                .getDisplayMode()
                .refreshRate + 1
        );

        // 16:9 desktop window.
        // FitViewport handles other window sizes.
        configuration.setWindowedMode(
            1600,
            900
        );

        configuration.setWindowIcon(
            "libgdx128.png",
            "libgdx64.png",
            "libgdx32.png",
            "libgdx16.png"
        );

        return configuration;
    }
}
