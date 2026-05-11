package com.battlecity.ui;

import com.battlecity.Constants;
import com.battlecity.skin.Skin;
import com.battlecity.util.Fonts;

import java.awt.Color;
import java.awt.Graphics2D;

public class HUD {
    private static final Color BG  = new Color(0x1A1A2E);
    private static final Color FG  = new Color(0xF5A623);
    private static final Color DIM = new Color(0x666666);

    public void render(Graphics2D g, Skin skin, int enemiesLeft, int lives, int score, int level) {
        int ox = Constants.PANEL_WIDTH;
        int w  = Constants.SIDEBAR_WIDTH;
        int h  = Constants.PANEL_HEIGHT;

        g.setColor(BG);
        g.fillRect(ox, 0, w, h);

        // Divider
        g.setColor(DIM);
        g.fillRect(ox, 0, 1, h);

        int iconSize = 12;
        int cols = 2;
        int y = 18;

        // Enemies
        g.setFont(Fonts.bold(11));
        g.setColor(FG);
        g.drawString("ВРАГИ", ox + 16, y);
        y += 16;

        for (int i = 0; i < enemiesLeft; i++) {
            int col = i % cols;
            int row = i / cols;
            int ix = ox + 10 + col * (iconSize + 4);
            int iy = y + row * (iconSize + 4);
            if (skin != null && skin.enemyIcon != null) {
                g.drawImage(skin.enemyIcon, ix, iy, iconSize, iconSize, null);
            } else {
                g.setColor(new Color(0xC0C0C0));
                g.fillRect(ix, iy, iconSize, iconSize);
                g.setColor(FG);
            }
        }

        y += ((Math.max(enemiesLeft, 1) + cols - 1) / cols) * (iconSize + 4) + 12;

        // Lives
        g.setFont(Fonts.bold(11));
        g.setColor(FG);
        g.drawString("ЖИЗНИ", ox + 16, y);
        y += 16;

        for (int i = 0; i < lives; i++) {
            int col = i % cols;
            int row = i / cols;
            int ix = ox + 10 + col * (iconSize + 4);
            int iy = y + row * (iconSize + 4);
            if (skin != null && skin.lifeIcon != null) {
                g.drawImage(skin.lifeIcon, ix, iy, iconSize, iconSize, null);
            } else {
                g.setColor(new Color(0xF5A623));
                g.fillRect(ix, iy, iconSize, iconSize);
                g.setColor(FG);
            }
        }

        // Score and level at the bottom
        int by = h - 90;
        g.setColor(FG);
        g.setFont(Fonts.bold(11));
        g.drawString("СЧЁТ", ox + 10, by);
        by += 16;
        g.setFont(Fonts.plain(12));
        g.drawString(String.format("%05d", score), ox + 10, by);
        by += 22;
        g.setFont(Fonts.bold(11));
        g.drawString(String.format("УРОВЕНЬ %02d", level), ox + 10, by);
    }
}
