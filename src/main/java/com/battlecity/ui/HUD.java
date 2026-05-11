package com.battlecity.ui;

import com.battlecity.Constants;
import com.battlecity.skin.Skin;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

public class HUD {
    private static final Color BG = new Color(0x1A1A2E);
    private static final Color FG = new Color(0xF5A623);
    private static final Font FONT = new Font("Monospaced", Font.BOLD, 12);
    private static final Font SMALL = new Font("Monospaced", Font.BOLD, 10);

    public void render(Graphics2D g, Skin skin, int enemiesLeft, int lives, int score, int level) {
        int ox = Constants.PANEL_WIDTH;
        int w  = Constants.SIDEBAR_WIDTH;
        int h  = Constants.PANEL_HEIGHT;

        g.setColor(BG);
        g.fillRect(ox, 0, w, h);

        g.setFont(FONT);
        g.setColor(FG);

        int y = 20;
        g.drawString("ENEMY", ox + 20, y);
        y += 18;

        // Enemy icons — 2 columns
        int iconSize = 12;
        int cols = 2;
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

        y += ((enemiesLeft + 1) / cols + 1) * (iconSize + 4) + 10;

        g.setColor(FG);
        g.drawString("LIVES", ox + 20, y);
        y += 18;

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

        y = h - 80;
        g.setColor(FG);
        g.setFont(FONT);
        g.drawString("SCORE", ox + 10, y);
        y += 18;
        g.setFont(SMALL);
        g.drawString(String.format("%05d", score), ox + 10, y);
        y += 24;
        g.setFont(FONT);
        g.drawString(String.format("LEVEL %02d", level), ox + 10, y);
    }
}
