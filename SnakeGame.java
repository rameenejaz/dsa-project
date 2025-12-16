// javac --module-path "/Users/rameen/Desktop/DSA project/javafx-sdk-21.0.9/lib" \
//--add-modules javafx.controls,javafx.graphics \
//SnakeGame.java


// java --module-path "/Users/rameen/Desktop/DSA project/javafx-sdk-21.0.9/lib" \
//--add-modules javafx.controls,javafx.graphics \
// SnakeGame


import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.util.Deque;
import java.util.LinkedList;
import java.util.Random;

/**
 * Single-file JavaFX Snake Game.
 *
 * How to run:
 * 1) Compile: javac --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls SnakeGame.java
 * 2) Run:    java  --module-path /path/to/javafx-sdk/lib --add-modules javafx.controls SnakeGame
 *
 * Adjust the module-path to where your JavaFX SDK is installed.
 */
public class SnakeGame extends Application {

    // Board config
    private static final int COLUMNS = 20;
    private static final int ROWS = 20;
    private static final int BLOCK = 28; // pixel size of one grid block
    private static final int WIDTH = COLUMNS * BLOCK;
    private static final int HEIGHT = ROWS * BLOCK;

    // Game state
    private Deque<Point> snake;
    private Direction direction = Direction.RIGHT;
    private boolean moved = false; // prevents reversing in the same tick
    private boolean running = false;
    private Point food;
    private Random random = new Random();
    private int score = 0;
    private long speed = 150_000_000L; // nanoseconds between moves (lower -> faster)

    // UI
    private GraphicsContext gc;

