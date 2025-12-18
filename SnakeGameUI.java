import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;


/**
 * Frontend UI for Snake Game - handles all rendering and user input
 */
public class SnakeGameUI extends Application {
    
    // UI Configuration
    private static final int BLOCK_SIZE = 28; // pixel size of one grid block
    private static final int WIDTH = SnakeGameEngine.COLUMNS * BLOCK_SIZE;
    private static final int HEIGHT = SnakeGameEngine.ROWS * BLOCK_SIZE;
    
    // Colors
    private static final Color BACKGROUND_COLOR = Color.web("#202020");
    private static final Color BORDER_COLOR = Color.web("#f0ebebff"); // white border
    private static final Color GRID_COLOR_DARK = Color.web("#3a3a3a");
    private static final Color GRID_COLOR_LIGHT = Color.web("#2b2b2b");
    private static final Color SNAKE_HEAD_COLOR = Color.web("#00e676");
    private static final Color SNAKE_HEAD_BORDER = Color.web("#00FF00");
    private static final Color SNAKE_BODY_COLOR = Color.web("#00c853");
    private static final Color SNAKE_BODY_BORDER = Color.web("#00AA00");
    private static final Color FOOD_BORDER = Color.WHITE;
    private static final Color TEXT_COLOR = Color.WHITE;
    private static final Color GAME_OVER_OVERLAY = Color.web("rgba(0,0,0,0.6)");
    
    // Food colors
    private static final Color FOOD_RED = Color.web("#ff4d4d");
    private static final Color FOOD_GREEN = Color.web("#00e676");
    private static final Color FOOD_BLUE = Color.web("#4d9eff");
    
    // Game engine
    private SnakeGameEngine engine;
    
    // UI components
    private GraphicsContext gc;
    private AnimationTimer gameLoop;
    private Button restartButton;
    private boolean gameStarted = false; // Track if game has started
    
    @Override
    public void start(Stage primaryStage) {
        // Initialize game engine
        engine = new SnakeGameEngine();
        
        // Setup canvas
        Canvas canvas = new Canvas(WIDTH, HEIGHT);
        gc = canvas.getGraphicsContext2D();
        canvas.setFocusTraversable(true);
        canvas.requestFocus();
        
        // Setup start/restart button
        restartButton = new Button("Start Game");
        restartButton.setStyle(
            "-fx-background-color: #00e676; " +
            "-fx-text-fill: #000000; " +
            "-fx-font-size: 16px; " +
            "-fx-font-weight: bold; " +
            "-fx-padding: 8px 20px; " +
            "-fx-background-radius: 5px; " +
            "-fx-cursor: hand;"
        );
        restartButton.setVisible(true); // Show initially as Start button
        restartButton.setTranslateX(0);
        restartButton.setTranslateY(70);
        restartButton.setOnAction(e -> {
            if (!gameStarted) {
                // First time starting the game
                gameStarted = true;
                engine.reset(); // Reset to ensure clean start
            } else {
                // Restarting after game over
                engine.reset();
            }
            restartButton.setVisible(false);
            canvas.requestFocus(); // Return focus to canvas for keyboard input
        });
        
        // Setup scene
        StackPane root = new StackPane(canvas, restartButton);
        Scene scene = new Scene(root);
        
        // Setup input handling
        setupInputHandling(scene);
        
        // Setup window
        primaryStage.setScene(scene);
        primaryStage.setTitle("Snake Game 🐍");
        primaryStage.setResizable(false);
        primaryStage.show();
        
        // Start game loop
        startGameLoop();
    }
    
