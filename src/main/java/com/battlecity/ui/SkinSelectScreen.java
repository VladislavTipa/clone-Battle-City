package com.battlecity.ui;

import com.battlecity.Constants;
import com.battlecity.core.InputHandler;
import com.battlecity.skin.Skin;
import com.battlecity.skin.SkinManager;
import com.battlecity.util.Fonts;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;

public class SkinSelectScreen {
    private static final Color BG    = new Color(0x1A1A2E);
    private static final Color GOLD  = new Color(0xF5A623);
    private static final Color WHITE = Color.WHITE;
    private static final Color DIM   = new Color(0x888888);

    public static final int ACTION_NONE  = 0;
    public static final int ACTION_START = 1;
    public static final int ACTION_BACK  = 2;

    private final SkinManager skinManager;

    public SkinSelectScreen(SkinManager skinManager) {
        this.skinManager = skinManager;
    }

    public int update(InputHandler input) {
        if (input.isJustPressed(KeyEvent.VK_LEFT))   skinManager.prevSkin();
        if (input.isJustPressed(KeyEvent.VK_RIGHT))  skinManager.nextSkin();
        if (input.isJustPressed(KeyEvent.VK_ENTER))  return ACTION_START;
        if (input.isJustPressed(KeyEvent.VK_ESCAPE)) return ACTION_BACK;
        return ACTION_NONE;
    }

    public void render(Graphics2D g) {
        int W = Constants.WINDOW_WIDTH;
        int H = Constants.WINDOW_HEIGHT;

        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                           RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                           RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        g.setColor(BG);
        g.fillRect(0, 0, W, H);

        // Title
        g.setFont(Fonts.bold(28));
        g.setColor(GOLD);
        String title = "ВЫБОР СКИНА";
        g.drawString(title, (W - g.getFontMetrics().stringWidth(title)) / 2, 100);

        // Tank preview 96×96
        Skin skin = skinManager.getCurrent();
        if (skin != null && skin.playerUp != null) {
            BufferedImage preview = skin.playerUp;
            int pw = 96, ph = 96;
            g.drawImage(preview, (W - pw) / 2, 150, pw, ph, null);
        }

        // Skin name
        g.setFont(Fonts.bold(22));
        g.setColor(WHITE);
        String name = skin != null ? skin.displayName : "???";
        int nw = g.getFontMetrics().stringWidth(name);
        g.drawString(name, (W - nw) / 2, 280);

        // Arrows
        g.setColor(GOLD);
        g.drawString("◄", (W - nw) / 2 - 40, 280);
        g.drawString("►", (W - nw) / 2 + nw + 14, 280);

        // Instructions
        g.setFont(Fonts.plain(14));
        g.setColor(DIM);
        String info1 = "← → смена скина";
        String info2 = "ENTER — начать   ESC — назад";
        g.drawString(info1, (W - g.getFontMetrics().stringWidth(info1)) / 2, 340);
        g.drawString(info2, (W - g.getFontMetrics().stringWidth(info2)) / 2, 362);
    }
}
