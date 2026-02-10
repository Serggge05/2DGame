package ru.rsreu.lyikin;

public class DisappearingFunction extends GameObject {

    private String functionName;
    private int health = 100;

    public DisappearingFunction(int x, int y, String name) {
        this.x = x;
        this.y = y;
        this.width = 60;
        this.height = 30;
        this.functionName = name;
    }

    public String getFunctionName() { return functionName; }
    public int getHealth() { return health; }

    public void takeDamage(int damage) {
        health = Math.max(0, health - damage);
        if (health <= 0) {
            active = false;
        }
    }

    public void repair(int amount) {
        health = Math.min(100, health + amount);
    }


}
