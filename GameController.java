import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;

public class GameController {

    private final GraphicsContext gc;
    private final GameBoard board;
    private final Snake snake;

    private Direction direction = Direction.RIGHT;
    private boolean gameOver = false;

    private long lastUpdate = 0;
    private final long speed = 120_000_000; // 120 ms

    public GameController(GraphicsContext gc) {
        this.gc = gc;
        this.board = new GameBoard(Main.ROWS, Main.COLS);

        snake = new Snake(Main.ROWS / 2, Main.COLS / 2);

        board.getGrid()[Main.ROWS / 2][Main.COLS / 2] = GameBoard.SNAKE;

        board.placeApple();
    }

    public void handleKey(KeyCode code) {
        if (code == KeyCode.UP && direction != Direction.DOWN) direction = Direction.UP;
        if (code == KeyCode.DOWN && direction != Direction.UP) direction = Direction.DOWN;
        if (code == KeyCode.LEFT && direction != Direction.RIGHT) direction = Direction.LEFT;
        if (code == KeyCode.RIGHT && direction != Direction.LEFT) direction = Direction.RIGHT;
    }

    public void update() {
        long now = System.nanoTime();
        if (now - lastUpdate < speed) return;
        lastUpdate = now;

        if (gameOver) return;

        moveSnake();
        draw();
    }

    private void moveSnake() {
        int headRow = snake.getHead().row;
        int headCol = snake.getHead().col;

        switch (direction) {
            case UP: headRow--; break;
            case DOWN: headRow++; break;
            case LEFT: headCol--; break;
            case RIGHT: headCol++; break;
        }

        // Border collision
        if (!board.isInside(headRow, headCol)) {
            gameOver = true;
            return;
        }

        // Self collision
        if (snake.hitsItself(headRow, headCol)) {
            gameOver = true;
            return;
        }

        boolean grow = board.getGrid()[headRow][headCol] == GameBoard.APPLE;

        // Move snake
        snake.move(headRow, headCol, grow);

        // Update grid
        int[][] grid = board.getGrid();
        for (int r = 0; r < Main.ROWS; r++)
            for (int c = 0; c < Main.COLS; c++)
                if (grid[r][c] == GameBoard.SNAKE)
                    grid[r][c] = GameBoard.EMPTY;

        for (SnakeSegment s : snake.getBody())
            grid[s.row][s.col] = GameBoard.SNAKE;

        if (grow) {
            board.placeApple();
        }
    }

    private void draw() {
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, Main.COLS * Main.TILE_SIZE, Main.ROWS * Main.TILE_SIZE);

        int[][] grid = board.getGrid();

        for (int r = 0; r < Main.ROWS; r++) {
            for (int c = 0; c < Main.COLS; c++) {

                if (grid[r][c] == GameBoard.SNAKE) {
                    gc.setFill(Color.LIGHTGREEN);
                    gc.fillRect(c * Main.TILE_SIZE, r * Main.TILE_SIZE, Main.TILE_SIZE, Main.TILE_SIZE);
                }

                if (grid[r][c] == GameBoard.APPLE) {
                    gc.setFill(Color.RED);
                    gc.fillOval(c * Main.TILE_SIZE, r * Main.TILE_SIZE, Main.TILE_SIZE, Main.TILE_SIZE);
                }
            }
        }

        if (gameOver) {
            gc.setFill(Color.WHITE);
            gc.fillText("GAME OVER!", Main.COLS * Main.TILE_SIZE / 2 - 40, Main.ROWS * Main.TILE_SIZE / 2);
        }
    }
}
