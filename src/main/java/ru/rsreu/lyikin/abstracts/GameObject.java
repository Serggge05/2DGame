package ru.rsreu.lyikin;

import java.awt.*;

public abstract class GameObject {

    int x;
    int y;
    int width;
    int height;
    protected boolean active = true;

    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    public boolean isActive() { return active; }
    public int getX() { return x; }
    public int getY() { return y; }
}
