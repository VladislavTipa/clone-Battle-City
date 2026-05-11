package com.battlecity.skin;

import com.battlecity.Constants;
import com.battlecity.map.Level;
import com.battlecity.map.TileType;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

public class SkinRenderer {

    public void renderLevel(Graphics2D g, Level level, Skin skin, int scale) {
        int ts = Constants.TILE_SIZE;
        int cols = Level.COLS;
        int rows = Level.ROWS;

        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                           RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        // Pass 1: floor tiles (empty, water, ice)
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                TileType t = level.getTile(col, row);
                BufferedImage img = switch (t) {
                    case WATER -> level.getWaterFrame() == 0 ? skin.tileWater : skin.tileWater2;
                    case ICE   -> skin.tileIce;
                    default    -> skin.tileEmpty;
                };
                drawTile(g, img, col, row, ts, scale);
            }
        }

        // Pass 2: solid tiles (brick, steel, base) — drawn over floor
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                TileType t = level.getTile(col, row);
                BufferedImage img = switch (t) {
                    case BRICK -> skin.tileBrick;
                    case STEEL -> skin.tileSteel;
                    case BASE  -> skin.baseAlive;
                    default    -> null;
                };
                if (img != null) drawTile(g, img, col, row, ts, scale);
            }
        }
    }

    public void renderBushLayer(Graphics2D g, Level level, Skin skin, int scale) {
        int ts = Constants.TILE_SIZE;
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                           RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        for (int row = 0; row < Level.ROWS; row++) {
            for (int col = 0; col < Level.COLS; col++) {
                if (level.getTile(col, row) == TileType.BUSH) {
                    drawTile(g, skin.tileBush, col, row, ts, scale);
                }
            }
        }
    }

    private void drawTile(Graphics2D g, BufferedImage img, int col, int row, int ts, int scale) {
        if (img == null) return;
        g.drawImage(img, col * ts * scale, row * ts * scale, ts * scale, ts * scale, null);
    }
}
