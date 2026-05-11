package com.battlecity.util;

import com.battlecity.entity.Direction;
import com.battlecity.entity.EnemyType;

import java.awt.Color;
import java.awt.image.BufferedImage;

public class SpriteGenerator {

    private static final int S = 16;

    // Palette
    private static final int C_PLAYER   = 0xFFF5A623;
    private static final int C_PLAYER_D = 0xFFC47D0E;
    private static final int C_TRACK    = 0xFF5C5C5C;
    private static final int C_ENEMY1   = 0xFF4ECDC4;
    private static final int C_ENEMY2   = 0xFFC0C0C0;
    private static final int C_ENEMY3   = 0xFFFF6B6B;
    private static final int C_BRICK_L  = 0xFFE94560;
    private static final int C_BRICK_D  = 0xFFC23152;
    private static final int C_STEEL_L  = 0xFFA8A8A8;
    private static final int C_STEEL_D  = 0xFF505050;
    private static final int C_WATER    = 0xFF0F3460;
    private static final int C_WATER2   = 0xFF1A5276;
    private static final int C_BUSH     = 0xFF2ECC71;
    private static final int C_BG       = 0xFF1A1A2E;
    private static final int C_EXPLO    = 0xFFFFD700;
    private static final int C_EAGLE    = 0xFFD4AF37;
    private static final int C_ICE      = 0xFFADD8E6;
    private static final int C_TRANSPARENT = 0x00000000;

    private static BufferedImage img() {
        return new BufferedImage(S, S, BufferedImage.TYPE_INT_ARGB);
    }

    public static BufferedImage generatePlayerTank(Direction dir, Color bodyColor) {
        BufferedImage img = img();
        int body = bodyColor.getRGB();
        int dark = bodyColor.darker().getRGB();
        drawTank(img, dir, body, dark, C_TRACK);
        return img;
    }

    public static BufferedImage generateEnemyTank(Direction dir, EnemyType type) {
        int body = switch (type) {
            case BASIC   -> C_ENEMY2;
            case FAST    -> C_ENEMY1;
            case ARMORED -> C_ENEMY3;
        };
        int dark = new Color(body).darker().getRGB();
        BufferedImage img = img();
        drawTank(img, dir, body, dark, C_TRACK);
        return img;
    }

    private static void drawTank(BufferedImage img, Direction dir, int body, int dark, int track) {
        // Fill background transparent
        for (int y = 0; y < S; y++)
            for (int x = 0; x < S; x++)
                img.setRGB(x, y, C_TRANSPARENT);

        switch (dir) {
            case UP -> {
                // Tracks
                fillRect(img, 0, 4, 3, 12, track);
                fillRect(img, 13, 4, 3, 12, track);
                // Body
                fillRect(img, 3, 3, 10, 12, body);
                // Turret base
                fillRect(img, 5, 2, 6, 5, dark);
                // Barrel
                fillRect(img, 7, 0, 2, 5, dark);
            }
            case DOWN -> {
                fillRect(img, 0, 0, 3, 12, track);
                fillRect(img, 13, 0, 3, 12, track);
                fillRect(img, 3, 1, 10, 12, body);
                fillRect(img, 5, 9, 6, 5, dark);
                fillRect(img, 7, 11, 2, 5, dark);
            }
            case LEFT -> {
                fillRect(img, 4, 0, 12, 3, track);
                fillRect(img, 4, 13, 12, 3, track);
                fillRect(img, 3, 3, 12, 10, body);
                fillRect(img, 2, 5, 5, 6, dark);
                fillRect(img, 0, 7, 5, 2, dark);
            }
            case RIGHT -> {
                fillRect(img, 0, 0, 12, 3, track);
                fillRect(img, 0, 13, 12, 3, track);
                fillRect(img, 1, 3, 12, 10, body);
                fillRect(img, 9, 5, 5, 6, dark);
                fillRect(img, 11, 7, 5, 2, dark);
            }
        }
    }

    public static BufferedImage generateBrickTile() {
        BufferedImage img = img();
        for (int y = 0; y < S; y++)
            for (int x = 0; x < S; x++) {
                boolean mortar = (x % 8 == 0) || (y % 4 == 0) ||
                                 ((y / 4) % 2 == 0 && (x + 4) % 8 == 0);
                img.setRGB(x, y, mortar ? C_BRICK_D : C_BRICK_L);
            }
        return img;
    }

    public static BufferedImage generateSteelTile() {
        BufferedImage img = img();
        for (int y = 0; y < S; y++)
            for (int x = 0; x < S; x++) {
                boolean dark = (x == 0 || y == 0 || x == S - 1 || y == S - 1)
                               || (x == 8 || y == 8);
                img.setRGB(x, y, dark ? C_STEEL_D : C_STEEL_L);
            }
        return img;
    }

