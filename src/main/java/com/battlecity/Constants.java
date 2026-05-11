package com.battlecity;

public final class Constants {
    private Constants() {}

    public static final int TILE_SIZE     = 16;
    public static final int SCALE         = 3;
    public static final int GRID_WIDTH    = 13;
    public static final int GRID_HEIGHT   = 13;
    public static final int PANEL_WIDTH   = TILE_SIZE * SCALE * GRID_WIDTH;   // 624
    public static final int PANEL_HEIGHT  = TILE_SIZE * SCALE * GRID_HEIGHT;  // 624
    public static final int SIDEBAR_WIDTH = 120;
    public static final int WINDOW_WIDTH  = PANEL_WIDTH + SIDEBAR_WIDTH;      // 744
    public static final int WINDOW_HEIGHT = PANEL_HEIGHT;                     // 624

    public static final int TARGET_FPS    = 60;
    public static final float BULLET_SPEED = 4f;
    public static final float PLAYER_SPEED = 2f;
    public static final float ENEMY_SPEED  = 1f;
    public static final int MAX_ENEMIES_ON_MAP = 4;
    public static final int TOTAL_ENEMIES  = 10;
}
