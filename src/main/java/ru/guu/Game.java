package ru.guu;

import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Состояние игры. Партия: позиция игрока и счёт. Сеанс: число столкновений
 * (живёт, пока открыто приложение).
 */
public class Game {

    public static final int WIDTH = 600;
    public static final int HEIGHT = 400;
    public static final int RECT_SIZE = 30;        // размер игрока
    public static final int OBSTACLE_SIZE = 30;
    public static final int STEP = 20;             // шаг по стрелке
    public static final int OBSTACLE_COUNT = 8;
    public static final int MAX_ATTEMPTS = 200;    // предел попыток размещения одного препятствия

    private static final double START_X = 0;
    private static final double START_Y = 0;

    private final Pane field = new Pane();
    private final Rectangle player = new Rectangle(START_X, START_Y, RECT_SIZE, RECT_SIZE);
    private final List<Rectangle> obstacles = new ArrayList<>();
    private final Random random;

    private int score;        // счёт партии
    private int collisions;   // столкновения за сеанс

    public Game() {
        this(new Random());
    }

    /** Для воспроизводимой проверки можно передать Random с фиксированным seed. */
    public Game(Random random) {
        this.random = random;
        field.setPrefSize(WIDTH, HEIGHT);
        field.setMinSize(WIDTH, HEIGHT);
        field.setMaxSize(WIDTH, HEIGHT);
        field.setStyle("-fx-background-color: #fafafa; -fx-border-color: #888888;");

        player.setFill(Color.BLUE);
        field.getChildren().add(player);
        generateObstacles();   // препятствия создаются один раз и больше не пересоздаются
    }

    private void generateObstacles() {
        // область старта, расширенная на один шаг: препятствие не должно оказаться рядом с игроком
        Rectangle startZone = new Rectangle(START_X, START_Y, RECT_SIZE + STEP, RECT_SIZE + STEP);
        int cellsX = (WIDTH - OBSTACLE_SIZE) / STEP + 1;
        int cellsY = (HEIGHT - OBSTACLE_SIZE) / STEP + 1;

        for (int i = 0; i < OBSTACLE_COUNT; i++) {
            for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
                double x = random.nextInt(cellsX) * STEP;
                double y = random.nextInt(cellsY) * STEP;
                Rectangle candidate = new Rectangle(x, y, OBSTACLE_SIZE, OBSTACLE_SIZE);
                if (!candidate.getBoundsInLocal().intersects(startZone.getBoundsInLocal())) {
                    candidate.setFill(Color.RED);
                    obstacles.add(candidate);
                    field.getChildren().add(candidate);
                    break;
                }
            }
        }
    }

    public Pane getField() {
        return field;
    }

    public Rectangle getPlayer() {
        return player;
    }

    public int getScore() {
        return score;
    }

    public int getCollisions() {
        return collisions;
    }

    public int getObstacleCount() {
        return obstacles.size();
    }

    /** Обработка стрелки: перемещение, проверка границ, столкновения и начисление очка. */
    public void handleKeyPress(KeyCode keyCode) {
        double nx = player.getX();
        double ny = player.getY();
        switch (keyCode) {
            case LEFT -> nx -= STEP;
            case RIGHT -> nx += STEP;
            case UP -> ny -= STEP;
            case DOWN -> ny += STEP;
            default -> {
                return;
            }
        }
        nx = Math.max(0, Math.min(nx, WIDTH - RECT_SIZE));
        ny = Math.max(0, Math.min(ny, HEIGHT - RECT_SIZE));

        if (nx == player.getX() && ny == player.getY()) {
            return;            // упёрлись в границу: позиция не изменилась, очко не даётся
        }
        player.setX(nx);
        player.setY(ny);

        if (collides()) {
            collisions++;      // ровно один раз за столкновение
            resetRound();
        } else {
            score++;
        }
    }

    /** Все узлы лежат в одном Pane, поэтому boundsInParent сравниваются в одной системе координат. */
    private boolean collides() {
        for (Rectangle o : obstacles) {
            if (player.getBoundsInParent().intersects(o.getBoundsInParent())) {
                return true;
            }
        }
        return false;
    }

    /** Сброс партии: позиция и счёт; статистика сеанса и препятствия не трогаются. */
    private void resetRound() {
        player.setX(START_X);
        player.setY(START_Y);
        score = 0;
    }

    /** Ручной перезапуск: то же, что сброс после столкновения, но без изменения статистики. */
    public void reset() {
        resetRound();
    }
}
