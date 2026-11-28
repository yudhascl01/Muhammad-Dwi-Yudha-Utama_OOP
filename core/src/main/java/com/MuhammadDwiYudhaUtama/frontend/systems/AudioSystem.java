
package com.MuhammadDwiYudhaUtama.frontend.systems;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;

public class AudioSystem {

    private static AudioSystem instance;

    private Music bgm;
    private Sound bulletShot;
    private Sound enemyDeath;
    private Sound itemPickup;

    private boolean initialized;

    private AudioSystem() {
    }

    public static AudioSystem getInstance() {
        if (instance == null) {
            instance = new AudioSystem();
        }

        return instance;
    }

    public void init() {
        if (initialized) {
            return;
        }

        if (
            Gdx.audio == null
                || Gdx.files == null
        ) {
            if (Gdx.app != null) {
                Gdx.app.error(
                    "AudioSystem",
                    "LibGDX audio backend is not ready."
                );
            }

            return;
        }

        try {
            bgm = loadMusic("audio/bgm.wav");

            if (bgm != null) {
                bgm.setLooping(true);
                bgm.setVolume(0.50f);
            }

            bulletShot =
                loadSound("audio/bullet_shoot.wav");

            enemyDeath =
                loadSound("audio/enemy_death.wav");

            itemPickup =
                loadSound("audio/item_pickup.wav");

            initialized =
                bgm != null
                    || bulletShot != null
                    || enemyDeath != null
                    || itemPickup != null;

            if (Gdx.app != null) {
                Gdx.app.log(
                    "AudioSystem",
                    initialized
                        ? "Audio resources loaded."
                        : "No audio resources were loaded."
                );
            }

        } catch (Exception exception) {
            if (Gdx.app != null) {
                Gdx.app.error(
                    "AudioSystem",
                    "Audio initialization failed.",
                    exception
                );
            }

            dispose();
        }
    }

    private Music loadMusic(String path) {
        if (!Gdx.files.internal(path).exists()) {
            Gdx.app.error(
                "AudioSystem",
                "Missing BGM file: " + path
            );

            return null;
        }

        return Gdx.audio.newMusic(
            Gdx.files.internal(path)
        );
    }

    private Sound loadSound(String path) {
        if (!Gdx.files.internal(path).exists()) {
            Gdx.app.error(
                "AudioSystem",
                "Missing sound file: " + path
            );

            return null;
        }

        return Gdx.audio.newSound(
            Gdx.files.internal(path)
        );
    }

    public void playBgm() {
        if (bgm == null) {
            if (Gdx.app != null) {
                Gdx.app.error(
                    "AudioSystem",
                    "BGM object is null; check assets/audio/bgm.wav."
                );
            }

            return;
        }

        if (!bgm.isPlaying()) {
            bgm.play();

            if (Gdx.app != null) {
                Gdx.app.log(
                    "AudioSystem",
                    "BGM playback started."
                );
            }
        }
    }

    public void stopBgm() {
        if (bgm != null) {
            bgm.stop();
        }
    }

    public void setBgmVolume(float volume) {
        if (bgm != null) {
            bgm.setVolume(
                Math.max(
                    0f,
                    Math.min(1f, volume)
                )
            );
        }
    }

    public void playBulletShot() {
        if (bulletShot != null) {
            bulletShot.play(0.7f);
        }
    }

    public void playEnemyDeath() {
        if (enemyDeath != null) {
            enemyDeath.play(0.8f);
        }
    }

    public void playItemPickup() {
        if (itemPickup != null) {
            itemPickup.play(0.8f);
        }
    }

    public boolean isInitialized() {
        return initialized;
    }

    public void dispose() {
        if (bgm != null) {
            bgm.stop();
            bgm.dispose();
            bgm = null;
        }

        if (bulletShot != null) {
            bulletShot.dispose();
            bulletShot = null;
        }

        if (enemyDeath != null) {
            enemyDeath.dispose();
            enemyDeath = null;
        }

        if (itemPickup != null) {
            itemPickup.dispose();
            itemPickup = null;
        }

        initialized = false;
    }
}