    @Override
    public void start(Stage primaryStage) {
        Canvas canvas = new Canvas(WIDTH, HEIGHT);
        gc = canvas.getGraphicsContext2D();

        initGame();

        StackPane root = new StackPane(canvas);
        Scene scene = new Scene(root);

        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.UP) changeDir(Direction.UP);
            if (e.getCode() == KeyCode.DOWN) changeDir(Direction.DOWN);
            if (e.getCode() == KeyCode.LEFT) changeDir(Direction.LEFT);
            if (e.getCode() == KeyCode.RIGHT) changeDir(Direction.RIGHT);
            if (e.getCode() == KeyCode.SPACE && !running) {
                initGame();
            }
        });

        primaryStage.setScene(scene);
        primaryStage.setTitle("Snake Game - JavaFX");
        primaryStage.setResizable(false);
        primaryStage.show();

        AnimationTimer timer = new AnimationTimer() {
            private long last = 0;

            @Override
            public void handle(long now) {
                if (last == 0) {
                    last = now;
                    render();
                    return;
                }

                if (now - last >= speed) {
                    last = now;
                    tick();
                    render();
                }
            }
        };
        timer.start();
    }

    private void initGame() {
        snake = new LinkedList<>();
        // start with 3 segments in center
        int startX = COLUMNS / 2;
        int startY = ROWS / 2;
        snake.addFirst(new Point(startX, startY));
        snake.addLast(new Point(startX - 1, startY));
        snake.addLast(new Point(startX - 2, startY));

        direction = Direction.RIGHT;
        moved = true; // allow immediate direction changes after reset
        score = 0;
        running = true;
        placeFood();
    }

    private void changeDir(Direction newDir) {
        if (!moved) return; // prevent multiple changes between ticks
        // prevent reversing
        if (direction.isOpposite(newDir)) return;
        direction = newDir;
        moved = false;
    }

    private void tick() {
        if (!running) return;

        Point head = snake.peekFirst();
        Point newPoint = head.move(direction);

        // Check wall collision
        if (newPoint.x < 0 || newPoint.x >= COLUMNS || newPoint.y < 0 || newPoint.y >= ROWS) {
            running = false;
            return;
        }

        // Check self collision (allow tail because it will move unless we eat food)
        boolean eat = newPoint.equals(food);

        // If new point collides with body (excluding tail if not eating)
        if (snake.contains(newPoint) && !(newPoint.equals(snake.peekLast()) && !eat)) {
            running = false;
            return;
        }

        // Move head
        snake.addFirst(newPoint);

        if (eat) {
            score += 10;
            placeFood();
            // optionally speed up slightly
            if (score % 50 == 0 && speed > 40_000_000L) speed -= 10_000_000L;
        } else {
            // remove tail
            snake.removeLast();
        }

        moved = true; // allow direction change for next tick
    }

    private void placeFood() {
        while (true) {
            int fx = random.nextInt(COLUMNS);
            int fy = random.nextInt(ROWS);
            Point p = new Point(fx, fy);
            if (!snake.contains(p)) {
                food = p;
                break;
            }
        }
    }

    private void render() {
        // background
        gc.setFill(Color.web("#202020"));
        gc.fillRect(0, 0, WIDTH, HEIGHT);

        // draw grid (optional subtle grid)
        gc.setStroke(Color.web("#2b2b2b"));
        for (int i = 0; i <= COLUMNS; i++) {
            gc.strokeLine(i * BLOCK, 0, i * BLOCK, HEIGHT);
        }
        for (int i = 0; i <= ROWS; i++) {
            gc.strokeLine(0, i * BLOCK, WIDTH, i * BLOCK);
        }

        // draw food
        gc.setFill(Color.web("#ff4d4d"));
        gc.fillOval(food.x * BLOCK + 4, food.y * BLOCK + 4, BLOCK - 8, BLOCK - 8);

        // draw snake
        boolean headDrawn = false;
        int idx = 0;
        for (Point p : snake) {
            if (!headDrawn) {
                gc.setFill(Color.web("#00e676")); // head
                gc.fillRoundRect(p.x * BLOCK + 2, p.y * BLOCK + 2, BLOCK - 4, BLOCK - 4, 8, 8);
                headDrawn = true;
            } else {
                // gradient for body
                double fade = 1.0 - (idx / (double) Math.max(1, snake.size()));
                gc.setFill(Color.web("#00c853", fade));
                gc.fillRect(p.x * BLOCK + 3, p.y * BLOCK + 3, BLOCK - 6, BLOCK - 6);
            }
            idx++;
        }

        // HUD
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font(18));
        gc.fillText("Score: " + score, 10, 20);

        if (!running) {
            gc.setFill(Color.web("rgba(0,0,0,0.6)"));
            gc.fillRect(WIDTH / 4.0, HEIGHT / 3.0, WIDTH / 2.0, HEIGHT / 3.0);
            gc.setFill(Color.WHITE);
            gc.setFont(Font.font(28));
            gc.fillText("Game Over", WIDTH / 2.0 - 70, HEIGHT / 2.0 - 10);
            gc.setFont(Font.font(16));
            gc.fillText("Press SPACE to restart", WIDTH / 2.0 - 85, HEIGHT / 2.0 + 20);
            gc.fillText("Final Score: " + score, WIDTH / 2.0 - 60, HEIGHT / 2.0 + 50);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }

    // Helper classes
    private static class Point {
        int x, y;

        Point(int x, int y) {
            this.x = x;
            this.y = y;
        }

        Point move(Direction d) {
            return new Point(x + d.dx, y + d.dy);
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Point)) return false;
            Point p = (Point) o;
            return p.x == x && p.y == y;
        }

        @Override
        public int hashCode() {
            return x * 31 + y;
        }
    }

    private enum Direction {
        UP(0, -1), DOWN(0, 1), LEFT(-1, 0), RIGHT(1, 0);

        final int dx, dy;

        Direction(int dx, int dy) {
            this.dx = dx;
            this.dy = dy;
        }

        boolean isOpposite(Direction other) {
            return this.dx + other.dx == 0 && this.dy + other.dy == 0;
        }
    }
}