    /**
     * Setup keyboard input handling
     */
    private void setupInputHandling(Scene scene) {
        scene.setOnKeyPressed(e -> {
            KeyCode code = e.getCode();
            
            if (code == KeyCode.UP) {
                engine.changeDirection(SnakeGameEngine.Direction.UP);
            } else if (code == KeyCode.DOWN) {
                engine.changeDirection(SnakeGameEngine.Direction.DOWN);
            } else if (code == KeyCode.LEFT) {
                engine.changeDirection(SnakeGameEngine.Direction.LEFT);
            } else if (code == KeyCode.RIGHT) {
                engine.changeDirection(SnakeGameEngine.Direction.RIGHT);
            } else if (code == KeyCode.SPACE) {
                if (!gameStarted) {
                    // Start the game with space key
                    gameStarted = true;
                    engine.reset();
                    restartButton.setVisible(false); // Hide button when game started
                } else if (!engine.isRunning()) {
                    // Restart after game over
                    engine.reset();
                    restartButton.setVisible(false);
                }
            }
        });
    }
    
    /**
     * Start the game animation loop
     */
    private void startGameLoop() {
        gameLoop = new AnimationTimer() { //basically a timer that updates every 60 seconds
            private long lastUpdate = 0;
            
            @Override
            public void handle(long now) {  
                if (lastUpdate == 0) { //if no change, then dont update the game
                    lastUpdate = now;
                    render(); //draw initial screen
                    return;
                }
                 
                long elapsed = now - lastUpdate; //time since last update in nanoseconds
                 
                 // Update game state based on engine speed
                if (gameStarted && elapsed >= engine.getSpeed()) {
                    lastUpdate = now; //reset last update time
                    engine.update();
                    render();
                } else {
                    // Render even if not updating (smooth rendering)
                    render();
                }
            }
        };
        gameLoop.start();
    }
    
    /**
     * Render the entire game scene
     */
    private void render() {
        // Clear and draw background
        drawBackground();
        
        // Draw border
        drawBorder();
        
        // Draw grid
        drawGrid();
        
        // Draw food
        drawFood();
        
        // Draw snake
        drawSnake();
        
        // Draw HUD
        drawHUD();
        
        // Draw start screen or game over overlay
        if (!gameStarted) { // Show start screen
            drawStartScreen();
            restartButton.setText("Start Game"); // Set button text to Start Game
            restartButton.setVisible(true);
        } else if (!engine.isRunning()) { //here we check if game is over
            drawGameOverOverlay();
            restartButton.setText("Restart Game");
            restartButton.setVisible(true);
        } else {
            restartButton.setVisible(false);
        }
    }
    
    /**
     * Draw background
     */
    private void drawBackground() {
        gc.setFill(BACKGROUND_COLOR);
        gc.fillRect(0, 0, WIDTH, HEIGHT);
    }
    
    /**
     * Draw game border
     */
    private void drawBorder() {
        gc.setStroke(BORDER_COLOR);
        gc.setLineWidth(8);
        gc.strokeRect(4, 4, WIDTH - 8, HEIGHT - 8);
    }
    
    /**
     * Draw grid lines
     */
    private void drawGrid() {
        gc.setLineWidth(1);
        
        // Vertical lines
        for (int i = 0; i <= SnakeGameEngine.COLUMNS; i++) {
            gc.setStroke((i % 2 == 0) ? GRID_COLOR_DARK : GRID_COLOR_LIGHT);
            gc.strokeLine(i * BLOCK_SIZE, 0, i * BLOCK_SIZE, HEIGHT);
        }
        
        // Horizontal lines
        for (int i = 0; i <= SnakeGameEngine.ROWS; i++) {
            gc.setStroke((i % 2 == 0) ? GRID_COLOR_DARK : GRID_COLOR_LIGHT);
            gc.strokeLine(0, i * BLOCK_SIZE, WIDTH, i * BLOCK_SIZE);
        }
    }
    
    /**
     * Draw food item
     */
    private void drawFood() {
        SnakeGameEngine.FoodItem food = engine.getFood();
        if (food == null) return;
        
        int size = food.type.size;
        int offset = (BLOCK_SIZE - size) / 2;
        int x = food.position.x * BLOCK_SIZE + offset;
        int y = food.position.y * BLOCK_SIZE + offset;
        
        // Draw food circle
        Color foodColor = getFoodColor(food.type);
        gc.setFill(foodColor);
        gc.fillOval(x, y, size, size);
        
        // Draw border
        gc.setStroke(FOOD_BORDER);
        gc.setLineWidth(1);
        gc.strokeOval(x, y, size, size);
    }
    
