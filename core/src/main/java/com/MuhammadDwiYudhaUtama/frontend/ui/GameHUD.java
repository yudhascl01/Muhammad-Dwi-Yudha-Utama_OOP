
package com.MuhammadDwiYudhaUtama.frontend.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

import com.MuhammadDwiYudhaUtama.frontend.network.ScoreEntry;
import com.MuhammadDwiYudhaUtama.frontend.observers.GameObserver;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class GameHUD implements GameObserver {

    // ====================================================
    // Design Resolution
    // ====================================================

    public static final float DESIGN_WIDTH = 1368f;
    public static final float DESIGN_HEIGHT = 768f;

    /*
     * Area gameplay di dalam frame.
     * StageFacade menggunakan playfield 416 x 464.
     */
    public static final float STAGE_RENDER_X = 382f;
    public static final float STAGE_RENDER_Y = 27f;

    public static final float STAGE_RENDER_SCALE_X =
        610f / 416f;

    public static final float STAGE_RENDER_SCALE_Y =
        714f / 464f;

    // ====================================================
    // Player / Bomb Icons
    // ====================================================

    private static final int RESOURCE_SLOTS = 8;

    private static final float ICON_SIZE = 20f;
    private static final float ICON_STEP = 22f;
    private static final float ICON_X = 1148f;

    private static final float PLAYER_ICON_Y = 557f;
    private static final float BOMB_ICON_Y = 518f;

    // ====================================================
    // Power Bar
    // ====================================================

    private static final float POWER_BAR_X = 1170f;
    private static final float POWER_BAR_Y = 447f;
    private static final float POWER_BAR_WIDTH = 168f;
    private static final float POWER_BAR_HEIGHT = 25f;

    private static final float HUD_VALUE_X = 1190f;

    private static final float FRAME_CENTER_X =
        STAGE_RENDER_X
            + (416f * STAGE_RENDER_SCALE_X) / 2f;

    // ====================================================
    // Colors
    // ====================================================

    private final Color gold =
        new Color(0.78f, 0.58f, 0.29f, 1f);

    private final Color ice =
        new Color(0.20f, 0.72f, 0.90f, 1f);

    private final Color pink =
        new Color(1f, 0.60f, 0.72f, 1f);

    private final Color green =
        new Color(0.55f, 1f, 0.62f, 1f);

    // ====================================================
    // Gameplay Data
    // ====================================================

    private long score;

    private int hp;
    private int lives = 3;
    private int spellCards = 3;
    private int power;
    private int grazeCount;
    private int points;

    private boolean stageClear;

    private String stageTitle = "STAGE 1";
    private String scoreboardStatus;

    private final List<String> leaderboardLines =
        new ArrayList<>();

    // ====================================================
    // Rendering Objects
    // ====================================================

    private BitmapFont font;
    private ShapeRenderer shapeRenderer;
    private GlyphLayout glyphLayout;
    private Matrix4 projectionMatrix;

    // ====================================================
    // Stage Frame Textures
    // ====================================================

    private Texture stage1Frame;
    private Texture stage2Frame;

    private boolean stage1FrameLoadAttempted;
    private boolean stage2FrameLoadAttempted;

    // ====================================================
    // Observer
    // ====================================================

    @Override
    public void onScoreChanged(long value) {
        score = value;
    }

    @Override
    public void onHpChanged(int value) {
        hp = value;
    }

    @Override
    public void onSpellCardsChanged(int value) {
        spellCards = clampResource(value);
    }

    @Override
    public void onPowerChanged(int value) {
        power = value;
    }

    @Override
    public void onGrazeChanged(int value) {
        grazeCount = value;
    }

    @Override
    public void onLivesChanged(int value) {
        lives = clampResource(value);
    }

    // ====================================================
    // Projection Matrix
    // ====================================================

    public void setProjectionMatrix(
        Matrix4 projection
    ) {
        projectionMatrix =
            projection == null
                ? null
                : new Matrix4(projection);
    }

    // ====================================================
    // Stage Frame Rendering
    // ====================================================

    /*
     * Dipanggil oleh Main.java:
     *
     * gameHUD.renderFrame(
     *     batch,
     *     stageNumber == 2
     * );
     *
     * stage2 == false:
     *     stage1_frame.png
     *
     * stage2 == true:
     *     stage2_frame.png
     *
     * Frame harus digambar sebelum gameplay.
     */
    public void renderFrame(
        SpriteBatch batch,
        boolean stage2
    ) {
        if (batch == null) {
            return;
        }

        Texture frame =
            stage2
                ? loadStage2Frame()
                : loadStage1Frame();

        if (frame == null) {
            return;
        }

        batch.setColor(Color.WHITE);

        batch.draw(
            frame,
            0f,
            0f,
            DESIGN_WIDTH,
            DESIGN_HEIGHT
        );
    }

    // ====================================================
    // Load Stage 1 Frame
    // ====================================================

    private Texture loadStage1Frame() {

        if (stage1FrameLoadAttempted) {
            return stage1Frame;
        }

        stage1FrameLoadAttempted = true;

        stage1Frame =
            loadFrameTexture(
                "stage1_frame.png"
            );

        return stage1Frame;
    }

    // ====================================================
    // Load Stage 2 Frame
    // ====================================================

    private Texture loadStage2Frame() {

        if (stage2FrameLoadAttempted) {
            return stage2Frame;
        }

        stage2FrameLoadAttempted = true;

        stage2Frame =
            loadFrameTexture(
                "stage2_frame.png"
            );

        return stage2Frame;
    }

    // ====================================================
    // Frame Texture Loader
    // ====================================================

    private Texture loadFrameTexture(
        String filename
    ) {

        if (
            Gdx.files == null
                || !Gdx.files.internal(filename).exists()
        ) {

            if (Gdx.app != null) {
                Gdx.app.error(
                    "GameHUD",
                    "Frame image not found: "
                        + filename
                        + ". Place it in the root assets folder."
                );
            }

            return null;
        }

        Texture texture =
            new Texture(
                Gdx.files.internal(filename)
            );

        texture.setFilter(
            Texture.TextureFilter.Linear,
            Texture.TextureFilter.Linear
        );

        return texture;
    }

    // ====================================================
    // Legacy Background Rendering
    // ====================================================

    /*
     * Fungsi lama dipertahankan agar kompatibel.
     *
     * Jangan panggil fungsi ini dari Main.java
     * ketika menggunakan renderFrame().
     *
     * Fungsi ini menggambar warna solid dan dapat
     * menutupi gambar frame jika dipanggil setelahnya.
     */
    public void renderBackground() {

        ensureShapeRenderer();

        if (shapeRenderer == null) {
            return;
        }

        if (projectionMatrix != null) {
            shapeRenderer.setProjectionMatrix(
                projectionMatrix
            );
        }

        shapeRenderer.setTransformMatrix(
            new Matrix4()
        );

        shapeRenderer.begin(
            ShapeRenderer.ShapeType.Filled
        );

        shapeRenderer.setColor(
            0.035f,
            0.035f,
            0.075f,
            1f
        );

        shapeRenderer.rect(
            0f,
            0f,
            DESIGN_WIDTH,
            DESIGN_HEIGHT
        );

        shapeRenderer.end();
    }

    // ====================================================
    // HUD Rendering
    // ====================================================

    public void render(
        SpriteBatch batch
    ) {

        if (batch == null) {
            return;
        }

        ensureFont();

        if (font == null) {
            return;
        }

        if (glyphLayout == null) {
            glyphLayout = new GlyphLayout();
        }

        font.getData().setScale(1.10f);
        font.setColor(Color.WHITE);

        // ------------------------------------------------
        // High Score
        // ------------------------------------------------

        draw(
            batch,
            formatScore(
                Math.max(score, 999990L)
            ),
            HUD_VALUE_X,
            667f
        );

        // ------------------------------------------------
        // Score
        // ------------------------------------------------

        draw(
            batch,
            formatScore(score),
            HUD_VALUE_X,
            627f
        );

        // ------------------------------------------------
        // Player Hearts and Bomb Stars
        // ------------------------------------------------

        renderResourceIcons(batch);

        // ------------------------------------------------
        // Power Bar
        // ------------------------------------------------

        renderPowerBar(batch);

        // ------------------------------------------------
        // Power Value
        // ------------------------------------------------

        font.setColor(Color.WHITE);
        font.getData().setScale(1.0f);

        glyphLayout.setText(
            font,
            String.valueOf(
                clampPower(power)
            )
        );

        font.draw(
            batch,
            glyphLayout,
            POWER_BAR_X
                + (
                POWER_BAR_WIDTH
                    - glyphLayout.width
            ) / 2f,
            POWER_BAR_Y
                + (
                POWER_BAR_HEIGHT
                    + glyphLayout.height
            ) / 2f
                - 1f
        );

        // ------------------------------------------------
        // Graze
        // ------------------------------------------------

        font.setColor(green);

        draw(
            batch,
            String.valueOf(grazeCount),
            HUD_VALUE_X,
            418f
        );

        // ------------------------------------------------
        // Points
        // ------------------------------------------------

        font.setColor(
            new Color(
                0.72f,
                0.55f,
                0.95f,
                1f
            )
        );

        draw(
            batch,
            String.valueOf(points),
            HUD_VALUE_X,
            378f
        );

        font.setColor(Color.WHITE);
        font.getData().setScale(1f);

        // ------------------------------------------------
        // Game Over / Stage Clear / Leaderboard
        // ------------------------------------------------

        if (
            stageClear
                || lives <= 0
        ) {
            renderRunEndLeaderboard(batch);
        }

        font.setColor(Color.WHITE);
        font.getData().setScale(1f);
    }

    // ====================================================
    // Draw Text
    // ====================================================

    private void draw(
        SpriteBatch batch,
        String text,
        float x,
        float y
    ) {

        if (text == null) {
            return;
        }

        font.draw(
            batch,
            text,
            x,
            y
        );
    }

    // ====================================================
    // Player / Bomb Icons
    // ====================================================

    private void renderResourceIcons(
        SpriteBatch batch
    ) {

        ensureShapeRenderer();

        if (shapeRenderer == null) {
            return;
        }

        shapeRenderer.setProjectionMatrix(
            batch.getProjectionMatrix()
        );

        shapeRenderer.setTransformMatrix(
            batch.getTransformMatrix()
        );

        batch.end();

        // ------------------------------------------------
        // Filled Player Hearts
        // ------------------------------------------------

        shapeRenderer.begin(
            ShapeRenderer.ShapeType.Filled
        );

        shapeRenderer.setColor(
            1f,
            0.36f,
            0.55f,
            1f
        );

        for (
            int i = 0;
            i < clampResource(lives);
            i++
        ) {

            drawHeartFilled(
                iconX(i),
                PLAYER_ICON_Y,
                ICON_SIZE
            );
        }

        // ------------------------------------------------
        // Filled Bomb Stars
        // ------------------------------------------------

        shapeRenderer.setColor(
            0.40f,
            0.95f,
            0.48f,
            1f
        );

        for (
            int i = 0;
            i < clampResource(spellCards);
            i++
        ) {

            drawStarFilled(
                iconX(i),
                BOMB_ICON_Y,
                ICON_SIZE
            );
        }

        shapeRenderer.end();

        // ------------------------------------------------
        // Empty Player Hearts
        // ------------------------------------------------

        shapeRenderer.begin(
            ShapeRenderer.ShapeType.Line
        );

        shapeRenderer.setColor(
            0.55f,
            0.20f,
            0.32f,
            1f
        );

        for (
            int i = clampResource(lives);
            i < RESOURCE_SLOTS;
            i++
        ) {

            drawHeartOutline(
                iconX(i),
                PLAYER_ICON_Y,
                ICON_SIZE
            );
        }

        // ------------------------------------------------
        // Empty Bomb Stars
        // ------------------------------------------------

        shapeRenderer.setColor(
            0.20f,
            0.48f,
            0.25f,
            1f
        );

        for (
            int i = clampResource(spellCards);
            i < RESOURCE_SLOTS;
            i++
        ) {

            drawStarOutline(
                iconX(i),
                BOMB_ICON_Y,
                ICON_SIZE
            );
        }

        shapeRenderer.end();

        batch.begin();
    }

    // ====================================================
    // Icon Position
    // ====================================================

    private float iconX(
        int index
    ) {
        return ICON_X + index * ICON_STEP;
    }

    // ====================================================
    // Resource Clamp
    // ====================================================

    private int clampResource(
        int value
    ) {
        return Math.max(
            0,
            Math.min(
                RESOURCE_SLOTS,
                value
            )
        );
    }

    // ====================================================
    // Draw Filled Heart
    // ====================================================

    private void drawHeartFilled(
        float x,
        float y,
        float size
    ) {

        float r = size * 0.30f;

        shapeRenderer.circle(
            x + size * 0.32f,
            y + size * 0.68f,
            r
        );

        shapeRenderer.circle(
            x + size * 0.68f,
            y + size * 0.68f,
            r
        );

        shapeRenderer.triangle(
            x + size * 0.03f,
            y + size * 0.65f,
            x + size * 0.97f,
            y + size * 0.65f,
            x + size * 0.50f,
            y + size * 0.02f
        );
    }

    // ====================================================
    // Draw Heart Outline
    // ====================================================

    private void drawHeartOutline(
        float x,
        float y,
        float size
    ) {

        float r = size * 0.30f;

        shapeRenderer.circle(
            x + size * 0.32f,
            y + size * 0.68f,
            r
        );

        shapeRenderer.circle(
            x + size * 0.68f,
            y + size * 0.68f,
            r
        );

        shapeRenderer.line(
            x + size * 0.03f,
            y + size * 0.65f,
            x + size * 0.50f,
            y + size * 0.02f
        );

        shapeRenderer.line(
            x + size * 0.50f,
            y + size * 0.02f,
            x + size * 0.97f,
            y + size * 0.65f
        );
    }

    // ====================================================
    // Star Vertices
    // ====================================================

    private float[] starVertices(
        float x,
        float y,
        float size
    ) {

        float cx = x + size / 2f;
        float cy = y + size / 2f;

        float outer = size * 0.48f;
        float inner = size * 0.22f;

        float[] vertices =
            new float[20];

        for (
            int i = 0;
            i < 10;
            i++
        ) {

            double angle =
                -Math.PI / 2.0
                    + i * Math.PI / 5.0;

            float radius =
                i % 2 == 0
                    ? outer
                    : inner;

            vertices[i * 2] =
                cx
                    + (float) Math.cos(angle)
                    * radius;

            vertices[i * 2 + 1] =
                cy
                    + (float) Math.sin(angle)
                    * radius;
        }

        return vertices;
    }

    // ====================================================
    // Draw Filled Star
    // ====================================================

    private void drawStarFilled(
        float x,
        float y,
        float size
    ) {

        float[] v =
            starVertices(
                x,
                y,
                size
            );

        float cx = x + size / 2f;
        float cy = y + size / 2f;

        for (
            int i = 0;
            i < 10;
            i++
        ) {

            int next =
                (i + 1) % 10;

            shapeRenderer.triangle(
                cx,
                cy,
                v[i * 2],
                v[i * 2 + 1],
                v[next * 2],
                v[next * 2 + 1]
            );
        }
    }

    // ====================================================
    // Draw Star Outline
    // ====================================================

    private void drawStarOutline(
        float x,
        float y,
        float size
    ) {

        float[] v =
            starVertices(
                x,
                y,
                size
            );

        for (
            int i = 0;
            i < 10;
            i++
        ) {

            int next =
                (i + 1) % 10;

            shapeRenderer.line(
                v[i * 2],
                v[i * 2 + 1],
                v[next * 2],
                v[next * 2 + 1]
            );
        }
    }

    // ====================================================
    // Power Bar Rendering
    // ====================================================

    private void renderPowerBar(
        SpriteBatch batch
    ) {

        ensureShapeRenderer();

        if (shapeRenderer == null) {
            return;
        }

        shapeRenderer.setProjectionMatrix(
            batch.getProjectionMatrix()
        );

        shapeRenderer.setTransformMatrix(
            batch.getTransformMatrix()
        );

        batch.end();

        float x = POWER_BAR_X;
        float y = POWER_BAR_Y;
        float width = POWER_BAR_WIDTH;
        float height = POWER_BAR_HEIGHT;

        // ------------------------------------------------
        // Bar Background
        // ------------------------------------------------

        shapeRenderer.begin(
            ShapeRenderer.ShapeType.Filled
        );

        shapeRenderer.setColor(
            0.05f,
            0.04f,
            0.08f,
            1f
        );

        shapeRenderer.rect(
            x,
            y,
            width,
            height
        );

        // ------------------------------------------------
        // Power Fill
        // ------------------------------------------------

        shapeRenderer.setColor(
            0.60f,
            0.52f,
            0.92f,
            1f
        );

        shapeRenderer.rect(
            x,
            y,
            width
                * clampPower(power)
                / 128f,
            height
        );

        shapeRenderer.end();

        // ------------------------------------------------
        // Bar Border
        // ------------------------------------------------

        shapeRenderer.begin(
            ShapeRenderer.ShapeType.Line
        );

        shapeRenderer.setColor(
            Color.LIGHT_GRAY
        );

        shapeRenderer.rect(
            x,
            y,
            width,
            height
        );

        shapeRenderer.end();

        batch.begin();
    }

    // ====================================================
    // Clamp Power
    // ====================================================

    private int clampPower(
        int value
    ) {
        return Math.max(
            0,
            Math.min(
                128,
                value
            )
        );
    }

    // ====================================================
    // Game Over / Stage Clear / Leaderboard
    // ====================================================

    private void renderRunEndLeaderboard(
        SpriteBatch batch
    ) {

        font.setColor(
            stageClear
                ? Color.GOLD
                : Color.SALMON
        );

        drawCentered(
            batch,
            stageClear
                ? "=== " + stageTitle + " CLEAR! ==="
                : "=== GAME OVER ===",
            440f
        );

        font.setColor(Color.WHITE);

        drawCentered(
            batch,
            "--- LEADERBOARD ---",
            400f
        );

        if (scoreboardStatus != null) {

            drawCentered(
                batch,
                scoreboardStatus,
                365f
            );
        }

        for (
            int i = 0;
            i < leaderboardLines.size();
            i++
        ) {

            drawCentered(
                batch,
                leaderboardLines.get(i),
                330f - i * 25f
            );
        }

        drawCentered(
            batch,
            "Press R to Restart",
            145f
        );
    }

    // ====================================================
    // Draw Centered Text
    // ====================================================

    private void drawCentered(
        SpriteBatch batch,
        String text,
        float y
    ) {

        if (
            text == null
                || font == null
                || glyphLayout == null
        ) {
            return;
        }

        glyphLayout.setText(
            font,
            text
        );

        font.draw(
            batch,
            glyphLayout,
            FRAME_CENTER_X
                - glyphLayout.width / 2f,
            y
        );
    }

    // ====================================================
    // Score Formatting
    // ====================================================

    private String formatScore(
        long value
    ) {

        return String.format(
            Locale.ROOT,
            "%09d",
            Math.max(
                0L,
                value
            )
        );
    }

    // ====================================================
    // Font Initialization
    // ====================================================

    private void ensureFont() {

        if (
            font == null
                && Gdx.files != null
        ) {

            font = new BitmapFont();

            font.setColor(
                Color.WHITE
            );
        }
    }

    // ====================================================
    // ShapeRenderer Initialization
    // ====================================================

    private void ensureShapeRenderer() {

        if (shapeRenderer == null) {
            shapeRenderer = new ShapeRenderer();
        }
    }

    // ====================================================
    // Public Stage Methods
    // ====================================================

    public void setStageClear(
        boolean value
    ) {
        stageClear = value;
    }

    public void setStageTitle(
        String value
    ) {

        if (
            value != null
                && !value.isBlank()
        ) {
            stageTitle = value;
        }
    }

    // ====================================================
    // Scoreboard Status
    // ====================================================

    public void setScoreboardStatus(
        String value
    ) {
        scoreboardStatus = value;
    }

    // ====================================================
    // Show Leaderboard
    // ====================================================

    public void showLeaderboard(
        List<ScoreEntry> entries
    ) {

        leaderboardLines.clear();

        if (entries == null) {

            scoreboardStatus =
                "No leaderboard data";

            return;
        }

        for (
            int i = 0;
            i < entries.size();
            i++
        ) {

            ScoreEntry entry =
                entries.get(i);

            if (entry == null) {
                continue;
            }

            leaderboardLines.add(
                (i + 1)
                    + ". "
                    + entry.getPlayerName()
                    + "  "
                    + formatScore(
                    entry.getPoint()
                )
            );
        }
    }

    // ====================================================
    // Clear Scoreboard
    // ====================================================

    public void clearScoreboard() {

        stageClear = false;

        scoreboardStatus = null;

        leaderboardLines.clear();
    }

    // ====================================================
    // Dispose
    // ====================================================

    public void dispose() {

        if (font != null) {
            font.dispose();
        }

        if (shapeRenderer != null) {
            shapeRenderer.dispose();
        }

        if (stage1Frame != null) {
            stage1Frame.dispose();
        }

        if (stage2Frame != null) {
            stage2Frame.dispose();
        }

        font = null;
        shapeRenderer = null;
        glyphLayout = null;

        stage1Frame = null;
        stage2Frame = null;
    }

    // ====================================================
    // ShapeRenderer Getter
    // ====================================================

    public ShapeRenderer getShapeRenderer() {

        ensureShapeRenderer();

        return shapeRenderer;
    }

    // ====================================================
    // Gameplay Data Getters
    // ====================================================

    public long getScore() {
        return score;
    }

    public int getHp() {
        return hp;
    }

    public int getLives() {
        return lives;
    }

    public int getSpellCards() {
        return spellCards;
    }

    public int getPower() {
        return power;
    }

    public int getGrazeCount() {
        return grazeCount;
    }
}
