import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.animation.AnimationTimer;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        Canvas canvas = new Canvas(GameController.COLS * GameController.TILE_SIZE,
                                   GameController.ROWS * GameController.TILE_SIZE);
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
        scene.setOnKeyPressed(event -> {
            controller.handleKey(event.getCode());

            // Press SPACE to restart if game over
            switch(event.getCode()) {
                case SPACE:
                    if(controller.isGameOver()) controller.restartGame();
                    break;
            }
        });

        stage.setTitle("Snake Game");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
