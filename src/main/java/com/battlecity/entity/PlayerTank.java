package com.battlecity.entity;

import com.battlecity.Constants;
import com.battlecity.core.InputHandler;
import com.battlecity.map.Level;
import com.battlecity.skin.Skin;

import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;

public class PlayerTank extends Tank {
    public int lives = 3;
    public int score = 0;

    private long spawnProtectionEnd = 0;
    private long blinkTimer = 0;
    private boolean blinkVisible = true;
    private static final long SPAWN_PROTECTION_MS = 2000;
    private static final long BLINK_INTERVAL_MS = 200;

    public PlayerTank() {
        this.speed = Constants.PLAYER_SPEED;
        this.health = 1;
        this.maxHealth = 1;
        this.shootCooldown = 300;
        respawn();
    }

    public void respawn() {
        int ts = Constants.TILE_SIZE;
        this.x = 4 * ts + 1;
        this.y = 10 * ts + 1;
        this.direction = Direction.UP;
        this.health = 1;
        this.alive = true;
        this.spawnProtectionEnd = System.currentTimeMillis() + SPAWN_PROTECTION_MS;
        this.blinkVisible = true;
        this.blinkTimer = 0;
    }

    public boolean isInvincible() {
        return System.currentTimeMillis() < spawnProtectionEnd;
    }

    public void update(InputHandler input, Level level) {
        if (!alive) return;

        long now = System.currentTimeMillis();
        if (now < spawnProtectionEnd) {
            blinkTimer += 16;
            if (blinkTimer >= BLINK_INTERVAL_MS) {
                blinkTimer = 0;
                blinkVisible = !blinkVisible;
            }
        } else {
            blinkVisible = true;
        }

        if (input.isPressed(KeyEvent.VK_W) || input.isPressed(KeyEvent.VK_UP)) {
            move(Direction.UP, level);
        } else if (input.isPressed(KeyEvent.VK_S) || input.isPressed(KeyEvent.VK_DOWN)) {
            move(Direction.DOWN, level);
        } else if (input.isPressed(KeyEvent.VK_A) || input.isPressed(KeyEvent.VK_LEFT)) {
            move(Direction.LEFT, level);
        } else if (input.isPressed(KeyEvent.VK_D) || input.isPressed(KeyEvent.VK_RIGHT)) {
            move(Direction.RIGHT, level);
        }
    }

    public boolean tryShoot(InputHandler input) {
        if (!alive) return false;
        if (input.isJustPressed(KeyEvent.VK_SPACE)) {
            return true;
        }
        return false;
    }

    public void die() {
        lives--;
        alive = false;
    }

    @Override
    public void update() {}

    @Override
    public void render(Graphics2D g, int scale) {
        render(g, scale, null);
    }

    public void render(Graphics2D g, int scale, Skin skin) {
        if (!alive) return;
        if (!blinkVisible) return;

        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                           RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        java.awt.image.BufferedImage sprite = null;
        if (skin != null) {
            sprite = switch (direction) {
                case UP    -> skin.playerUp;
                case DOWN  -> skin.playerDown;
                case LEFT  -> skin.playerLeft;
                case RIGHT -> skin.playerRight;
            };
        }

        int ts = Constants.TILE_SIZE;
        int rx = (int)((x - 1) * scale);
        int ry = (int)((y - 1) * scale);
        int size = ts * scale;

        if (isInvincible()) {
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.7f));
        }

        if (sprite != null) {
            g.drawImage(sprite, rx, ry, size, size, null);
        } else {
            g.setColor(new java.awt.Color(0xF5A623));
            g.fillRect(rx + scale, ry + scale, size - 2 * scale, size - 2 * scale);
        }

        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
    }
}
