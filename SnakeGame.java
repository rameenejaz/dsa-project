import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.LinkedList;
import java.util.Random;

public class SnakeGame extends Application {

    // Grid setup
    final int rows = 20;
    final int cols = 30;  // rectangle board
    final int size = 25;

    // Game objects
    LinkedList<int[]> snake = new LinkedList<>();
    int[] apple = new int[2];
    int dirX = 1, dirY = 0; // moving right

    boolean gameOver = false;

    Random rand = new Random();

    // JavaFX
    Timeline timeline;
    Canvas canvas;
    GraphicsContext gc;

    @Override
    public void start(Stage stage) {

        canvas = new Canvas(cols * size, rows * size);
        gc = canvas.getGraphicsContext2D();

        StackPane root = new StackPane();
        root.getChildren().add(canvas);

        Scene scene = new Scene(root);

        // Key handling
        scene.setOnKeyPressed(e -> {
            if (!gameOver) {
                if (e.getCode() == KeyCode.UP && dirY != 1) { dirX = 0; dirY = -1; }
                if (e.getCode() == KeyCode.DOWN && dirY != -1) { dirX = 0; dirY = 1; }
                if (e.getCode() == KeyCode.LEFT && dirX != 1) { dirX = -1; dirY = 0; }
                if (e.getCode() == KeyCode.RIGHT && dirX != -1) { dirX = 1; dirY = 0; }
            }

            if (gameOver && e.getCode() == KeyCode.SPACE) {
                restartGame();
            }
        });

        stage.setTitle("Cute Snake Game 🐍");
        stage.setScene(scene);
        stage.show();

        startGame();
    }

    void startGame() {
        snake.clear();

        // start with single head at center
        snake.add(new int[]{rows / 2, cols / 2});

        placeApple();

        dirX = 1;
        dirY = 0;
        gameOver = false;

        // slow speed = higher duration
        timeline = new Timeline(new KeyFrame(Duration.millis(180), e -> gameLoop()));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();

        draw();
    }

    void restartGame() {
        startGame();
    }

    void placeApple() {
        apple[0] = rand.nextInt(rows);
        apple[1] = rand.nextInt(cols);
    }

    void gameLoop() {

        if (gameOver) return;

        // Get current head
        int[] head = snake.getFirst();
        int newRow = head[0] + dirY;
        int newCol = head[1] + dirX;

        // Check border collision
        if (newRow < 0 || newRow >= rows || newCol < 0 || newCol >= cols) {
            gameOver = true;
            return;
        }

        // Check self collision
        for (int i = 0; i < snake.size(); i++) {
            if (snake.get(i)[0] == newRow && snake.get(i)[1] == newCol) {
                gameOver = true;
                return;
            }
        }

        // Add new head
        snake.addFirst(new int[]{newRow, newCol});

        // Eating apple
        if (newRow == apple[0] && newCol == apple[1]) {
            placeApple();
        } else {
            snake.removeLast();
        }

        draw();
    }

    void draw() {
        gc.setFill(Color.rgb(255,245,250));
        gc.fillRect(0, 0, cols * size, rows * size);

        // Cute pink border
        gc.setStroke(Color.HOTPINK);
        gc.setLineWidth(6);
        gc.strokeRect(0,0,cols*size, rows*size);

        // Draw apple
        gc.setFill(Color.RED);
        gc.fillOval(apple[1] * size, apple[0] * size, size, size);

        // Draw snake
        for (int i = 0; i < snake.size(); i++) {
            int[] p = snake.get(i);

            if (i == 0) {
                drawSnakeHead(p[1], p[0]);
            } else {
                gc.setFill(Color.MEDIUMSEAGREEN);
                gc.fillRect(p[1] * size, p[0] * size, size, size);
            }
        }

        // Game Over Text
        if (gameOver) {
            gc.setFill(Color.DARKRED);
            gc.fillText("GAME OVER! Press SPACE to Restart", 80, rows * size / 2);
        }
    }

    void drawSnakeHead(int col, int row) {
        double x = col * size;
        double y = row * size;

        // Head rectangle
        gc.setFill(Color.LIGHTGREEN);
        gc.fillRect(x, y, size, size);

        // Eyes
        gc.setFill(Color.BLACK);
        gc.fillOval(x + 5, y + 5, 5, 5);
        gc.fillOval(x + size - 10, y + 5, 5, 5);

        // Mouth
        gc.setStroke(Color.BLACK);
        gc.setLineWidth(2);
        gc.strokeLine(x + 7, y + size - 8, x + size - 7, y + size - 8);
    }

    public static void main(String[] args) {
        launch();
    }
}