    /**
     * Get color for food type
     */
    private Color getFoodColor(SnakeGameEngine.FoodType type) {
        switch (type) {
            case RED: return FOOD_RED;
            case GREEN: return FOOD_GREEN;
            case BLUE: return FOOD_BLUE;
            default: return FOOD_BLUE;
        }
    }
    












//rameen's part starts here

    /**
     * Draw snake
     */
    private void drawSnake() {
        Iterable<SnakeGameEngine.Point> snake = engine.getSnakeIterable(); //iterable of snake body segments
        if (engine.getSnakeLength() == 0) 
            return; // length of snake is zero, nothing to draw

        SnakeGameEngine.Direction direction = engine.getDirection(); //get current direction of snake head (eg; right, left, up, down)
        
         // Draw head and body segments
        boolean isHead = true;
        int segmentIndex = 0;
        
        for (SnakeGameEngine.Point p : snake) { //iterate through all snake body segments
            if (isHead) {
                drawSnakeHead(p, direction); 
                isHead = false;
            } else {
                drawSnakeBody(p, segmentIndex, engine.getSnakeLength());
                segmentIndex++;
            }
        }
    }
    
    /**
     * Draw snake head with eyes
     */
    private void drawSnakeHead(SnakeGameEngine.Point p, SnakeGameEngine.Direction direction) {
        int x = p.x * BLOCK_SIZE + 2;
        int y = p.y * BLOCK_SIZE + 2;
        int size = BLOCK_SIZE - 4; //snake head size slightly smaller than block size
        
        // Draw head body
        gc.setFill(SNAKE_HEAD_COLOR); 
        gc.fillRoundRect(x, y, size, size, 8, 8);
        
        // Draw head border
        gc.setStroke(SNAKE_HEAD_BORDER);
        gc.setLineWidth(2);
        gc.strokeRoundRect(x, y, size, size, 8, 8);
        
        // Draw eyes based on direction
        drawEyes(p, direction);
    }
    
    /**
     * Draw snake eyes
     */
    private void drawEyes(SnakeGameEngine.Point p, SnakeGameEngine.Direction direction) {
        gc.setFill(Color.BLACK);
        int eyeSize = 4;
        int centerX = p.x * BLOCK_SIZE + BLOCK_SIZE / 2;
        int centerY = p.y * BLOCK_SIZE + BLOCK_SIZE / 2;
        
        switch (direction) {
            case RIGHT:
                gc.fillOval(centerX + 4, centerY - 6, eyeSize, eyeSize);
                gc.fillOval(centerX + 4, centerY + 2, eyeSize, eyeSize);
                break;
            case LEFT:
                gc.fillOval(centerX - 8, centerY - 6, eyeSize, eyeSize);
                gc.fillOval(centerX - 8, centerY + 2, eyeSize, eyeSize);
                break;
            case UP:
                gc.fillOval(centerX - 6, centerY - 8, eyeSize, eyeSize);
                gc.fillOval(centerX + 2, centerY - 8, eyeSize, eyeSize);
                break;
            case DOWN:
                gc.fillOval(centerX - 6, centerY + 4, eyeSize, eyeSize);
                gc.fillOval(centerX + 2, centerY + 4, eyeSize, eyeSize);
                break;
        }
    }
    
