import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.animation.AnimationTimer;

public class Main extends Application {

    public static final int TILE_SIZE = 25;
    public static final int ROWS = 20;
    public static final int COLS = 20;

    @Override
    public void start(Stage stage) {
        Canvas canvas = new Canvas(COLS * TILE_SIZE, ROWS * TILE_SIZE);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        GameController controller = new GameController(gc);

        new AnimationTimer() {
            @Override
            public void handle(long now) {
                controller.update();
            }
        }.start();

        Scene scene = new Scene(new StackPane(canvas));

        // Key controls
        scene.setOnKeyPressed(event -> controller.handleKey(event.getCode()));

        stage.setTitle("Snake Game");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
