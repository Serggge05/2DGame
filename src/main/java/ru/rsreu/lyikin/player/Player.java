package ru.rsreu.lyikin;

public class Player extends GameObject {

    private int lives = 3;

    public Player(int x, int y) {
        this.x = x;
        this.y = y;
        this.width = 40;
        this.height = 40;
    }

    public void move(int deltaX, int deltaY, int fieldWidth, int fieldHeight) {
        x = Math.max(0, Math.min(fieldWidth - width, x + deltaX));
        y = Math.max(0, Math.min(fieldHeight - height, y + deltaY));
    }

    public void takeDamage() {
        if (lives > 0) {
            lives--;
        }
    }

    public void addLife() {
        lives++;
    }

    public int getLives() { return lives; }
}