    public static BufferedImage generateWaterTile(int frame) {
        BufferedImage img = img();
        int a = frame == 0 ? C_WATER : C_WATER2;
        int b = frame == 0 ? C_WATER2 : C_WATER;
        for (int y = 0; y < S; y++)
            for (int x = 0; x < S; x++) {
                boolean wave = ((x + y) % 4 < 2);
                img.setRGB(x, y, wave ? a : b);
            }
        return img;
    }

    public static BufferedImage generateBushTile() {
        BufferedImage img = img();
        for (int y = 0; y < S; y++)
            for (int x = 0; x < S; x++) {
                boolean leaf = ((x + y * 2) % 5 != 0);
                img.setRGB(x, y, leaf ? C_BUSH : C_TRANSPARENT);
            }
        return img;
    }

    public static BufferedImage generateIceTile() {
        BufferedImage img = img();
        for (int y = 0; y < S; y++)
            for (int x = 0; x < S; x++) {
                boolean crack = (x == 5 && y > 3 && y < 10) || (y == 5 && x > 6 && x < 12);
                img.setRGB(x, y, crack ? 0xFFFFFFFF : C_ICE);
            }
        return img;
    }

    public static BufferedImage generateEmptyTile() {
        BufferedImage img = img();
        for (int y = 0; y < S; y++)
            for (int x = 0; x < S; x++)
                img.setRGB(x, y, C_BG);
        return img;
    }

    public static BufferedImage generateEagle(boolean alive) {
        BufferedImage img = img();
        for (int y = 0; y < S; y++)
            for (int x = 0; x < S; x++)
                img.setRGB(x, y, C_BG);
        if (alive) {
            // Wings
            fillRect(img, 1, 6, 4, 4, C_EAGLE);
            fillRect(img, 11, 6, 4, 4, C_EAGLE);
            // Body
            fillRect(img, 5, 4, 6, 8, C_EAGLE);
            // Head
            fillRect(img, 6, 2, 4, 4, C_EAGLE);
            // Eye
            img.setRGB(7, 3, 0xFF000000);
            img.setRGB(9, 3, 0xFF000000);
        } else {
            // Dead eagle — X shape
            for (int i = 2; i < 14; i++) {
                img.setRGB(i, i, 0xFF888888);
                img.setRGB(15 - i, i, 0xFF888888);
            }
        }
        return img;
    }

    public static BufferedImage generateExplosion(int frame) {
        BufferedImage img = img();
        for (int y = 0; y < S; y++)
            for (int x = 0; x < S; x++)
                img.setRGB(x, y, C_TRANSPARENT);

        int cx = 8, cy = 8;
        int[] radii = {2, 4, 6, 5};
        int r = radii[Math.min(frame, 3)];

        for (int y = 0; y < S; y++)
            for (int x = 0; x < S; x++) {
                int dx = x - cx, dy = y - cy;
                if (dx * dx + dy * dy <= r * r) {
                    int inner = r / 2;
                    boolean core = dx * dx + dy * dy <= inner * inner;
                    img.setRGB(x, y, core ? 0xFFFFFFFF : C_EXPLO);
                }
            }
        return img;
    }

    public static BufferedImage generateBullet(Direction dir) {
        BufferedImage img = img();
        for (int y = 0; y < S; y++)
            for (int x = 0; x < S; x++)
                img.setRGB(x, y, C_TRANSPARENT);

        switch (dir) {
            case UP, DOWN   -> fillRect(img, 7, 6, 2, 4, 0xFFFFFFFF);
            case LEFT, RIGHT -> fillRect(img, 6, 7, 4, 2, 0xFFFFFFFF);
        }
        return img;
    }

    public static BufferedImage generateLifeIcon() {
        BufferedImage img = img();
        for (int y = 0; y < S; y++)
            for (int x = 0; x < S; x++)
                img.setRGB(x, y, C_TRANSPARENT);
        // Simple tank silhouette
        fillRect(img, 4, 4, 8, 8, C_PLAYER);
        fillRect(img, 7, 2, 2, 5, C_PLAYER_D);
        return img;
    }

    public static BufferedImage generateEnemyIcon() {
        BufferedImage img = img();
        for (int y = 0; y < S; y++)
            for (int x = 0; x < S; x++)
                img.setRGB(x, y, C_TRANSPARENT);
        fillRect(img, 4, 4, 8, 8, C_ENEMY2);
        fillRect(img, 7, 10, 2, 4, C_ENEMY2);
        return img;
    }

    private static void fillRect(BufferedImage img, int x, int y, int w, int h, int color) {
        for (int row = y; row < Math.min(y + h, S); row++)
            for (int col = x; col < Math.min(x + w, S); col++)
                if (col >= 0 && row >= 0)
                    img.setRGB(col, row, color);
    }
}