    /**
     * Draw snake body segment
     */
    private void drawSnakeBody(SnakeGameEngine.Point p, int index, int totalLength) {
        int x = p.x * BLOCK_SIZE + 3;
        int y = p.y * BLOCK_SIZE + 3; //slightly inset for border
        int size = BLOCK_SIZE - 6;
        
        // Gradient effect based on position
        double fade = 1.0 - (index / (double) Math.max(1, totalLength - 1));
        Color bodyColor = new Color(
            SNAKE_BODY_COLOR.getRed(),
            SNAKE_BODY_COLOR.getGreen(),
            SNAKE_BODY_COLOR.getBlue(),
            fade
        );
        
        gc.setFill(bodyColor);
        gc.fillRect(x, y, size, size);
        
        gc.setStroke(SNAKE_BODY_BORDER);
        gc.setLineWidth(1);
        gc.strokeRect(x, y, size, size);
    }
    
    /**
     * Draw HUD (score, etc.)
     */
    private void drawHUD() { //grid on top left which shows the high score 
        gc.setFill(TEXT_COLOR);
        gc.setFont(Font.font(18));
        gc.fillText("Score: " + engine.getScore(), 10, 20);
        
        if (engine.getHighScore() > 0) {
            gc.fillText("High Score: " + engine.getHighScore(), 10, 45);
        }
    }
    
    /**
     * Draw start screen overlay
     */
    private void drawStartScreen() { 
        // Semi-transparent overlay
        gc.setFill(GAME_OVER_OVERLAY);
        gc.fillRect(WIDTH / 4.0, HEIGHT / 3.0, WIDTH / 2.0, HEIGHT / 3.0);
        
        // Helper to get accurate text width
        Font titleFont = Font.font(28);
        gc.setFont(titleFont);
        gc.setFill(TEXT_COLOR);
        
        String titleText = "Snake Game 🐍";
        Text tempText = new Text(titleText);
        tempText.setFont(titleFont);
        double titleWidth = tempText.getLayoutBounds().getWidth();
        gc.fillText(titleText, WIDTH / 2.0 - titleWidth / 2.0, HEIGHT / 2.0 - 10);
        
        // Instructions
        Font instructionFont = Font.font(16);
        gc.setFont(instructionFont);
        String instructionText = "Click button to start";
        tempText.setText(instructionText);
        tempText.setFont(instructionFont);
        double instructionWidth = tempText.getLayoutBounds().getWidth();
        gc.fillText(instructionText, WIDTH / 2.0 - instructionWidth / 2.0, HEIGHT / 2.0 + 20);
    }
    
    /**
     * Draw game over overlay
     */
    private void drawGameOverOverlay() { //the final box that appears when the game is over
        // Semi-transparent overlay
        gc.setFill(GAME_OVER_OVERLAY);
        gc.fillRect(WIDTH / 4.0, HEIGHT / 3.0, WIDTH / 2.0, HEIGHT / 3.0);
        
        // Helper method to get accurate text width
        Font gameOverFont = Font.font(28);
        gc.setFont(gameOverFont);
        gc.setFill(TEXT_COLOR);
        
        String gameOverText = "Game Over";
        Text tempText = new Text(gameOverText);
        tempText.setFont(gameOverFont);
        double gameOverWidth = tempText.getLayoutBounds().getWidth();
        gc.fillText(gameOverText, WIDTH / 2.0 - gameOverWidth / 2.0, HEIGHT / 2.0 - 10);
        
        // Instructions
        Font instructionFont = Font.font(16);
        gc.setFont(instructionFont);
        String restartText = "Press SPACE or click button to restart";
        tempText.setText(restartText);
        tempText.setFont(instructionFont);
        double restartWidth = tempText.getLayoutBounds().getWidth();
        gc.fillText(restartText, WIDTH / 2.0 - restartWidth / 2.0, HEIGHT / 2.0 + 20);
        
        // Final score
        String finalScoreText = "Final Score: " + engine.getScore();
        tempText.setText(finalScoreText);
        tempText.setFont(instructionFont);
        double scoreWidth = tempText.getLayoutBounds().getWidth();
        gc.fillText(finalScoreText, WIDTH / 2.0 - scoreWidth / 2.0, HEIGHT / 2.0 + 50);
    }
    
    @Override
    public void stop() {
        if (gameLoop != null) {
            gameLoop.stop();
        }
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}