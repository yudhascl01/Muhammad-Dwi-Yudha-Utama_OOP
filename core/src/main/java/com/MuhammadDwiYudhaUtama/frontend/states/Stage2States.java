package com.MuhammadDwiYudhaUtama.frontend.states;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import com.MuhammadDwiYudhaUtama.frontend.objects.Player;
import com.MuhammadDwiYudhaUtama.frontend.objects.enemies.Boss;
import com.MuhammadDwiYudhaUtama.frontend.objects.enemies.Fairy;
import com.MuhammadDwiYudhaUtama.frontend.objects.items.ItemType;
import com.MuhammadDwiYudhaUtama.frontend.objects.patterns.ShootingPattern;
import com.MuhammadDwiYudhaUtama.frontend.objects.patterns.bulletStrategy.LinearBulletMovement;
import com.MuhammadDwiYudhaUtama.frontend.objects.patterns.entityStrategy.StopAndTurnMovement;
import com.MuhammadDwiYudhaUtama.frontend.objects.patterns.entityStrategy.DiveAndBankMovement;
import com.MuhammadDwiYudhaUtama.frontend.objects.patterns.entityStrategy.EntityMovementPattern;
import com.MuhammadDwiYudhaUtama.frontend.objects.patterns.entityStrategy.SCurveMovement;
import com.MuhammadDwiYudhaUtama.frontend.objects.patterns.entityStrategy.TargetPointMovement;
import com.MuhammadDwiYudhaUtama.frontend.objects.patterns.shootingStrategy.AlternatingRingShot;
import com.MuhammadDwiYudhaUtama.frontend.objects.patterns.shootingStrategy.RingShot;
import com.MuhammadDwiYudhaUtama.frontend.objects.patterns.shootingStrategy.SpreadShot;
import com.MuhammadDwiYudhaUtama.frontend.systems.AssetManager;
import com.MuhammadDwiYudhaUtama.frontend.systems.BulletManager;
import com.MuhammadDwiYudhaUtama.frontend.systems.LevelWaveManager;

import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Random;

/** Stage 2: the lake fairy waves, Daiyousei midboss, and Cirno boss phases. */
public final class Stage2States {

    private static final float FIELD_WIDTH = 416f;
    private static final float FIELD_HEIGHT = 464f;
    private static final Random RANDOM = new Random();

    private Stage2States() {}

    public static final class Opening implements WaveState {

        private final Queue<SpawnEvent> events =
            new LinkedList<>();

        private float timer;

        @Override
        public void onEnter(LevelWaveManager manager) {
            timer = 0f;
            events.clear();

            buildOpeningTimeline(
                manager.getPlayer()
            );

            System.out.println(
                "=== STAGE 2: THE LAKE ELF ==="
            );
        }

        @Override
        public void update(
            LevelWaveManager manager,
            float delta
        ) {
            timer += delta;

            while (
                !events.isEmpty()
                    && events.peek().getTriggerTime() <= timer
            ) {
                events.poll().execute(manager);
            }

            updateFairies(
                manager,
                delta
            );

            if (
                (
                    events.isEmpty()
                        && manager.areAllFairiesDefeated()
                )
                    || timer >= 28f
            ) {
                clearFairies(manager);

                manager.setState(
                    new DaiyouseiMidboss()
                );
            }
        }

        private void buildOpeningTimeline(
            Player player
        ) {
            for (int i = 0; i < 6; i++) {
                float t = 0.75f + i * 0.24f;

                events.add(
                    new SpawnEvent(
                        t,
                        42f + i * 22f,
                        480f,
                        "Lake Fairy - Left Stream",
                        18,
                        new SCurveMovement(
                            125f,
                            (float) Math.toRadians(270),
                            false
                        ),
                        null
                    )
                );

                events.add(
                    new SpawnEvent(
                        t + 0.18f,
                        374f - i * 22f,
                        480f,
                        "Lake Fairy - Right Stream",
                        18,
                        new SCurveMovement(
                            125f,
                            (float) Math.toRadians(270),
                            true
                        ),
                        null
                    )
                );
            }

            for (int i = 0; i < 8; i++) {
                float t = 4.8f + i * 0.52f;

                float x = (i % 2 == 0)
                    ? 36f
                    : 380f;

                boolean mirrored = i % 2 == 0;

                ShootingPattern shot =
                    new SpreadShot(
                        145f,
                        3,
                        42f,
                        10,
                        player,
                        "bullet_danmaku_red"
                    );

                events.add(
                    new SpawnEvent(
                        t,
                        x,
                        480f,
                        "Lake Aimed Fairy",
                        24,
                        new DiveAndBankMovement(
                            125f,
                            (float) Math.toRadians(270),
                            1.4f,
                            mirrored
                                ? 0.9f
                                : -0.9f,
                            1.6f
                        ),
                        shot,
                        ItemType.POWER,
                        "red"
                    )
                );
            }
        }
    }

