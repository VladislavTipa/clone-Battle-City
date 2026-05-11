package com.battlecity.ui;

import com.battlecity.Constants;
import com.battlecity.core.InputHandler;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;

public class MenuScreen {
    private static final Color BG    = new Color(0x1A1A2E);
    private static final Color GOLD  = new Color(0xF5A623);
    private static final Color WHITE = Color.WHITE;
    private static final Color DIM   = new Color(0x888888);

    private static final String[] ITEMS = {"1 PLAYER", "SELECT SKIN", "EXIT"};

    private int selected = 0;
    private long blinkTimer = 0;
    private boolean cursorVisible = true;

    // Return values
    public static final int ACTION_NONE      = 0;
    public static final int ACTION_PLAY      = 1;
    public static final int ACTION_SKIN      = 2;
    public static final int ACTION_EXIT      = 3;

    public int update(InputHandler input) {
        blinkTimer += 16;
        if (blinkTimer >= 500) {
            blinkTimer = 0;
            cursorVisible = !cursorVisible;
        }

        if (input.isJustPressed(KeyEvent.VK_UP)) {
            selected = (selected - 1 + ITEMS.length) % ITEMS.length;
            cursorVisible = true; blinkTimer = 0;
        }
        if (input.isJustPressed(KeyEvent.VK_DOWN)) {
            selected = (selected + 1) % ITEMS.length;
            cursorVisible = true; blinkTimer = 0;
        }
        if (input.isJustPressed(KeyEvent.VK_ENTER)) {
            return switch (selected) {
                case 0 -> ACTION_PLAY;
                case 1 -> ACTION_SKIN;
                case 2 -> ACTION_EXIT;
                default -> ACTION_NONE;
            };
        }
        return ACTION_NONE;
    }

    public void render(Graphics2D g) {
        int W = Constants.WINDOW_WIDTH;
        int H = Constants.WINDOW_HEIGHT;

        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                           RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);

        g.setColor(BG);
        g.fillRect(0, 0, W, H);

        // Title
        Font titleFont = new Font("Monospaced", Font.BOLD, 48);
        g.setFont(titleFont);
        g.setColor(GOLD);
        String title = "BATTLE CITY";
        int tw = g.getFontMetrics().stringWidth(title);
        g.drawString(title, (W - tw) / 2, 160);

        // Subtitle
        Font subFont = new Font("Monospaced", Font.PLAIN, 14);
        g.setFont(subFont);
        g.setColor(DIM);
        String sub = "1990 NAMCO";
        int sw = g.getFontMetrics().stringWidth(sub);
        g.drawString(sub, (W - sw) / 2, 190);

        // Menu items
        Font menuFont = new Font("Monospaced", Font.BOLD, 20);
        g.setFont(menuFont);
        int startY = 280;
        int lineH = 40;

        for (int i = 0; i < ITEMS.length; i++) {
            g.setColor(i == selected ? WHITE : DIM);
            int iw = g.getFontMetrics().stringWidth(ITEMS[i]);
            g.drawString(ITEMS[i], (W - iw) / 2, startY + i * lineH);
        }

        // Cursor
        if (cursorVisible) {
            g.setColor(GOLD);
            int iw = g.getFontMetrics().stringWidth(ITEMS[selected]);
            int cx = (W - iw) / 2 - 30;
            int cy = startY + selected * lineH;
            g.drawString("►", cx, cy);
        }
    }
}
