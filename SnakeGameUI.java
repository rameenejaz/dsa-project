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

public class SnakeGameUI extends Application {

    private static final int BLOCK = 28;
    private static final int WIDTH = SnakeGameEngine.COLUMNS * BLOCK;
    private static final int HEIGHT = SnakeGameEngine.ROWS * BLOCK;

    private SnakeGameEngine engine; // Game engine instance
    private GraphicsContext gc; // Graphics context for drawing

    @Override
    public void start(Stage stage) {
        engine = new SnakeGameEngine();

        Canvas canvas = new Canvas(WIDTH, HEIGHT);
        gc = canvas.getGraphicsContext2D();

        Scene scene = new Scene(new StackPane(canvas));
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.UP) engine.changeDirection(SnakeGameEngine.Direction.UP);
            if (e.getCode() == KeyCode.DOWN) engine.changeDirection(SnakeGameEngine.Direction.DOWN);
            if (e.getCode() == KeyCode.LEFT) engine.changeDirection(SnakeGameEngine.Direction.LEFT);
            if (e.getCode() == KeyCode.RIGHT) engine.changeDirection(SnakeGameEngine.Direction.RIGHT);
            if (e.getCode() == KeyCode.SPACE && !engine.isRunning()) engine.reset();
        });

        stage.setScene(scene);
        stage.setTitle("Snake Game");
        stage.setResizable(false);
        stage.show();

        new AnimationTimer() {
            long last = 0;
            public void handle(long now) {
                if (now - last >= engine.getSpeed()) {
                    engine.update();
                    last = now;
                }
                render();
            }
        }.start();
    }

    private void render() {
        gc.setFill(Color.web("#202020"));
        gc.fillRect(0,0,WIDTH,HEIGHT);

        gc.setFill(Color.RED);
        SnakeGameEngine.Point f = engine.getFood();
        gc.fillOval(f.x * BLOCK + 4, f.y * BLOCK + 4, BLOCK - 8, BLOCK - 8); // Draw food

        boolean head = true;
        for (SnakeGameEngine.Point p : engine.getSnake()) {
            gc.setFill(head ? Color.LIME : Color.GREEN);
            gc.fillRect(p.x * BLOCK + 2, p.y * BLOCK + 2, BLOCK - 4, BLOCK - 4);
            head = false;
        }

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font(18));
        gc.fillText("Score: " + engine.getScore(), 10, 20);

        if (!engine.isRunning()) {
            gc.fillText("GAME OVER - SPACE to restart", WIDTH/2 - 120, HEIGHT/2);
        }
    }
}