    public static final class DaiyouseiMidboss
        implements WaveState {

        private Fairy midboss;
        private float timer;
        private float shotTimer;
        private int attackStep;

        @Override
        public void onEnter(LevelWaveManager manager) {
            timer = 0f;
            shotTimer = 0f;
            attackStep = 0;

            midboss = manager.spawnFairy(
                176f,
                390f,
                "Daiyousei",
                1050
            );

            midboss.setWidth(64f);
            midboss.setHeight(64f);
            midboss.setScoreValue(1500L);
            midboss.setItemDrop(ItemType.POWER);

            midboss.setMovementPattern(
                new TargetPointMovement(
                    176f,
                    330f,
                    90f
                )
            );

            midboss.setDamageable(true);
            midboss.setCollidable(true);
            midboss.setShootTiming(
                999f,
                999f,
                0
            );

            Animation<TextureRegion> daiyouseiAnimation =
                AssetManager.getInstance()
                    .getAnimation("daiyousei_idle");

            if (daiyouseiAnimation == null) {
                daiyouseiAnimation =
                    AssetManager.getInstance()
                        .getAnimation("fairy_idle_blue");
            }

            if (daiyouseiAnimation != null) {
                midboss.setAnimation(
                    daiyouseiAnimation
                );
            }

            System.out.println(
                "=== MIDBOSS: DAIYOUSEI ==="
            );
        }

        @Override
        public void update(
            LevelWaveManager manager,
            float delta
        ) {
            timer += delta;
            shotTimer += delta;

            if (
                midboss != null
                    && midboss.isAlive()
                    && shotTimer >= 0.95f
            ) {
                shotTimer = 0f;

                Player player =
                    manager.getPlayer();

                if (attackStep % 3 == 0) {
                    new RingShot(
                        125f,
                        18,
                        10,
                        new LinearBulletMovement()
                    )
                        .withAngleOffset(
                            attackStep * 9f
                        )
                        .withSpriteKey(
                            "bullet_danmaku_blue"
                        )
                        .execute(
                            midboss.getX()
                                + midboss.getWidth() / 2f,
                            midboss.getY()
                                + midboss.getHeight() / 2f,
                            manager.getBulletManager(),
                            false
                        );
                } else {
                    new SpreadShot(
                        150f,
                        5,
                        58f,
                        10,
                        player,
                        "bullet_danmaku_green"
                    )
                        .execute(
                            midboss.getX()
                                + midboss.getWidth() / 2f,
                            midboss.getY()
                                + midboss.getHeight() / 2f,
                            manager.getBulletManager(),
                            false
                        );
                }

                attackStep++;
            }

            if (
                midboss != null
                    && (
                    midboss.getHp() <= 0
                        || timer >= 25f
                )
            ) {
                midboss.destroy();

                manager.getBulletManager()
                    .clearEnemyBullets(
                        manager.getEntities()
                    );

                manager.setState(
                    new SecondFairyWave()
                );
            }
        }
    }

