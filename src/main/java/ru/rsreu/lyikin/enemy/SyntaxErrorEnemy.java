package ru.rsreu.lyikin;

public class SyntaxErrorEnemy extends GameObject implements Enemy{

    private int speed = 2;
    private Player target;

    public SyntaxErrorEnemy(int x, int y) {
        this.x = x;
        this.y = y;
        this.width = 35;
        this.height = 35;
    }

    @Override
    public void move() {
        int dx = Integer.compare(target.getX() - x, 0);
        int dy = Integer.compare(target.getY() - y, 0);
        x += dx * speed;
        y += dy * speed;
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
