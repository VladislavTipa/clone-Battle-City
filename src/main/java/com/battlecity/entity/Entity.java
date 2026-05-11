package com.battlecity.entity;

import java.awt.Graphics2D;
import java.awt.Rectangle;

public abstract class Entity {
    public float x, y;
    public int width, height;
    public boolean alive = true;

    public abstract void update();
    public abstract void render(Graphics2D g, int scale);

    public Rectangle getBounds() {
        return new Rectangle((int) x, (int) y, width, height);
    }
}
