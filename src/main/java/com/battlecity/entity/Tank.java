package com.battlecity.entity;

import com.battlecity.Constants;
import com.battlecity.map.Level;
import com.battlecity.map.TileType;

import java.awt.Graphics2D;
import java.awt.Rectangle;

public abstract class Tank extends Entity {
    public Direction direction = Direction.UP;
    public float speed;
    public int health;
    public int maxHealth;
    public long lastShotTime = 0;
    public long shootCooldown;
    public String skinId;

    // Tank is 14x14 with 1px padding
    protected static final int TANK_SIZE = 14;

    protected Tank() {
        this.width = TANK_SIZE;
        this.height = TANK_SIZE;
    }

    public void move(Direction dir, Level level) {
        direction = dir;

        float newX = x;
        float newY = y;

        switch (dir) {
            case UP    -> newY -= speed;
            case DOWN  -> newY += speed;
            case LEFT  -> newX -= speed;
            case RIGHT -> newX += speed;
        }

        // Align to grid on perpendicular axis for smooth turning
        int ts = Constants.TILE_SIZE;
        if (dir == Direction.UP || dir == Direction.DOWN) {
            float snapped = Math.round(newX / ts) * ts + 1;
            if (Math.abs(newX - snapped) <= speed + 1) newX = snapped;
        } else {
            float snapped = Math.round(newY / ts) * ts + 1;
            if (Math.abs(newY - snapped) <= speed + 1) newY = snapped;
        }

        // Clamp to field
        float maxX = Constants.GRID_WIDTH  * ts - width  - 1;
        float maxY = Constants.GRID_HEIGHT * ts - height - 1;
        newX = Math.max(1, Math.min(newX, maxX));
        newY = Math.max(1, Math.min(newY, maxY));

        if (!collidesWithTiles(newX, newY, level)) {
            x = newX;
            y = newY;
        }
    }

    private boolean collidesWithTiles(float nx, float ny, Level level) {
        int ts = Constants.TILE_SIZE;
        // Four corners of the tank rectangle
        int[] xs = {(int) nx, (int)(nx + width - 1)};
        int[] ys = {(int) ny, (int)(ny + height - 1)};

        for (int cx : xs) {
            for (int cy : ys) {
                int col = cx / ts;
                int row = cy / ts;
                TileType tile = level.getTile(col, row);
                if (tile.isSolid()) return true;
            }
        }
        return false;
    }

    public void alignToGrid() {
        int ts = Constants.TILE_SIZE;
        x = Math.round(x / ts) * ts + 1f;
        y = Math.round(y / ts) * ts + 1f;
    }

    public Bullet shoot() {
        long now = System.currentTimeMillis();
        if (now - lastShotTime < shootCooldown) return null;
        lastShotTime = now;

        float bx, by;
        int ts = Constants.TILE_SIZE;
        switch (direction) {
            case UP    -> { bx = x + width / 2f - 2; by = y - 4; }
            case DOWN  -> { bx = x + width / 2f - 2; by = y + height; }
            case LEFT  -> { bx = x - 4;               by = y + height / 2f - 2; }
            default    -> { bx = x + width;            by = y + height / 2f - 2; }
        }
        return new Bullet(bx, by, direction, this instanceof PlayerTank);
    }

    @Override
    public Rectangle getBounds() {
        return new Rectangle((int) x, (int) y, width, height);
    }
}
