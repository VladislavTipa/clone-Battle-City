package com.battlecity.entity;

import com.battlecity.Constants;
import com.battlecity.map.Level;
import com.battlecity.map.TileType;
import com.battlecity.skin.Skin;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;

public class Bullet extends Entity {
    public final Direction direction;
    public final boolean fromPlayer;
    private final float speed;

    public Bullet(float x, float y, Direction direction, boolean fromPlayer) {
        this.x = x;
        this.y = y;
        this.direction = direction;
        this.fromPlayer = fromPlayer;
        this.speed = Constants.BULLET_SPEED;
        this.width = 4;
        this.height = 4;
    }

    @Override
    public void update() {}

    public void update(Level level, List<Tank> tanks) {
        if (!alive) return;

        float dx = 0, dy = 0;
        switch (direction) {
            case UP    -> dy = -speed;
            case DOWN  -> dy =  speed;
            case LEFT  -> dx = -speed;
            case RIGHT -> dx =  speed;
        }
        x += dx;
        y += dy;

        // Boundary check
        if (x < 0 || y < 0 ||
            x + width > Constants.GRID_WIDTH * Constants.TILE_SIZE ||
            y + height > Constants.GRID_HEIGHT * Constants.TILE_SIZE) {
            alive = false;
            return;
        }

        // Tile collision
        checkTileCollision(level);
        if (!alive) return;

        // Tank collision
        for (Tank tank : tanks) {
            if (!tank.alive) continue;
            if (fromPlayer && tank instanceof PlayerTank) continue;
            if (!fromPlayer && tank instanceof EnemyTank) continue;
            if (getBounds().intersects(tank.getBounds())) {
                tank.health--;
                if (tank.health <= 0) tank.alive = false;
                alive = false;
                return;
            }
        }
    }

    private void checkTileCollision(Level level) {
        int ts = Constants.TILE_SIZE;
        // Check all four corners
        int[] xs = {(int) x, (int) (x + width - 1)};
        int[] ys = {(int) y, (int) (y + height - 1)};

        for (int bx : xs) {
            for (int by : ys) {
                int col = bx / ts;
                int row = by / ts;
                TileType tile = level.getTile(col, row);
                if (tile == TileType.BRICK) {
                    level.damageTile(col, row);
                    alive = false;
                    return;
                } else if (tile == TileType.STEEL) {
                    alive = false;
                    return;
                } else if (tile == TileType.BASE) {
                    level.damageTile(col, row);
                    alive = false;
                    return;
                }
            }
        }
    }

    @Override
    public void render(Graphics2D g, int scale) {
        if (!alive) return;
        g.setColor(java.awt.Color.WHITE);
        int rx = (int)(x * scale);
        int ry = (int)(y * scale);
        int rw = width * scale;
        int rh = height * scale;
        g.fillRect(rx, ry, rw, rh);
    }

    public void render(Graphics2D g, int scale, Skin skin) {
        if (!alive) return;
        if (skin != null && skin.bullet != null) {
            int rx = (int)(x * scale) - scale;
            int ry = (int)(y * scale) - scale;
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                               RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g.drawImage(skin.bullet, rx, ry,
                        Constants.TILE_SIZE * scale, Constants.TILE_SIZE * scale, null);
        } else {
            render(g, scale);
        }
    }
}
