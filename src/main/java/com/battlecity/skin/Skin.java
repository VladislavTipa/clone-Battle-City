package com.battlecity.skin;

import com.battlecity.entity.EnemyType;

import java.awt.image.BufferedImage;
import java.util.Map;

public class Skin {
    public final String id;
    public final String displayName;

    public BufferedImage playerUp, playerDown, playerLeft, playerRight;
    public Map<EnemyType, BufferedImage[]> enemySprites; // [0]=UP [1]=DOWN [2]=LEFT [3]=RIGHT
    public BufferedImage tileBrick, tileSteel;
    public BufferedImage tileWater, tileWater2;
    public BufferedImage tileBush, tileIce, tileEmpty;
    public BufferedImage baseAlive, baseDead;
    public BufferedImage[] explosionFrames;
    public BufferedImage bullet;
    public BufferedImage lifeIcon, enemyIcon;

    public Skin(String id, String displayName) {
        this.id = id;
        this.displayName = displayName;
    }
}
