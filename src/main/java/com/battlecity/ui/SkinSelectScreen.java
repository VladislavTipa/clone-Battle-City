package com.battlecity.ui;

import com.battlecity.Constants;
import com.battlecity.core.InputHandler;
import com.battlecity.skin.Skin;
import com.battlecity.skin.SkinManager;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;

public class SkinSelectScreen {
    private static final Color BG   = new Color(0x1A1A2E);
    private static final Color GOLD = new Color(0xF5A623);
    private static final Color WHITE = Color.WHITE;
    private static final Color DIM  = new Color(0x888888);

    public static final int ACTION_NONE  = 0;
    public static final int ACTION_START = 1;
    public static final int ACTION_BACK  = 2;

    private final SkinManager skinManager;

    public SkinSelectScreen(SkinManager skinManager) {
        this.skinManager = skinManager;
    }

    public int update(InputHandler input) {
        if (input.isJustPressed(KeyEvent.VK_LEFT))  skinManager.prevSkin();
        if (input.isJustPressed(KeyEvent.VK_RIGHT)) skinManager.nextSkin();
        if (input.isJustPressed(KeyEvent.VK_ENTER)) return ACTION_START;
        if (input.isJustPressed(KeyEvent.VK_ESCAPE)) return ACTION_BACK;
        return ACTION_NONE;
    }

    public void render(Graphics2D g) {
        int W = Constants.WINDOW_WIDTH;
        int H = Constants.WINDOW_HEIGHT;

        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                           RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                           RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        g.setColor(BG);
        g.fillRect(0, 0, W, H);

        Font titleFont = new Font("Monospaced", Font.BOLD, 28);
        g.setFont(titleFont);
        g.setColor(GOLD);
        String title = "SELECT SKIN";
        int tw = g.getFontMetrics().stringWidth(title);
        g.drawString(title, (W - tw) / 2, 100);

        // Tank preview 96x96
        Skin skin = skinManager.getCurrent();
        if (skin != null && skin.playerUp != null) {
            BufferedImage preview = skin.playerUp;
            int pw = 96, ph = 96;
            g.drawImage(preview, (W - pw) / 2, 150, pw, ph, null);
        }

        // Skin name
        Font nameFont = new Font("Monospaced", Font.BOLD, 22);
        g.setFont(nameFont);
        g.setColor(WHITE);
        String name = skin != null ? skin.displayName : "???";
        int nw = g.getFontMetrics().stringWidth(name);
        g.drawString(name, (W - nw) / 2, 280);

        // Arrows
        g.setColor(DIM);
        g.drawString("◄", (W - nw) / 2 - 40, 280);
        g.drawString("►", (W - nw) / 2 + nw + 14, 280);

        // Instructions
        Font infoFont = new Font("Monospaced", Font.PLAIN, 14);
        g.setFont(infoFont);
        g.setColor(DIM);
        String info1 = "← → to change skin";
        String info2 = "ENTER to start   ESC to go back";
        int i1w = g.getFontMetrics().stringWidth(info1);
        int i2w = g.getFontMetrics().stringWidth(info2);
        g.drawString(info1, (W - i1w) / 2, 340);
        g.drawString(info2, (W - i2w) / 2, 360);
    }
}
