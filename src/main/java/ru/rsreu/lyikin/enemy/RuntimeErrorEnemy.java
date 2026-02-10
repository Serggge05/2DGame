package ru.rsreu.lyikin;

public class RuntimeErrorEnemy extends GameObject implements Enemy {

    private Player target;
    private int speed = 4;

    public RuntimeErrorEnemy(int x, int y) {
        this.x = x;
        this.y = y;
        this.width = 25;
        this.height = 25;
    }

    @Override
    public void move() {
        x += Integer.compare(target.getX() - x, 0) * speed;
        y += Integer.compare(target.getY() - y, 0) * speed;
    }

    @Override
    public void attack() {
        if (getBounds().intersects(target.getBounds())) {
            target.takeDamage();
        }
    }

    @Override
    public void setTarget(Player player) {
        target = player;
    }

}
