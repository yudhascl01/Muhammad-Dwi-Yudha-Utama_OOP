
package com.MuhammadDwiYudhaUtama.frontend.systems;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import com.MuhammadDwiYudhaUtama.frontend.commands.Command;
import com.MuhammadDwiYudhaUtama.frontend.commands.InputHandler;

import com.MuhammadDwiYudhaUtama.frontend.objects.GameObject;
import com.MuhammadDwiYudhaUtama.frontend.objects.Player;

import com.MuhammadDwiYudhaUtama.frontend.observers.GameObserver;

import com.MuhammadDwiYudhaUtama.frontend.states.StageClearState;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class StageFacade {

    private static final float PLAYFIELD_WIDTH =
        416f;

    private static final float PLAYFIELD_HEIGHT =
        464f;

    private final List<GameObject> entities =
        new ArrayList<>();

    private final BulletManager bulletManager =
        new BulletManager();

    private final CollisionReferee collisionReferee =
        new CollisionReferee();

    private final InputHandler inputHandler =
        new InputHandler();

    private final Player player;

    /*
     * Tidak final, karena StageFacade yang sama
     * akan berpindah dari Stage 1 ke Stage 2.
     */
    private boolean stage2;

    private LevelWaveManager waveManager;

    // ====================================================
    // Constructor
    // ====================================================

    public StageFacade(GameObserver hud) {
        this(hud, false);
    }

    public StageFacade(
        GameObserver hud,
        boolean stage2
    ) {

        this.stage2 = stage2;

        player = EntityFactory.createPlayer(
            200,
            50,
            "Reimu Hakurei",
            100,
            0,
            3
        );

        player.registerObserver(hud);

        entities.add(player);

        bulletManager.setEntities(
            entities
        );

        inputHandler.setEntities(
            entities
        );

        waveManager = new LevelWaveManager(
            entities,
            bulletManager,
            player,
            stage2
        );
    }

    // ====================================================
    // Core Methods
    // ====================================================

    public void update(float delta) {

        if (
            !isStageClear()
                && !isGameOver()
        ) {

            for (
                Command command :
                inputHandler.handleInput(delta)
            ) {
                command.execute(
                    player,
                    bulletManager
                );
            }

            waveManager.update(delta);

            updateAndClean(
                entities,
                delta,
                PLAYFIELD_WIDTH,
                PLAYFIELD_HEIGHT
            );

            bulletManager.update(
                delta,
                PLAYFIELD_WIDTH,
                PLAYFIELD_HEIGHT
            );

            collisionReferee.resolveCollisions(
                player,
                entities,
                bulletManager
            );
        }
    }

    // ====================================================
    // Stage Transition
    // ====================================================

    /**
     * Memulai Stage 2 setelah Stage 1 clear.
     *
     * Player, score, lives, dan status player
     * dipertahankan karena object Player tidak dibuat
     * ulang.
     */
    public void startStage2() {

        if (stage2) {
            return;
        }

        if (!isStageClear()) {
            return;
        }

        // Tandai facade sebagai Stage 2.
        stage2 = true;

        // Bersihkan seluruh entity Stage 1.
        entities.clear();

        // Pertahankan player yang sama.
        entities.add(player);

        // Bersihkan bullet dari Stage 1.
        bulletManager.clearEnemyBullets();

        bulletManager.clearPlayerBullets();

        /*
         * Buat wave manager Stage 2 dengan player
         * dan entity list yang sama.
         */
        waveManager = new LevelWaveManager(
            entities,
            bulletManager,
            player,
            true
        );
    }

    // ====================================================
    // Stage State
    // ====================================================

    public boolean isStageClear() {

        return waveManager != null
            && waveManager.getCurrentState()
            instanceof StageClearState;
    }

    public boolean isGameOver() {
        return player.isGameOver();
    }

    // ====================================================
    // Restart
    // ====================================================

    public void restart() {

        entities.clear();

        bulletManager.clearEnemyBullets();

        bulletManager.clearPlayerBullets();

        entities.add(player);

        player.resetGame();

        waveManager = new LevelWaveManager(
            entities,
            bulletManager,
            player,
            stage2
        );
    }

    // ====================================================
    // Render Background
    // ====================================================


    public void renderBackground(
        SpriteBatch batch
    ) {
        if (batch == null) {
            return;
        }

        Texture background =
            AssetManager.getInstance()
                .loadTexture(
                    "stage2_background.png"
                );

        if (background != null) {

            float textureAspect =
                (float) background.getWidth()
                    / background.getHeight();

            float playfieldAspect =
                PLAYFIELD_WIDTH
                    / PLAYFIELD_HEIGHT;

            float u = 0f;
            float v = 0f;
            float u2 = 1f;
            float v2 = 1f;

            if (textureAspect > playfieldAspect) {

                float visibleWidth =
                    playfieldAspect / textureAspect;

                u = (1f - visibleWidth) / 2f;
                u2 = 1f - u;

            } else if (textureAspect < playfieldAspect) {

                float visibleHeight =
                    textureAspect / playfieldAspect;

                v = (1f - visibleHeight) / 2f;
                v2 = 1f - v;
            }

            batch.draw(
                background,
                0f,
                0f,
                PLAYFIELD_WIDTH,
                PLAYFIELD_HEIGHT,
                u,
                v,
                u2,
                v2
            );
        }
    }


    // ====================================================
    // Render Entities
    // ====================================================

    public void render(
        SpriteBatch batch
    ) {

        for (
            GameObject entity :
            entities
        ) {

            if (!entity.isDestroyed()) {
                entity.render(batch);
            }
        }

        bulletManager.render(batch);
    }

    // ====================================================
    // Render Overlay
    // ====================================================

    public void renderOverlay(
        ShapeRenderer shapeRenderer
    ) {

        player.renderFocusIndicator(
            shapeRenderer
        );
    }

    // ====================================================
    // Query
    // ====================================================

    public long getScore() {
        return player.getScore();
    }

    // ====================================================
    // Helper
    // ====================================================

    public <T extends GameObject> void updateAndClean(
        List<T> list,
        float delta,
        float screenWidth,
        float screenHeight
    ) {

        Iterator<T> iterator =
            list.iterator();

        while (iterator.hasNext()) {

            T entity = iterator.next();

            entity.update(delta);

            if (
                entity.isOffScreen(
                    screenWidth,
                    screenHeight
                )
                    || entity.isDestroyed()
            ) {
                iterator.remove();
            }
        }
    }
}
