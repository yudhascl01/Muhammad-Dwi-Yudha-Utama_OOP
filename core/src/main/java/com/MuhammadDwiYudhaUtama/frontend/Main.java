
package com.MuhammadDwiYudhaUtama.frontend;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

import com.MuhammadDwiYudhaUtama.frontend.network.ScoreboardFacade;
import com.MuhammadDwiYudhaUtama.frontend.systems.AssetManager;
import com.MuhammadDwiYudhaUtama.frontend.systems.AudioSystem;
import com.MuhammadDwiYudhaUtama.frontend.systems.StageFacade;
import com.MuhammadDwiYudhaUtama.frontend.ui.GameHUD;

public class Main extends ApplicationAdapter {

    public static final String PLAYER_NAME =
        "Muhammad Dwi Yudha Utama";

    private static final int LEADERBOARD_SIZE = 5;

    private SpriteBatch batch;
    private GameHUD gameHUD;
    private StageFacade stage;
    private ScoreboardFacade scoreboard;
    private FitViewport viewport;

    /*
     * stageNumber:
     * 1 = Stage 1 (Rumia)
     * 2 = Stage 2 (Cirno)
     */
    private int stageNumber = 1;

    private boolean scoreSubmitted;

    // ====================================================
    // Create
    // ====================================================

    @Override
    public void create() {

        batch = new SpriteBatch();

        gameHUD = new GameHUD();

        OrthographicCamera camera =
            new OrthographicCamera();

        viewport = new FitViewport(
            GameHUD.DESIGN_WIDTH,
            GameHUD.DESIGN_HEIGHT,
            camera
        );

        viewport.update(
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight(),
            true
        );

        AssetManager.getInstance().init();

        // Inisialisasi audio setelah LibGDX siap.
        AudioSystem audio =
            AudioSystem.getInstance();

        audio.init();

        if (audio.isInitialized()) {
            audio.playBgm();
        }

        scoreboard = new ScoreboardFacade();

        scoreSubmitted = false;

        /*
         * Run langsung dimulai dari Stage 1.
         * Tidak ada stage selector.
         */
        stageNumber = 1;

        gameHUD.setStageTitle("STAGE 1");

        stage = new StageFacade(
            gameHUD,
            false
        );
    }

    // ====================================================
    // Resize
    // ====================================================

    @Override
    public void resize(
        int width,
        int height
    ) {
        if (viewport != null) {
            viewport.update(
                width,
                height,
                true
            );
        }
    }

    // ====================================================
    // Render
    // ====================================================

