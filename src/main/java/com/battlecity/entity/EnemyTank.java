package com.battlecity.entity;

import com.battlecity.Constants;
import com.battlecity.skin.Skin;

import java.awt.Graphics2D;
import java.awt.RenderingHints;

public class EnemyTank extends Tank {
    public final EnemyType type;

    private long spawnBlinkEnd;
    private long lastBlinkTime;
    private boolean blinkVisible = true;
    private static final long BLINK_INTERVAL_MS = 200;

    public EnemyTank(EnemyType type, int col, int row) {
        this.type = type;
        int ts = Constants.TILE_SIZE;
        this.x = col * ts + 1f;
        this.y = row * ts + 1f;
        this.direction = Direction.DOWN;

        switch (type) {
            case BASIC -> {
                this.speed = 0.75f;
                this.health = 1;
                this.maxHealth = 1;
                this.shootCooldown = 3000;
            }
            case FAST -> {
                this.speed = 1.5f;
                this.health = 1;
                this.maxHealth = 1;
                this.shootCooldown = 2500;
            }
            case ARMORED -> {
                this.speed = 0.75f;
                this.health = 4;
                this.maxHealth = 4;
                this.shootCooldown = 4000;
            }
        }

        long now = System.currentTimeMillis();
        spawnBlinkEnd = now + 1000;
        lastBlinkTime = now;
    }

    // Blink logic lives here, not in render
    public void updateBlink() {
        long now = System.currentTimeMillis();
        if (now >= spawnBlinkEnd) {
            blinkVisible = true;
            return;
        }
        if (now - lastBlinkTime >= BLINK_INTERVAL_MS) {
            lastBlinkTime = now;
            blinkVisible = !blinkVisible;
        }
    }

    @Override
    public void update() {}

    @Override
    public void render(Graphics2D g, int scale) {
        render(g, scale, null);
    }

    public void render(Graphics2D g, int scale, Skin skin) {
        if (!alive) return;
        updateBlink();
        if (!blinkVisible) return;

        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                           RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        java.awt.image.BufferedImage sprite = null;
        if (skin != null && skin.enemySprites != null) {
            java.awt.image.BufferedImage[] dirs = skin.enemySprites.get(type);
            if (dirs != null) {
                sprite = switch (direction) {
                    case UP    -> dirs[0];
                    case DOWN  -> dirs[1];
                    case LEFT  -> dirs[2];
                    case RIGHT -> dirs[3];
                };
            }
        }

        int ts = Constants.TILE_SIZE;
        int rx = (int)((x - 1) * scale);
        int ry = (int)((y - 1) * scale);
        int size = ts * scale;

        if (sprite != null) {
            g.drawImage(sprite, rx, ry, size, size, null);
        } else {
            java.awt.Color c = switch (type) {
                case BASIC   -> new java.awt.Color(0xC0C0C0);
                case FAST    -> new java.awt.Color(0x4ECDC4);
                case ARMORED -> new java.awt.Color(0xFF6B6B);
            };
            g.setColor(c);
            g.fillRect(rx + scale, ry + scale, size - 2 * scale, size - 2 * scale);
        }

        // Health bar for ARMORED
        if (type == EnemyType.ARMORED && health < maxHealth) {
            int barW = size;
            int filled = (int)((float) health / maxHealth * barW);
            g.setColor(java.awt.Color.RED);
            g.fillRect(rx, ry - scale, barW, scale / 2);
            g.setColor(java.awt.Color.GREEN);
            g.fillRect(rx, ry - scale, filled, scale / 2);
        }
    }
}