    public static final class SecondFairyWave
        implements WaveState {

        private final Queue<SpawnEvent> events =
            new LinkedList<>();

        private float timer;

        @Override
        public void onEnter(LevelWaveManager manager) {
            timer = 0f;
            events.clear();

            Player player =
                manager.getPlayer();

            for (int i = 0; i < 10; i++) {
                float t = 0.5f + i * 0.38f;

                boolean left = i % 2 == 0;

                float x = left
                    ? 28f + (i % 5) * 18f
                    : 388f - (i % 5) * 18f;

                EntityMovementPattern movement =
                    new SCurveMovement(
                        145f,
                        (float) Math.toRadians(270),
                        !left
                    );

                ShootingPattern pattern =
                    (i % 3 == 0)
                        ? new SpreadShot(
                        155f,
                        3,
                        48f,
                        10,
                        player,
                        "bullet_danmaku_orange"
                    )
                        : null;

                events.add(
                    new SpawnEvent(
                        t,
                        x,
                        480f,
                        "Lake Fairy - Boss Approach",
                        20,
                        movement,
                        pattern,
                        i % 4 == 0
                            ? ItemType.POINT
                            : null,
                        i % 3 == 0
                            ? "red"
                            : null
                    )
                );
            }

            for (int i = 0; i < 6; i++) {
                float t = 5.5f + i * 0.45f;

                events.add(
                    new SpawnEvent(
                        t,
                        80f + i * 48f,
                        480f,
                        "Lake Fairy - Fan Formation",
                        24,
                        new DiveAndBankMovement(
                            150f,
                            (float) Math.toRadians(270),
                            1.2f,
                            (i % 2 == 0)
                                ? 1.1f
                                : -1.1f,
                            1.5f
                        ),
                        null
                    )
                );
            }
        }

        @Override
        public void update(
            LevelWaveManager manager,
            float delta
        ) {
            timer += delta;

            while (
                !events.isEmpty()
                    && events.peek().getTriggerTime() <= timer
            ) {
                events.poll().execute(manager);
            }

            updateFairies(
                manager,
                delta
            );

            if (
                (
                    events.isEmpty()
                        && manager.areAllFairiesDefeated()
                )
                    || timer >= 23f
            ) {
                for (
                    Fairy fairy :
                    manager.getFairies()
                ) {
                    if (fairy != null) {
                        fairy.destroy();
                    }
                }

                manager.getFairies().clear();

                manager.setState(
                    new CirnoIntro()
                );
            }
        }
    }

    public static final class CirnoIntro
        implements WaveState {

        private float timer;
        private Boss cirno;

        @Override
        public void onEnter(LevelWaveManager manager) {
            timer = 0f;

            cirno = manager.spawnBoss(
                176f,
                430f,
                "Cirno",
                9000
            );

            cirno.setWidth(64f);
            cirno.setHeight(64f);
            cirno.setScoreValue(10000L);
            cirno.setDamageable(false);
            cirno.setCollidable(true);
            cirno.setSurvivesAtZeroHp(true);

            cirno.setMovementPattern(
                BossGlide.home(
                    cirno,
                    2f
                )
            );

            Animation<TextureRegion> cirnoAnimation =
                AssetManager.getInstance()
                    .getAnimation("cirno_idle");

            if (cirnoAnimation == null) {
                cirnoAnimation =
                    AssetManager.getInstance()
                        .getAnimation("boss_idle");
            }

            if (cirnoAnimation != null) {
                cirno.setAnimation(
                    cirnoAnimation
                );
            }

            System.out.println(
                "=== BOSS: CIRNO ==="
            );
        }

        @Override
        public void update(
            LevelWaveManager manager,
            float delta
        ) {
            timer += delta;

            if (
                cirno != null
                    && timer >= 2f
            ) {
                cirno.setDamageable(true);

                manager.setState(
                    new CirnoNonSpell(0)
                );
            }
        }
    }

