package ru.rsreu.lyikin;

import java.awt.*;

public interface Enemy {
    void move();
    void attack();
    Rectangle getBounds();
    void setTarget(Player player);
}
