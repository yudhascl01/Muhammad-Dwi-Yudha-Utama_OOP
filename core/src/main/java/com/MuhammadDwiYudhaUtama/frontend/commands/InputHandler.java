
package com.MuhammadDwiYudhaUtama.frontend.commands;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;

import com.MuhammadDwiYudhaUtama.frontend.objects.GameObject;

import java.util.ArrayList;
import java.util.List;

public class InputHandler {

    private int keyShoot = Input.Keys.Z;
    private int keyBomb = Input.Keys.X;
    private int keyFocus = Input.Keys.SHIFT_LEFT;

    private static final int SECONDARY_SHOOT_KEY =
        Input.Keys.J;

    private static final int SECONDARY_BOMB_KEY =
        Input.Keys.K;

    private final ShootCommand shootCommand =
        new ShootCommand();

    private final BombCommand bombCommand =
        new BombCommand();

    private final FocusCommand focusOn =
        new FocusCommand(true);

    private final FocusCommand focusOff =
        new FocusCommand(false);

    private final MoveCommand moveCommand =
        new MoveCommand(0f, 0f);

    private final List<Command> activeCommands =
        new ArrayList<>();

    public InputHandler() {
    }

    public InputHandler(
        List<GameObject> entities
    ) {
        bombCommand.setEntities(entities);
    }

    public void setEntities(
        List<GameObject> entities
    ) {
        bombCommand.setEntities(entities);
    }

    public int getKeyShoot() {
        return keyShoot;
    }

    public void setKeyShoot(int keyShoot) {
        this.keyShoot = keyShoot;
    }

    public int getKeyBomb() {
        return keyBomb;
    }

    public void setKeyBomb(int keyBomb) {
        this.keyBomb = keyBomb;
    }

    public int getKeyFocus() {
        return keyFocus;
    }

    public void setKeyFocus(int keyFocus) {
        this.keyFocus = keyFocus;
    }

    public List<Command> handleInput(
        float delta
    ) {
        activeCommands.clear();

        if (Gdx.input == null) {
            return activeCommands;
        }

        boolean focusHeld =
            Gdx.input.isKeyPressed(keyFocus)
                || Gdx.input.isKeyPressed(
                Input.Keys.SHIFT_RIGHT
            );

        activeCommands.add(
            focusHeld
                ? focusOn
                : focusOff
        );

        float dx = 0f;
        float dy = 0f;

        if (
            Gdx.input.isKeyPressed(Input.Keys.W)
                || Gdx.input.isKeyPressed(
                Input.Keys.UP
            )
        ) {
            dy += 1f;
        }

        if (
            Gdx.input.isKeyPressed(Input.Keys.S)
                || Gdx.input.isKeyPressed(
                Input.Keys.DOWN
            )
        ) {
            dy -= 1f;
        }

        if (
            Gdx.input.isKeyPressed(Input.Keys.A)
                || Gdx.input.isKeyPressed(
                Input.Keys.LEFT
            )
        ) {
            dx -= 1f;
        }

        if (
            Gdx.input.isKeyPressed(Input.Keys.D)
                || Gdx.input.isKeyPressed(
                Input.Keys.RIGHT
            )
        ) {
            dx += 1f;
        }

        float speed =
            focusHeld ? 0.45f : 1f;

        moveCommand.set(
            dx * delta * speed,
            dy * delta * speed
        );

        activeCommands.add(moveCommand);

        // Z / J: menembak selama tombol ditahan.
        if (
            Gdx.input.isKeyPressed(keyShoot)
                || Gdx.input.isKeyPressed(
                SECONDARY_SHOOT_KEY
            )
        ) {
            activeCommands.add(shootCommand);
        }

        // X / K: Bomb hanya dieksekusi sekali per penekanan.
        if (
            Gdx.input.isKeyJustPressed(keyBomb)
                || Gdx.input.isKeyJustPressed(
                SECONDARY_BOMB_KEY
            )
        ) {
            activeCommands.add(bombCommand);
        }

        return activeCommands;
    }
}