    private abstract static class CirnoPhase
        implements WaveState {

        protected final int phaseIndex;
        protected final boolean spell;
        protected final boolean finalPhase;
        protected final String phaseName;
        protected final int hp;
        protected final float timeout;

        protected float timer;
        protected float shotTimer;
        protected int shotIndex;
        protected Boss boss;

        protected CirnoPhase(
            int phaseIndex,
            boolean spell,
            boolean finalPhase,
            String phaseName,
            int hp,
            float timeout
        ) {
            this.phaseIndex = phaseIndex;
            this.spell = spell;
            this.finalPhase = finalPhase;
            this.phaseName = phaseName;
            this.hp = hp;
            this.timeout = timeout;
        }

        @Override
        public void onEnter(
            LevelWaveManager manager
        ) {
            timer = 0f;
            shotTimer = 0f;
            shotIndex = 0;

            boss = manager.getBoss();

            if (
                boss == null
                    || boss.isDestroyed()
            ) {
                boss = manager.spawnBoss(
                    176f,
                    430f,
                    "Cirno",
                    hp
                );

                boss.setWidth(64f);
                boss.setHeight(64f);
            }

            boss.setLife(hp);

            Animation<TextureRegion> cirnoAnimation =
                AssetManager.getInstance()
                    .getAnimation("cirno_idle");

            if (cirnoAnimation == null) {
                cirnoAnimation =
                    AssetManager.getInstance()
                        .getAnimation("boss_idle");
            }

            if (cirnoAnimation != null) {
                boss.setAnimation(
                    cirnoAnimation
                );
            }

            boss.setSurvivesAtZeroHp(
                !finalPhase
            );

            boss.setDamageable(false);
            boss.setCollidable(true);

            boss.setMovementPattern(
                BossGlide.home(
                    boss,
                    1.6f
                )
            );

            System.out.println(
                "[Cirno] "
                    + phaseName
                    + " - HP "
                    + hp
            );
        }

        @Override
        public void update(
            LevelWaveManager manager,
            float delta
        ) {
            timer += delta;
            shotTimer += delta;

            if (boss == null) {
                return;
            }

            if (boss.isDestroyed()) {
                if (
                    finalPhase
                        && boss.getHp() <= 0
                ) {
                    manager.getBulletManager()
                        .clearEnemyBullets(
                            manager.getEntities()
                        );

                    manager.setState(
                        new Clear()
                    );
                }

                return;
            }

            if (timer >= 1.6f) {
                boss.setDamageable(true);

                if (shotTimer >= 0.92f) {
                    shotTimer = 0f;

                    firePattern(manager);

                    shotIndex++;
                }

                if (
                    boss.getMovementPattern()
                        instanceof TargetPointMovement movement
                        && movement.hasArrived(boss)
                ) {
                    boss.setMovementPattern(
                        BossGlide.random(
                            boss,
                            75f,
                            1.2f,
                            RANDOM
                        )
                    );
                }
            }

            if (
                boss.getHp() <= 0
                    || timer >= timeout
            ) {
                BulletManager bullets =
                    manager.getBulletManager();

                if (bullets != null) {
                    bullets.clearEnemyBullets(
                        manager.getEntities()
                    );
                }

                if (finalPhase) {
                    boss.setHp(0);
                    boss.destroy();

                    manager.setState(
                        new Clear()
                    );
                } else {
                    manager.setState(
                        nextPhase()
                    );
                }
            }
        }

        protected abstract void firePattern(
            LevelWaveManager manager
        );

        protected abstract WaveState nextPhase();

        protected Player player(
            LevelWaveManager manager
        ) {
            return manager.getPlayer();
        }

        protected void fireAimedFan(
            LevelWaveManager manager,
            int ways,
            float spread,
            float speed,
            String color
        ) {
            new SpreadShot(
                speed,
                ways,
                spread,
                10,
                player(manager),
                color
            )
                .execute(
                    boss.getX()
                        + boss.getWidth() / 2f,
                    boss.getY()
                        + boss.getHeight() / 2f,
                    manager.getBulletManager(),
                    false
                );
        }

        protected void fireRing(
            LevelWaveManager manager,
            int count,
            float speed,
            String color,
            float rotation
        ) {
            new RingShot(
                speed,
                count,
                10,
                new LinearBulletMovement()
            )
                .withAngleOffset(rotation)
                .withSpriteKey(color)
                .execute(
                    boss.getX()
                        + boss.getWidth() / 2f,
                    boss.getY()
                        + boss.getHeight() / 2f,
                    manager.getBulletManager(),
                    false
                );
        }
    }

    public static final class CirnoNonSpell
        extends CirnoPhase {

        public CirnoNonSpell(int index) {
            super(
                index,
                false,
                false,
                "Non-Spell " + (index + 1),
                1500,
                18f
            );
        }

        @Override
        protected void firePattern(
            LevelWaveManager manager
        ) {
            Player player =
                player(manager);

            if (shotIndex % 2 == 0) {
                fireAimedFan(
                    manager,
                    5,
                    50f,
                    145f,
                    "bullet_danmaku_blue"
                );
            } else {
                fireRing(
                    manager,
                    16 + (phaseIndex * 2),
                    118f,
                    "bullet_danmaku_green",
                    shotIndex * 7f
                );
            }

            if (
                shotIndex % 4 == 3
                    && player != null
            ) {
                fireAimedFan(
                    manager,
                    3,
                    28f,
                    175f,
                    "bullet_danmaku_red"
                );
            }
        }

        @Override
        protected WaveState nextPhase() {
            if (phaseIndex == 0) {
                return new CirnoSpell(0);
            }

            if (phaseIndex == 1) {
                return new CirnoSpell(1);
            }

            return new CirnoSpell(2);
        }
    }

