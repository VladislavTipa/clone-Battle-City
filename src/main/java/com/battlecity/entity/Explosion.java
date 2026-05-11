package com.battlecity.entity;

import com.battlecity.Constants;
import com.battlecity.skin.Skin;

import java.awt.Color;
import java.awt.Graphics2D;

public class Explosion {
    public int x, y;
    private int frame = 0;
    private long frameTimer = 0;
    private static final long FRAME_DURATION = 80;
    public boolean finished = false;

    public Explosion(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void update(long deltaMs) {
        if (finished) return;
        frameTimer += deltaMs;
        if (frameTimer >= FRAME_DURATION) {
            frameTimer = 0;
            frame++;
            if (frame >= 4) finished = true;
        }
    }

    public void render(Graphics2D g, Skin skin, int scale) {
        if (finished) return;
        int ts = Constants.TILE_SIZE;
        int rx = x * scale - ts * scale / 2;
        int ry = y * scale - ts * scale / 2;
        int size = ts * 2 * scale;

        if (skin != null && skin.explosionFrames != null && frame < skin.explosionFrames.length) {
            g.drawImage(skin.explosionFrames[frame], rx, ry, size, size, null);
        } else {
            g.setColor(new Color(0xFFD700));
            g.fillOval(rx + size / 4, ry + size / 4, size / 2, size / 2);
        }
    }
}
