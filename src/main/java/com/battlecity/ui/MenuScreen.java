package com.battlecity.ui;

import com.battlecity.Constants;
import com.battlecity.core.InputHandler;
import com.battlecity.util.Fonts;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;

public class MenuScreen {
    private static final Color BG   = new Color(0x1A1A2E);
    private static final Color GOLD = new Color(0xF5A623);
    private static final Color WHITE = Color.WHITE;
    private static final Color DIM  = new Color(0x888888);

    private static final String[] ITEMS = {"1 ИГРОК", "СКИНЫ", "ВЫХОД"};

    private int selected = 0;
    private long blinkTimer = 0;
    private boolean cursorVisible = true;

    public static final int ACTION_NONE = 0;
    public static final int ACTION_PLAY = 1;
    public static final int ACTION_SKIN = 2;
    public static final int ACTION_EXIT = 3;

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
                           RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g.setColor(BG);
        g.fillRect(0, 0, W, H);

        // Title
        g.setFont(Fonts.bold(48));
        g.setColor(GOLD);
        String title = "BATTLE CITY";
        g.drawString(title, (W - g.getFontMetrics().stringWidth(title)) / 2, 160);

        // Subtitle
        g.setFont(Fonts.plain(14));
        g.setColor(DIM);
        String sub = "1990 NAMCO";
        g.drawString(sub, (W - g.getFontMetrics().stringWidth(sub)) / 2, 190);

        // Menu items
        g.setFont(Fonts.bold(22));
        int startY = 280;
        int lineH  = 44;

        for (int i = 0; i < ITEMS.length; i++) {
            g.setColor(i == selected ? WHITE : DIM);
            int iw = g.getFontMetrics().stringWidth(ITEMS[i]);
            g.drawString(ITEMS[i], (W - iw) / 2, startY + i * lineH);
        }

        // Cursor
        if (cursorVisible) {
            g.setColor(GOLD);
            int iw = g.getFontMetrics().stringWidth(ITEMS[selected]);
            g.drawString("►", (W - iw) / 2 - 30, startY + selected * lineH);
        }
    }
}
