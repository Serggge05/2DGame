package ru.rsreu.lyikin;

import java.util.List;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;

public class Model {

    private boolean gameRunning = false;
    private boolean gamePaused = false;
    private boolean levelCompleted = false;

    private Player player;
    private List<DisappearingFunction> functions = new CopyOnWriteArrayList<>();
    private List<Enemy> enemies = new CopyOnWriteArrayList<>();
    private List<ReadyLibrary> bonuses = new CopyOnWriteArrayList<>();

    private long levelStartTime;
    private static final long LEVEL_TIME_LIMIT = 120000; // время уровня - 2 минуты


    public Model() {
        initializeGame();
    }

    private void initializeGame() {
        player = new Player(400, 300);
        createFunctions();
    }

    private void createFunctions() {
        functions.clear();

        functions.add(new DisappearingFunction(100, 100, "main()"));
        functions.add(new DisappearingFunction(600, 100, "calculate()"));
        functions.add(new DisappearingFunction(200, 200, "validate()"));
        functions.add(new DisappearingFunction(500, 200, "process()"));
        functions.add(new DisappearingFunction(300, 300, "initialize()"));
    }

    public void startGame() {
            gameRunning = true;
            gamePaused = false;
            levelStartTime = System.currentTimeMillis();

    }

    private void gameLoop() {
        while (gameRunning) {
            updateGameState();
            checkCollisions();
            checkWinCondition();
        }
    }

    private void enemySpawner() {
        if (enemies.size() < 5) {
            spawnRandomEnemy();
        }
    }

    private void readyLibrarySpawner() {
        if (bonuses.size() < 3) {
            spawnRandomReadyLibrary();
        }
    }

    private void spawnRandomEnemy() {
        Random rand = new Random();
        int x = rand.nextInt(700) + 50;
        int y = rand.nextInt(500) + 50;

        Enemy enemy;
        double type = Math.random();
        if (type < 0.4) {
            enemy = new SyntaxErrorEnemy(x, y);
        } else {
            enemy = new RuntimeErrorEnemy(x, y);
        }

        enemies.add(enemy);
    }

    private void spawnRandomReadyLibrary() {
        Random rand = new Random();
        int x = rand.nextInt(700) + 50;
        int y = rand.nextInt(500) + 50;


        bonuses.add(new ReadyLibrary(x, y));
    }

    private void updateGameState() {

        for (Enemy enemy : enemies) {
            enemy.move();
            enemy.attack();
        }

        // Проверка времени уровня
        if (System.currentTimeMillis() - levelStartTime > LEVEL_TIME_LIMIT) {
            gameRunning = false;
        }
    }

    private void checkCollisions() {
        // Проверка столкновений игрока с врагами
        for (Enemy enemy : enemies) {
            if (enemy.getBounds().intersects(player.getBounds())) {
                player.takeDamage();
            }
        }

        // Проверка столкновений игрока с бонусами
        for (ReadyLibrary bonus : bonuses) {
            if (bonus.getBounds().intersects(player.getBounds())) {
                player.addLife();
            }
        }
    }

    private void checkWinCondition() {
        long activeFunctions = functions.stream().filter(DisappearingFunction::isActive).count();
        long criticalFunctions = functions.stream()
                .filter(DisappearingFunction::isActive)
                .count();

        if (criticalFunctions >= 2 && activeFunctions >= 3) {
            levelCompleted = true;
            gameRunning = false;
        }

        if (player.getLives() <= 0) {
            gameRunning = false;
        }
    }

    public void movePlayer(int deltaX, int deltaY) {
        if (!gamePaused && gameRunning) {
            player.move(deltaX, deltaY, 800, 600);
        }
    }

    public void repairFunction() {
        if (!gamePaused && gameRunning) {
            for (DisappearingFunction function : functions) {
                if (function.isActive() &&
                        function.getBounds().intersects(player.getBounds())) {
                    function.repair(20);
                    break;
                }
            }
        }
    }

    public void pauseGame() {
        gamePaused = !gamePaused;
    }

    public void stopGame() {
        gameRunning = false;
        gamePaused = false;
    }

    public boolean isGameOver() {
        return !gameRunning && !levelCompleted && player.getLives() <= 0;
    }

    public boolean isVictory() {
        return !gameRunning && levelCompleted;
    }

}

