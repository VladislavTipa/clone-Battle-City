package com.battlecity;

import com.battlecity.ai.EnemyAI;
import com.battlecity.core.GameState;
import com.battlecity.core.InputHandler;
import com.battlecity.entity.*;
import com.battlecity.map.Level;
import com.battlecity.map.LevelLoader;
import com.battlecity.skin.Skin;
import com.battlecity.skin.SkinManager;
import com.battlecity.skin.SkinRenderer;
import com.battlecity.ui.HUD;
import com.battlecity.ui.MenuScreen;
import com.battlecity.ui.SkinSelectScreen;
import com.battlecity.util.Fonts;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class Game extends JPanel {

    private GameState state = GameState.MENU;
    private final InputHandler input = new InputHandler();
    private final SkinManager skinManager = new SkinManager();
    private final SkinRenderer skinRenderer = new SkinRenderer();
    private final HUD hud = new HUD();
    private final MenuScreen menu = new MenuScreen();
    private final SkinSelectScreen skinSelect = new SkinSelectScreen(skinManager);

    // Off-screen buffer — game loop writes here, EDT blits it
    private BufferedImage backBuffer;

    // Game world
    private Level level;
    private PlayerTank player;
    private final List<EnemyTank> enemies  = new ArrayList<>();
    private final List<EnemyAI>   enemyAIs = new ArrayList<>();
    private final List<Bullet>    bullets  = new ArrayList<>();
    private final List<Explosion> explosions = new ArrayList<>();

    private int   currentLevelNumber = 1;
    private int   cycleCount         = 0;
    private int   enemiesLeft;
    private float enemySpeedMult     = 1f;
    private float shootCooldownMult  = 1f;

    private static final int[] SPAWN_COLS = {1, 6, 11};
    private static final long SPAWN_INTERVAL_MS = 3000; // 3 seconds between spawns
    private long spawnTimer = 0;
    private final Random rng = new Random();

    private long overlayTimer = 0;
    private static final long OVERLAY_DURATION = 2500;

    private long lastUpdateMs = System.currentTimeMillis();

    public Game() {
        setPreferredSize(new Dimension(Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT));
        setDoubleBuffered(false); // we manage our own back buffer
        backBuffer = new BufferedImage(
            Constants.WINDOW_WIDTH, Constants.WINDOW_HEIGHT, BufferedImage.TYPE_INT_RGB);
    }

    // ── update (called from GameLoop thread) ─────────────────────────────────

    public void update() {
        input.update();
        long now = System.currentTimeMillis();
        long deltaMs = Math.min(now - lastUpdateMs, 100); // clamp spike
        lastUpdateMs = now;

        switch (state) {
            case MENU        -> updateMenu();
            case SKIN_SELECT -> updateSkinSelect();
            case PLAYING     -> updatePlaying(deltaMs);
            case PAUSED      -> updatePaused();
            case LEVEL_COMPLETE, GAME_OVER -> updateOverlay();
        }

        // Render into back buffer after every update
        renderToBuffer();
    }

    // ── render (Swing EDT) ───────────────────────────────────────────────────

    @Override
    protected void paintComponent(Graphics g) {
        g.drawImage(backBuffer, 0, 0, null);
    }

    private void renderToBuffer() {
        Graphics2D g = backBuffer.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                           RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.setRenderingHint(RenderingHints.KEY_RENDERING,
                           RenderingHints.VALUE_RENDER_SPEED);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                           RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);

        switch (state) {
            case MENU        -> menu.render(g);
            case SKIN_SELECT -> skinSelect.render(g);
            case PLAYING     -> renderPlaying(g);
            case PAUSED      -> { renderPlaying(g); renderPauseOverlay(g); }
            case LEVEL_COMPLETE -> { renderPlaying(g); renderOverlay(g, "УРОВЕНЬ ПРОЙДЕН!", new Color(0xF5A623)); }
            case GAME_OVER   -> { renderPlaying(g); renderOverlay(g, "ИГРА ОКОНЧЕНА", Color.RED); }
        }
        g.dispose();
    }

    // ── state updates ────────────────────────────────────────────────────────

    private void updateMenu() {
        int action = menu.update(input);
        if (action == MenuScreen.ACTION_PLAY) switchState(GameState.PLAYING);
        else if (action == MenuScreen.ACTION_SKIN) switchState(GameState.SKIN_SELECT);
        else if (action == MenuScreen.ACTION_EXIT) System.exit(0);
    }

    private void updateSkinSelect() {
        int action = skinSelect.update(input);
        if (action == SkinSelectScreen.ACTION_START) switchState(GameState.PLAYING);
        else if (action == SkinSelectScreen.ACTION_BACK) switchState(GameState.MENU);
    }

    private int pauseSelected = 0; // 0=Resume, 1=Menu

    private void updatePaused() {
        if (input.isJustPressed(KeyEvent.VK_UP) || input.isJustPressed(KeyEvent.VK_W)) {
            pauseSelected = 0;
        }
        if (input.isJustPressed(KeyEvent.VK_DOWN) || input.isJustPressed(KeyEvent.VK_S)) {
            pauseSelected = 1;
        }
        if (input.isJustPressed(KeyEvent.VK_ESCAPE) || input.isJustPressed(KeyEvent.VK_P)) {
            state = GameState.PLAYING;
            pauseSelected = 0;
        }
        if (input.isJustPressed(KeyEvent.VK_ENTER)) {
            if (pauseSelected == 0) {
                state = GameState.PLAYING;
                pauseSelected = 0;
            } else {
                switchState(GameState.MENU);
            }
        }
    }

    private void updateOverlay() {
        overlayTimer += 16;
        if (overlayTimer >= OVERLAY_DURATION) {
            if (state == GameState.LEVEL_COMPLETE) nextLevel();
            else switchState(GameState.MENU);
        }
    }

    private void updatePlaying(long deltaMs) {
        if (input.isJustPressed(KeyEvent.VK_ESCAPE) || input.isJustPressed(KeyEvent.VK_P)) {
            state = GameState.PAUSED;
            return;
        }

        player.update(input, level);

        if (player.tryShoot(input)) {
            Bullet b = player.shoot();
            if (b != null) bullets.add(b);
        }

        List<Tank> allTanks = new ArrayList<>();
        allTanks.add(player);
        allTanks.addAll(enemies);

        for (int i = 0; i < enemies.size(); i++) {
            EnemyTank enemy = enemies.get(i);
            if (!enemy.alive) continue;
            Bullet b = enemyAIs.get(i).update(enemy, level, player, deltaMs);
            if (b != null) bullets.add(b);
        }

        for (Bullet b : new ArrayList<>(bullets)) {
            b.update(level, allTanks);
        }

        // bullet-bullet cancel
        for (int i = 0; i < bullets.size(); i++) {
            for (int j = i + 1; j < bullets.size(); j++) {
                Bullet a = bullets.get(i), bb = bullets.get(j);
                if (a.alive && bb.alive && a.getBounds().intersects(bb.getBounds())) {
                    a.alive = false; bb.alive = false;
                }
            }
        }
        bullets.removeIf(b -> !b.alive);

        // dead enemies → score + explosion
        Iterator<EnemyTank> ei = enemies.iterator();
        int idx = 0;
        while (ei.hasNext()) {
            EnemyTank e = ei.next();
            if (!e.alive) {
                player.score += e.type.getScore();
                explosions.add(new Explosion((int)(e.x + e.width/2f), (int)(e.y + e.height/2f)));
                ei.remove();
                enemyAIs.remove(idx);
            } else idx++;
        }

        // player death
        if (!player.alive && !player.isInvincible()) {
            explosions.add(new Explosion((int)(player.x + player.width/2f), (int)(player.y + player.height/2f)));
            player.die();
            if (player.lives > 0) player.respawn();
            else { triggerGameOver(); return; }
        }

        // spawn one enemy at a time, every SPAWN_INTERVAL_MS
        spawnTimer += deltaMs;
        if (enemies.isEmpty() && enemiesLeft > 0 && spawnTimer >= SPAWN_INTERVAL_MS) {
            spawnEnemy();
            spawnTimer = 0;
        }

        // explosions
        explosions.removeIf(ex -> { ex.update(deltaMs); return ex.finished; });

        level.update(deltaMs);

        if (enemiesLeft == 0 && enemies.isEmpty()) { player.score += 500; triggerLevelComplete(); }
        if (level.isBaseDestroyed()) triggerGameOver();
    }

    private void spawnEnemy() {
        // Shuffle spawn columns so we don't always favour the same one
        int[] cols = SPAWN_COLS.clone();
        for (int i = cols.length - 1; i > 0; i--) {
            int j = rng.nextInt(i + 1);
            int tmp = cols[i]; cols[i] = cols[j]; cols[j] = tmp;
        }

        int spawnCol = -1;
        outer:
        for (int col : cols) {
            for (EnemyTank e : enemies)
                if (Math.abs(e.x - col * Constants.TILE_SIZE) < Constants.TILE_SIZE * 2)
                    continue outer;
            spawnCol = col;
            break;
        }
        if (spawnCol == -1) return; // all columns blocked — retry next tick

        EnemyType[] pool = switch (currentLevelNumber) {
            case 1  -> new EnemyType[]{EnemyType.BASIC, EnemyType.BASIC, EnemyType.FAST};
            case 2  -> new EnemyType[]{EnemyType.BASIC, EnemyType.FAST, EnemyType.FAST};
            default -> new EnemyType[]{EnemyType.BASIC, EnemyType.FAST, EnemyType.ARMORED};
        };
        EnemyType type = pool[rng.nextInt(pool.length)];

        EnemyTank enemy = new EnemyTank(type, spawnCol, 1);
        enemy.speed *= enemySpeedMult;
        enemy.shootCooldown = (long)(enemy.shootCooldown * shootCooldownMult);
        enemies.add(enemy);
        enemyAIs.add(new EnemyAI());
        enemiesLeft--;
    }

    private void triggerLevelComplete() { state = GameState.LEVEL_COMPLETE; overlayTimer = 0; }
    private void triggerGameOver()      { state = GameState.GAME_OVER;      overlayTimer = 0; }

    private void nextLevel() {
        currentLevelNumber++;
        if (currentLevelNumber > 3) {
            currentLevelNumber = 1;
            cycleCount++;
            enemySpeedMult    = Math.min(3f, 1f + cycleCount * 0.2f);
            shootCooldownMult = Math.max(0.4f, 1f - cycleCount * 0.2f);
        }
        initLevel();
    }

    private void initLevel() {
        level = LevelLoader.load(currentLevelNumber);
        player.respawn();
        enemies.clear(); enemyAIs.clear(); bullets.clear(); explosions.clear();
        enemiesLeft = Constants.TOTAL_ENEMIES;
        spawnTimer = SPAWN_INTERVAL_MS; // first enemy spawns immediately
        state = GameState.PLAYING;
    }

    public void switchState(GameState newState) {
        if (newState == GameState.PLAYING &&
            state != GameState.PAUSED && state != GameState.LEVEL_COMPLETE) {
            currentLevelNumber = 1; cycleCount = 0;
            enemySpeedMult = 1f; shootCooldownMult = 1f;
            player = new PlayerTank();
            initLevel();
            return;
        }
        state = newState;
    }

    // ── render helpers ───────────────────────────────────────────────────────

    private void renderPlaying(Graphics2D g) {
        if (level == null || player == null) return;
        Skin skin = skinManager.getCurrent();
        int scale = Constants.SCALE;

        g.setColor(new Color(0x1A1A2E));
        g.fillRect(0, 0, Constants.PANEL_WIDTH, Constants.PANEL_HEIGHT);

        skinRenderer.renderLevel(g, level, skin, scale);
        for (Bullet b    : bullets)    b.render(g, scale, skin);
        for (EnemyTank e : enemies)    e.render(g, scale, skin);
        player.render(g, scale, skin);
        for (Explosion ex : explosions) ex.render(g, skin, scale);
        skinRenderer.renderBushLayer(g, level, skin, scale);

        hud.render(g, skin, enemiesLeft + enemies.size(), player.lives, player.score, currentLevelNumber);
    }

    private void renderPauseOverlay(Graphics2D g) {
        int W = Constants.PANEL_WIDTH;
        int H = Constants.PANEL_HEIGHT;

        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                           RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g.setColor(new Color(0, 0, 0, 160));
        g.fillRect(0, 0, W, H);

        g.setFont(Fonts.bold(36));
        g.setColor(Color.WHITE);
        String title = "ПАУЗА";
        g.drawString(title, (W - g.getFontMetrics().stringWidth(title)) / 2, H / 2 - 40);

        String[] items = {"ПРОДОЛЖИТЬ", "ГЛАВНОЕ МЕНЮ"};
        g.setFont(Fonts.bold(18));
        int startY = H / 2 + 10;
        int lineH  = 36;

        for (int i = 0; i < items.length; i++) {
            g.setColor(i == pauseSelected ? Color.WHITE : new Color(0x888888));
            int iw = g.getFontMetrics().stringWidth(items[i]);
            g.drawString(items[i], (W - iw) / 2, startY + i * lineH);
        }

        g.setColor(new Color(0xF5A623));
        int iw = g.getFontMetrics().stringWidth(items[pauseSelected]);
        g.drawString("►", (W - iw) / 2 - 24, startY + pauseSelected * lineH);

        g.setFont(Fonts.plain(12));
        g.setColor(new Color(0x555555));
        String hint = "↑↓ выбор   ENTER подтвердить   ESC продолжить";
        g.drawString(hint, (W - g.getFontMetrics().stringWidth(hint)) / 2, H / 2 + 100);
    }

    private void renderOverlay(Graphics2D g, String text, Color color) {
        int W = Constants.PANEL_WIDTH, H = Constants.PANEL_HEIGHT;

        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                           RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        float alpha = Math.min(0.7f, overlayTimer / 500f);
        g.setColor(new Color(0, 0, 0, (int)(alpha * 200)));
        g.fillRect(0, 0, W, H);

        float progress = Math.min(1f, overlayTimer / 600f);
        int textY = (int)(H / 2f - 60 + (1f - progress) * 80);

        g.setFont(Fonts.bold(38));
        int tw = g.getFontMetrics().stringWidth(text);
        g.setColor(Color.BLACK);
        g.drawString(text, (W - tw) / 2 + 3, textY + 3);
        g.setColor(color);
        g.drawString(text, (W - tw) / 2, textY);

        if (state == GameState.LEVEL_COMPLETE) {
            g.setFont(Fonts.bold(20));
            g.setColor(Color.WHITE);
            String sc = "СЧЁТ: " + player.score;
            g.drawString(sc, (W - g.getFontMetrics().stringWidth(sc)) / 2, textY + 50);
        }
        if (state == GameState.GAME_OVER) {
            g.setFont(Fonts.plain(16));
            g.setColor(new Color(0xAAAAAA));
            String hint = "Возврат в меню...";
            g.drawString(hint, (W - g.getFontMetrics().stringWidth(hint)) / 2, textY + 60);
        }
    }
}