    @Override
    public void render() {

        if (stage == null) {
            return;
        }

        float delta =
            Gdx.graphics.getDeltaTime();

        // ------------------------------------------------
        // Restart
        // ------------------------------------------------

        if (
            Gdx.input != null
                && Gdx.input.isKeyJustPressed(
                Input.Keys.R
            )
                && (
                stage.isGameOver()
                    || stage.isStageClear()
            )
        ) {
            stage.restart();

            scoreSubmitted = false;

            gameHUD.clearScoreboard();
        }

        // ------------------------------------------------
        // Update current stage
        // ------------------------------------------------

        stage.update(delta);

        // ------------------------------------------------
        // Automatic Stage 1 -> Stage 2 transition
        // ------------------------------------------------

        if (
            stageNumber == 1
                && stage.isStageClear()
        ) {

            /*
             * StageFacade.startStage2() mengganti wave
             * manager ke Stage 2, tetapi mempertahankan
             * player dan score yang sudah dimiliki.
             */
            stage.startStage2();

            stageNumber = 2;

            gameHUD.setStageTitle("STAGE 2");

            scoreSubmitted = false;

            gameHUD.clearScoreboard();
        }

        // ------------------------------------------------
        // HUD state
        // ------------------------------------------------

        gameHUD.setStageClear(
            stage.isStageClear()
        );

        // ------------------------------------------------
        // Submit score hanya ketika run berakhir
        // ------------------------------------------------

        submitScoreOnRunEnd();

        // ------------------------------------------------
        // Clear screen
        // ------------------------------------------------

        ScreenUtils.clear(
            0.025f,
            0.025f,
            0.07f,
            1f
        );

        viewport.apply();

        batch.setProjectionMatrix(
            viewport.getCamera().combined
        );

        gameHUD.setProjectionMatrix(
            viewport.getCamera().combined
        );

        // ------------------------------------------------
        // Render Stage Frame
        // ------------------------------------------------

        /*
         * Gambar frame Stage 1 atau Stage 2 terlebih dahulu.
         *
         * Frame menjadi lapisan dasar.
         * Gameplay dan HUD akan digambar di atasnya.
         *
         * stageNumber == 1:
         *     stage1_frame.png
         *
         * stageNumber == 2:
         *     stage2_frame.png
         */
        batch.begin();

        gameHUD.renderFrame(
            batch,
            stageNumber == 2
        );

        batch.end();

        // ------------------------------------------------
        // Render gameplay
        // ------------------------------------------------

        batch.begin();

        Matrix4 oldTransform =
            new Matrix4(
                batch.getTransformMatrix()
            );

        Matrix4 stageTransform =
            new Matrix4(oldTransform);

        stageTransform.translate(
            GameHUD.STAGE_RENDER_X,
            GameHUD.STAGE_RENDER_Y,
            0f
        );

        stageTransform.scale(
            GameHUD.STAGE_RENDER_SCALE_X,
            GameHUD.STAGE_RENDER_SCALE_Y,
            1f
        );

        batch.setTransformMatrix(
            stageTransform
        );

        /*
         * Background gameplay digambar di dalam
         * area playfield frame, bukan di seluruh layar.
         */
        stage.renderBackground(batch);

        stage.render(batch);

        batch.setTransformMatrix(
            oldTransform
        );

        batch.end();

        // ------------------------------------------------
        // Render player focus indicator
        // ------------------------------------------------

        renderStageOverlay(
            stageTransform
        );

        // ------------------------------------------------
        // Render HUD data
        // ------------------------------------------------

        batch.begin();

        gameHUD.render(batch);

        batch.end();
    }

    // ====================================================
    // Stage Overlay
    // ====================================================

    private void renderStageOverlay(
        Matrix4 stageTransform
    ) {

        if (
            gameHUD.getShapeRenderer() == null
        ) {
            return;
        }

        gameHUD.getShapeRenderer()
            .setProjectionMatrix(
                viewport.getCamera().combined
            );

        gameHUD.getShapeRenderer()
            .setTransformMatrix(
                stageTransform
            );

        stage.renderOverlay(
            gameHUD.getShapeRenderer()
        );

        gameHUD.getShapeRenderer()
            .setTransformMatrix(
                new Matrix4()
            );
    }

    // ====================================================
    // Score Submission
    // ====================================================

    private void submitScoreOnRunEnd() {

        boolean runEnded =
            stage.isGameOver()
                || stage.isStageClear();

        if (
            !runEnded
                || scoreSubmitted
        ) {
            return;
        }

        scoreSubmitted = true;

        gameHUD.setScoreboardStatus(
            "Saving score..."
        );

        scoreboard.submitScore(
            PLAYER_NAME,
            stage.getScore(),
            saved -> {

                gameHUD.setScoreboardStatus(
                    "Saved as "
                        + saved.getPlayerName()
                );

                scoreboard.fetchLeaderboard(
                    LEADERBOARD_SIZE,
                    gameHUD::showLeaderboard,
                    gameHUD::setScoreboardStatus
                );
            },
            gameHUD::setScoreboardStatus
        );
    }

    // ====================================================
    // Dispose
    // ====================================================

    @Override
    public void dispose() {

        AudioSystem.getInstance().dispose();

        if (batch != null) {
            batch.dispose();
        }

        if (gameHUD != null) {
            gameHUD.dispose();
        }

        AssetManager.getInstance().dispose();
    }
}
