package com.battlecity.skin;

import com.battlecity.entity.Direction;
import com.battlecity.entity.EnemyType;
import com.battlecity.util.SpriteGenerator;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SkinManager {
    private final Map<String, Skin> skins = new LinkedHashMap<>();
    private final List<String> skinOrder = List.of("classic", "steel", "neon");
    private String currentSkinId = "classic";

    public SkinManager() {
        loadAll();
    }

    private void loadAll() {
        // Palettes per skin: [body, dark]
        int[][] palettes = {
            {0xFFF5A623, 0xFFC47D0E},  // classic — yellow
            {0xFFA8A8A8, 0xFF505050},  // steel   — silver
            {0xFF00FFFF, 0xFF007F7F},  // neon    — cyan
        };
        String[] displayNames = {"CLASSIC", "STEEL", "NEON"};

        for (int i = 0; i < skinOrder.size(); i++) {
            String id = skinOrder.get(i);
            Skin skin = new Skin(id, displayNames[i]);
            Color bodyColor = new Color(palettes[i][0]);
            buildSkin(skin, id, bodyColor);
            skins.put(id, skin);
        }
    }

    private void buildSkin(Skin skin, String skinId, Color bodyColor) {
        skin.playerUp    = loadSkin(skinId, "player_up",    () -> SpriteGenerator.generatePlayerTank(Direction.UP,    bodyColor));
        skin.playerDown  = loadSkin(skinId, "player_down",  () -> SpriteGenerator.generatePlayerTank(Direction.DOWN,  bodyColor));
        skin.playerLeft  = loadSkin(skinId, "player_left",  () -> SpriteGenerator.generatePlayerTank(Direction.LEFT,  bodyColor));
        skin.playerRight = loadSkin(skinId, "player_right", () -> SpriteGenerator.generatePlayerTank(Direction.RIGHT, bodyColor));

        skin.enemySprites = new EnumMap<>(EnemyType.class);
        for (EnemyType type : EnemyType.values()) {
            String prefix = "enemy_" + type.name().toLowerCase();
            BufferedImage[] dirs = new BufferedImage[4];
            Direction[] dirArr = {Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT};
            String[] suffixes = {"up", "down", "left", "right"};
            for (int d = 0; d < 4; d++) {
                final Direction fd = dirArr[d];
                final EnemyType ft = type;
                dirs[d] = loadSkin(skinId, prefix + "_" + suffixes[d], () -> SpriteGenerator.generateEnemyTank(fd, ft));
            }
            skin.enemySprites.put(type, dirs);
        }

        // World tiles — from assets/tiles/ (shared, skin-independent)
        skin.tileBrick  = loadTile("tile_brick",  SpriteGenerator::generateBrickTile);
        skin.tileSteel  = loadTile("tile_steel",  SpriteGenerator::generateSteelTile);
        skin.tileWater  = loadTile("tile_water",  () -> SpriteGenerator.generateWaterTile(0));
        skin.tileWater2 = loadTile("tile_water2", () -> SpriteGenerator.generateWaterTile(1));
        skin.tileBush   = loadTile("tile_bush",   SpriteGenerator::generateBushTile);
        skin.tileIce    = loadTile("tile_ice",    SpriteGenerator::generateIceTile);
        skin.tileEmpty  = loadTile("tile_empty",  SpriteGenerator::generateEmptyTile);
        skin.baseAlive  = loadTile("base_alive",  () -> SpriteGenerator.generateEagle(true));
        skin.baseDead   = loadTile("base_dead",   () -> SpriteGenerator.generateEagle(false));

        // Explosions and bullets — from skin folder, fallback to generator
        skin.explosionFrames = new BufferedImage[4];
        for (int f = 0; f < 4; f++) {
            final int ff = f;
            skin.explosionFrames[f] = loadSkin(skinId, "explosion_" + (f + 1), () -> SpriteGenerator.generateExplosion(ff));
        }

        skin.bullet    = loadSkin(skinId, "bullet",   () -> SpriteGenerator.generateBullet(Direction.UP));
        skin.lifeIcon  = loadSkin(skinId, "ui_life",  SpriteGenerator::generateLifeIcon);
        skin.enemyIcon = loadSkin(skinId, "ui_enemy", SpriteGenerator::generateEnemyIcon);
    }

    // Load from global assets/tiles/ folder
    private BufferedImage loadTile(String name, java.util.function.Supplier<BufferedImage> fallback) {
        String path = "/assets/tiles/" + name + ".png";
        try (InputStream is = getClass().getResourceAsStream(path)) {
            if (is != null) return ImageIO.read(is);
        } catch (Exception ignored) {}
        return fallback.get();
    }

    // Load from skin-specific folder
    private BufferedImage loadSkin(String skinId, String name, java.util.function.Supplier<BufferedImage> fallback) {
        String path = "/assets/skins/" + skinId + "/" + name + ".png";
        try (InputStream is = getClass().getResourceAsStream(path)) {
            if (is != null) return ImageIO.read(is);
        } catch (Exception ignored) {}
        return fallback.get();
    }

    public Skin getCurrent() {
        return skins.get(currentSkinId);
    }

    public void setSkin(String id) {
        if (skins.containsKey(id)) currentSkinId = id;
    }

    public String nextSkin() {
        int idx = (skinOrder.indexOf(currentSkinId) + 1) % skinOrder.size();
        currentSkinId = skinOrder.get(idx);
        return currentSkinId;
    }

    public String prevSkin() {
        int idx = (skinOrder.indexOf(currentSkinId) - 1 + skinOrder.size()) % skinOrder.size();
        currentSkinId = skinOrder.get(idx);
        return currentSkinId;
    }

    public List<String> getSkinOrder() {
        return skinOrder;
    }
}
