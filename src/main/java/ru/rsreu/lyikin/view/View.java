package ru.rsreu.lyikin.view;

import ru.rsreu.lyikin.bonus.ReadyLibrary;
import ru.rsreu.lyikin.controller.Controller;
import ru.rsreu.lyikin.disappfunctions.DisappearingFunction;
import ru.rsreu.lyikin.interfaces.Enemy;
import ru.rsreu.lyikin.interfaces.GameStateListener;
import ru.rsreu.lyikin.player.Player;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.HashSet;
import java.util.Set;

public class GameView extends JPanel implements GameStateListener, KeyListener {
    private Controller controller;
    private Set<Integer> pressedKeys = new HashSet<>();
    private Timer gameLoop;

    private static final int WIDTH = 1000;
    private static final int HEIGHT = 750;
    private static final int CELL_SIZE = 40;

    private java.util.List<Rectangle> walls;

    public GameView(Controller controller) {
        this.controller = controller;
        this.controller.getModel().addListener(this);

        initializeUI();
        setupWalls();
        setupInputHandling();
    }

    public void showView(){
        JFrame frame = new JFrame("Защити программный код");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(this);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        frame.setResizable(false);
    }

    private void initializeUI() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);
    }

    /**
     * Обработчик событий нажатия клавиш
     */
    private void setupInputHandling() {
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                pressedKeys.add(e.getKeyCode());
                controller.handleKeyPress(e.getKeyCode());
            }

            @Override
            public void keyReleased(KeyEvent e) {
                pressedKeys.remove(e.getKeyCode());
            }
        });

        // Таймер для непрерывного движения
        Timer movementTimer = new Timer(50, e -> {
            //controller.handleKeyPress(e.getModifiers());
        });
        movementTimer.start();
    }

    /**
     * Прорисовка игрового поля
     */
    private void drawGameField(Graphics2D g2d) {
        drawBackground(g2d);
        drawGrid(g2d);
        drawWalls(g2d);
        drawCoordinateSystem(g2d);
    }

    /**
     * Прорисовка фона
     */
    private void drawBackground(Graphics2D g2d) {
        // Градиентный фон
        GradientPaint gradient = new GradientPaint(0, 0, new Color(10, 10, 40),
                WIDTH, HEIGHT, new Color(5, 5, 25));
        g2d.setPaint(gradient);
        g2d.fillRect(0, 0, WIDTH, HEIGHT);

        // узор на фоне
        g2d.setColor(new Color(30, 30, 60, 30));
        for (int x = 0; x < WIDTH; x += 8) {
            for (int y = 0; y < HEIGHT; y += 8) {
                if ((x + y) % 16 == 0) {
                    g2d.fillRect(x, y, 2, 2);
                }
            }
        }
    }

    /**
     * Сетка игрового поля
     */
    private void drawGrid(Graphics2D g2d) {
        g2d.setColor(new Color(80, 80, 120, 40));

        // Основные линии сетки
        Stroke originalStroke = g2d.getStroke();
        g2d.setStroke(new BasicStroke(1));

        // Вертикальные линии
        for (int x = CELL_SIZE; x < WIDTH; x += CELL_SIZE) {
            g2d.drawLine(x, 0, x, HEIGHT);
        }

        // Горизонтальные линии
        for (int y = CELL_SIZE; y < HEIGHT; y += CELL_SIZE) {
            g2d.drawLine(0, y, WIDTH, y);
        }

        // Жирные линии каждые 5 клеток
        g2d.setColor(new Color(120, 120, 180, 60));
        g2d.setStroke(new BasicStroke(2));

        for (int x = CELL_SIZE * 5; x < WIDTH; x += CELL_SIZE * 5) {
            g2d.drawLine(x, 0, x, HEIGHT);
        }

        for (int y = CELL_SIZE * 5; y < HEIGHT; y += CELL_SIZE * 5) {
            g2d.drawLine(0, y, WIDTH, y);
        }

        g2d.setStroke(originalStroke);
    }

    /**
     * Установка стен
     */
    private void setupWalls(){
        walls = controller.getModel().getWalls();
    }

    /**
     * Стены
     */
    private void drawWalls(Graphics2D g2d) {
        for (Rectangle wall : walls) {
            drawWallSegment(g2d, wall);
        }
    }

    /**
     * Отрисовка сегмента стены с текстурой
     */
    private void drawWallSegment(Graphics2D g2d, Rectangle wall) {
        // Основной цвет стены
        GradientPaint wallGradient = new GradientPaint(
                wall.x, wall.y, new Color(80, 80, 100),
                wall.x + wall.width, wall.y + wall.height, new Color(50, 50, 70)
        );
        g2d.setPaint(wallGradient);
        g2d.fillRect(wall.x, wall.y, wall.width, wall.height);

        // Текстура панелей
        g2d.setColor(new Color(120, 120, 140, 50));
        for (int x = wall.x; x < wall.x + wall.width; x += 15) {
            g2d.drawLine(x, wall.y, x, wall.y + wall.height);
        }
        for (int y = wall.y; y < wall.y + wall.height; y += 15) {
            g2d.drawLine(wall.x, y, wall.x + wall.width, y);
        }

        // Бордюр
        g2d.setColor(new Color(200, 200, 220));
        g2d.drawRect(wall.x, wall.y, wall.width, wall.height);

        // Внутренняя тень
        g2d.setColor(new Color(0, 0, 0, 30));
        g2d.drawRect(wall.x + 1, wall.y + 1, wall.width - 2, wall.height - 2);
    }

    /**
     * Система координат и разметка
     */
    private void drawCoordinateSystem(Graphics2D g2d) {
        g2d.setColor(new Color(200, 200, 200, 80));
        g2d.setFont(new Font("Monospaced", Font.PLAIN, 10));

        // Координаты по X
        for (int x = CELL_SIZE; x < WIDTH; x += CELL_SIZE * 2) {
            g2d.drawString(String.valueOf(x/CELL_SIZE), x, 15);
        }

        // Координаты по Y
        for (int y = CELL_SIZE; y < HEIGHT; y += CELL_SIZE * 2) {
            g2d.drawString(String.valueOf(y/CELL_SIZE), 5, y);
        }
    }

    private void render(Graphics2D g) {
        // Рисуем игровое поле
        drawGameField(g);

        drawPlayer(g);
        drawFunctions(g);
        drawEnemies(g);
        drawPowerUps(g);
        drawHUD(g);

        // Прорисовка UI элементов
        if (controller.getModel().isGamePaused()) {
            drawPauseMenuScreen(g);
        }

        // главное меню
        if (!controller.getModel().isGameRunning()
                && !controller.getModel().isGameOver()
                && !controller.getModel().isVictory()) {
            drawMainMenuScreen(g);
        }

        // конец игры
        if (controller.getModel().isGameOver()) {
            drawGameOverScreen(g);
        }

        // победа в игре
        if (controller.getModel().isVictory()) {
            drawVictoryScreen(g);
        }

    }

    private void drawMainMenuScreen(Graphics2D g2d) {
        g2d.setColor(new Color(0, 0, 0, 200));
        g2d.fillRect(0, 0, WIDTH, HEIGHT);

        g2d.setColor(Color.BLUE);
        g2d.setFont(new Font("Monospaced", Font.BOLD, 36));
        g2d.drawString("Защити программный код", WIDTH / 2 - 220, HEIGHT / 2 - 80);

        g2d.setColor(Color.CYAN);
        g2d.setFont(new Font("Monospaced", Font.BOLD, 20));
        g2d.drawString("Нажмите ENTER, чтобы начать игру", WIDTH / 2 - 190, HEIGHT / 2);

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Monospaced", Font.PLAIN, 14));
        g2d.drawString("Клавиши управления:", WIDTH / 2 - 250, HEIGHT / 2 + 50);
        g2d.drawString("WASD - Двигаться", WIDTH / 2 - 250, HEIGHT / 2 + 70);
        g2d.drawString("SPACE - Починить функцию", WIDTH / 2 - 250, HEIGHT / 2 + 90);
        g2d.drawString("P - Пауза", WIDTH / 2 - 250, HEIGHT / 2 + 110);
        g2d.drawString("ESC - Вернуться в меню", WIDTH / 2 - 250, HEIGHT / 2 + 130);

    }

    private void drawPauseMenuScreen(Graphics2D g2d) {
        g2d.setColor(new Color(0, 0, 0, 180));
        g2d.fillRect(0, 0, WIDTH, HEIGHT);

        g2d.setColor(Color.YELLOW);
        g2d.setFont(new Font("Monospaced", Font.BOLD, 48));
        g2d.drawString("Пауза", WIDTH / 2 - 120, HEIGHT / 2 - 50);

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Monospaced", Font.PLAIN, 18));
        g2d.drawString("Нажмите P, чтобы продолжить", WIDTH / 2 - 150, HEIGHT / 2 + 20);
    }

    private void drawGameOverScreen(Graphics2D g2d) {
        g2d.setColor(new Color(0, 0, 0, 220));
        g2d.fillRect(0, 0, WIDTH, HEIGHT);

        g2d.setColor(Color.RED);
        g2d.setFont(new Font("Monospaced", Font.BOLD, 48));
        g2d.drawString("Игра окончена!", WIDTH / 2 - 140, HEIGHT / 2 - 50);

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Monospaced", Font.PLAIN, 20));
        g2d.drawString("Нажмите ENTER для рестарта", WIDTH / 2 - 120, HEIGHT / 2 + 40);
    }

    private void drawVictoryScreen(Graphics2D g2d) {
        g2d.setColor(new Color(0, 0, 0, 220));
        g2d.fillRect(0, 0, WIDTH, HEIGHT);

        g2d.setColor(Color.GREEN);
        g2d.setFont(new Font("Monospaced", Font.BOLD, 48));
        g2d.drawString("Ура! Победа!", WIDTH / 2 - 100, HEIGHT / 2 - 50);

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Monospaced", Font.PLAIN, 20));
        g2d.drawString("Нажмите ENTER для рестарта", WIDTH / 2 - 140, HEIGHT / 2 + 40);
    }

    private void drawPlayer(Graphics2D g) {
        Player player = controller.getModel().getPlayer();

        if (player.isActive()) {
            g.setColor(new Color(255, 255, 0, 128));
        } else {
            g.setColor(Color.GREEN);
        }

        Rectangle bounds = player.getBounds();
        g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.PLAIN, 12));
        g.drawString("Игрок", bounds.x + 10, bounds.y + 20);
    }

    private void drawFunctions(Graphics2D g) {
        for (DisappearingFunction function : controller.getModel().getFunctions()) {
            if (function.isActive()) {
                int health = function.getHealth();
                Color color;

                if (health > 70) {
                    color = Color.GREEN;
                } else if (health > 30) {
                    color = Color.YELLOW;
                } else {
                    color = Color.RED;
                }

                g.setColor(color);
                Rectangle bounds = function.getBounds();
                g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);

                g.setColor(Color.RED);
                g.drawString(function.getFunctionName(), bounds.x + 5, bounds.y + 15);

                // Полоска здоровья
                g.setColor(Color.RED);
                g.fillRect(bounds.x, bounds.y - 5, bounds.width, 3);

                g.setColor(Color.GREEN);
                g.fillRect(bounds.x, bounds.y - 5, bounds.width * health / 100, 3);
            }
        }
    }

    private void drawEnemies(Graphics2D g) {
        for (Enemy enemy : controller.getModel().getEnemies()) {
            Color color;
            switch (enemy.getType()) {
                case SYNTAX_ERROR:
                    color = Color.RED;
                    break;
                case RUNTIME_ERROR:
                    color = Color.ORANGE;
                    break;
                default:
                    color = Color.WHITE;
            }

            g.setColor(color);
            Rectangle bounds = enemy.getBounds();
            g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);

            g.setColor(Color.WHITE);
            String enemyType = enemy.getType().toString().substring(0, 3);
            g.drawString(enemyType, bounds.x + 5, bounds.y + 15);
        }
    }

    private void drawPowerUps(Graphics2D g) {
        for (ReadyLibrary powerUp : controller.getModel().getBonuses()) {
            if (powerUp.isActive()) {
                g.setColor(Color.CYAN);
                Rectangle bounds = powerUp.getBounds();
                g.fillOval(bounds.x, bounds.y, bounds.width, bounds.height);

                g.setColor(Color.WHITE);
                g.drawString("Бонусы", bounds.x + 5, bounds.y + 15);
            }
        }
    }

    private void drawHUD(Graphics2D g) {
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.PLAIN, 14));

        Player player = controller.getModel().getPlayer();
        g.drawString("Жизни: " + player.getLives(), 10, 20);

    }

    private void handleKeyPress(int keyCode) {
        controller.handleKeyPress(keyCode);
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int keyCode = e.getKeyCode();
        pressedKeys.add(keyCode);
        handleKeyPress(keyCode);
    }

    @Override
    public void keyReleased(KeyEvent e) {
        pressedKeys.remove(e.getKeyCode());
    }

    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        // сглаживание
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        render(g2d);
    }

    @Override
    public void onGameStateChanged() {
        repaint();

    }

}