    public static final class CirnoSpell
        extends CirnoPhase {

        public CirnoSpell(int index) {
            super(
                index,
                true,
                index == 2,
                index == 0
                    ? "Ice Sign: Icicle Fall"
                    : index == 1
                    ? "Freeze Sign: Perfect Freeze"
                    : "Snow Sign: Diamond Blizzard",
                index == 2
                    ? 2200
                    : 1900,
                index == 2
                    ? 42f
                    : 32f
            );
        }

        @Override
        protected void firePattern(
            LevelWaveManager manager
        ) {
            if (phaseIndex == 0) {
                if (shotIndex % 2 == 0) {
                    new SpreadShot(
                        145f,
                        9,
                        105f,
                        10,
                        0f,
                        new StopAndTurnMovement(
                            0.8f,
                            135f,
                            shotIndex % 4 == 0
                                ? 42f
                                : -42f,
                            null
                        ),
                        player(manager),
                        "bullet_danmaku_blue"
                    )
                        .execute(
                            boss.getX()
                                + boss.getWidth() / 2f,
                            boss.getY()
                                + boss.getHeight() / 2f,
                            manager.getBulletManager(),
                            false
                        );
                } else {
                    fireAimedFan(
                        manager,
                        5,
                        45f,
                        170f,
                        "bullet_danmaku_orange"
                    );
                }

            } else if (phaseIndex == 1) {
                if (shotIndex % 3 == 0) {
                    AlternatingRingShot freezeRing =
                        new AlternatingRingShot(
                            105f,
                            18,
                            10,
                            2,
                            35f
                        );

                    freezeRing.setRotationSpeed(
                        8f
                    );

                    freezeRing.execute(
                        boss.getX()
                            + boss.getWidth() / 2f,
                        boss.getY()
                            + boss.getHeight() / 2f,
                        manager.getBulletManager(),
                        false
                    );
                } else {
                    fireAimedFan(
                        manager,
                        6,
                        70f,
                        150f,
                        "bullet_danmaku_green"
                    );
                }

            } else {
                if (shotIndex % 2 == 0) {
                    new RingShot(
                        125f,
                        32,
                        10,
                        new LinearBulletMovement()
                    )
                        .withLayers(
                            2,
                            80f
                        )
                        .withAngleOffset(
                            shotIndex * 5f
                        )
                        .withSpriteKey(
                            "bullet_danmaku_blue"
                        )
                        .execute(
                            boss.getX()
                                + boss.getWidth() / 2f,
                            boss.getY()
                                + boss.getHeight() / 2f,
                            manager.getBulletManager(),
                            false
                        );
                } else {
                    fireAimedFan(
                        manager,
                        7,
                        84f,
                        165f,
                        "bullet_danmaku_purple"
                    );
                }
            }
        }

        @Override
        protected WaveState nextPhase() {
            if (phaseIndex == 0) {
                return new CirnoNonSpell(1);
            }

            if (phaseIndex == 1) {
                return new CirnoNonSpell(2);
            }

            return new Clear();
        }
    }

    public static final class Clear
        extends StageClearState {

        @Override
        public void onEnter(
            LevelWaveManager manager
        ) {
            System.out.println(
                "=== STAGE 2 CLEAR! ==="
            );

            Boss boss =
                manager.getBoss();

            if (
                boss != null
                    && !boss.isDestroyed()
            ) {
                boss.destroy();
            }
        }

        @Override
        public void update(
            LevelWaveManager manager,
            float delta
        ) {
        }
    }

    private static void clearFairies(
        LevelWaveManager manager
    ) {
        List<Fairy> fairies =
            manager.getFairies();

        if (fairies == null) {
            return;
        }

        for (Fairy fairy : fairies) {
            if (fairy != null) {
                fairy.destroy();
            }
        }

        fairies.clear();
    }

    private static void updateFairies(
        LevelWaveManager manager,
        float delta
    ) {
        List<Fairy> fairies =
            manager.getFairies();

        if (fairies == null) {
            return;
        }

        Iterator<Fairy> iterator =
            fairies.iterator();

        while (iterator.hasNext()) {
            Fairy fairy = iterator.next();

            if (
                fairy == null
                    || fairy.isDestroyed()
                    || fairy.isOffScreen(
                    FIELD_WIDTH,
                    FIELD_HEIGHT
                )
            ) {
                if (
                    fairy != null
                        && !fairy.isDestroyed()
                ) {
                    fairy.destroy();
                }

                iterator.remove();
                continue;
            }

            boolean onScreen =
                fairy.getX() >= 0f
                    && fairy.getX() <= FIELD_WIDTH
                    && fairy.getY() >= 0f
                    && fairy.getY() <= FIELD_HEIGHT;

            if (
                onScreen
                    && fairy.getShootingPattern() != null
                    && fairy.canShoot(delta)
            ) {
                fairy.shootBullet(
                    manager.getBulletManager()
                );
            }
        }
    }
}
