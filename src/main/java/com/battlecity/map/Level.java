package com.battlecity.map;

import com.battlecity.Constants;

import java.awt.Rectangle;

public class Level {
    public static final int COLS = Constants.GRID_WIDTH;
    public static final int ROWS = Constants.GRID_HEIGHT;

    private final TileType[][] tiles;
    private final int[][] brickHealth; // 4 shots per brick
    private long waterTimer;
    private int waterFrame;
    private boolean baseDestroyed;

    public static final int BRICK_MAX_HEALTH = 4;

    public Level(TileType[][] tiles) {
        this.tiles = tiles;
        this.brickHealth = new int[ROWS][COLS];
        for (int r = 0; r < ROWS; r++)
            for (int c = 0; c < COLS; c++)
                if (tiles[r][c] == TileType.BRICK)
                    brickHealth[r][c] = BRICK_MAX_HEALTH;
    }

    public TileType getTile(int col, int row) {
        if (col < 0 || col >= COLS || row < 0 || row >= ROWS) return TileType.STEEL;
        return tiles[row][col];
    }

    public int getBrickHealth(int col, int row) {
        if (col < 0 || col >= COLS || row < 0 || row >= ROWS) return 0;
        return brickHealth[row][col];
    }

    public void setTile(int col, int row, TileType type) {
        if (col < 0 || col >= COLS || row < 0 || row >= ROWS) return;
        tiles[row][col] = type;
    }

    // Returns true if tile was destroyed
    public boolean damageTile(int col, int row) {
        TileType t = getTile(col, row);
        if (t == TileType.BRICK) {
            brickHealth[row][col]--;
            if (brickHealth[row][col] <= 0) {
                setTile(col, row, TileType.EMPTY);
                return true;
            }
            return false;
        } else if (t == TileType.BASE) {
            setTile(col, row, TileType.EMPTY);
            baseDestroyed = true;
            return true;
        }
        return false;
    }

    public boolean isBaseDestroyed() {
        return baseDestroyed;
    }

    public void update(long deltaMs) {
        waterTimer += deltaMs;
        if (waterTimer >= 500) {
            waterTimer = 0;
            waterFrame = 1 - waterFrame;
        }
    }

    public int getWaterFrame() { return waterFrame; }

    public Rectangle getTileBounds(int col, int row) {
        int ts = Constants.TILE_SIZE;
        return new Rectangle(col * ts, row * ts, ts, ts);
    }

    public TileType[][] getTiles() { return tiles; }
}
