//5th file 
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;

public class GameController {

    public static final int TILE_SIZE = 25;
    public static final int ROWS = 20;
    public static final int COLS = 20;

    private int[][] grid = new int[ROWS][COLS];

    private Snake snake;
    private int appleRow, appleCol;

    private Direction direction = Direction.RIGHT;
    private boolean gameOver = false;

    private long lastUpdate = 0;
    private final long speed = 180_000_000; // slower snake (~180 ms) 

    private GraphicsContext gc;

    public GameController(GraphicsContext gc) {
        this.gc = gc;
        restartGame();
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public void restartGame() {
        snake = new Snake(ROWS / 2, COLS / 2);
        direction = Direction.RIGHT;
        gameOver = false;

        // clear grid
        for (int r = 0; r < ROWS; r++)
            for (int c = 0; c < COLS; c++)
                grid[r][c] = GameBoard.EMPTY;

        grid[ROWS/2][COLS/2] = GameBoard.SNAKE;
        placeApple();
    }

    private void placeApple() {
        do {
            appleRow = (int)(Math.random() * ROWS);
            appleCol = (int)(Math.random() * COLS);
        } while(grid[appleRow][appleCol] == GameBoard.SNAKE);
        grid[appleRow][appleCol] = GameBoard.APPLE;
    }

    public void handleKey(KeyCode code) {
        if(code == KeyCode.UP && direction != Direction.DOWN) direction = Direction.UP;
        if(code == KeyCode.DOWN && direction != Direction.UP) direction = Direction.DOWN;
        if(code == KeyCode.LEFT && direction != Direction.RIGHT) direction = Direction.LEFT;
        if(code == KeyCode.RIGHT && direction != Direction.LEFT) direction = Direction.RIGHT;
    }

    public void update() {
        long now = System.nanoTime();
        if(now - lastUpdate < speed) return;
        lastUpdate = now;

        if(gameOver) {
            draw();
            return;
        }

        moveSnake();
        draw();
    }

    private void moveSnake() {
        int headRow = snake.getHead().row;
        int headCol = snake.getHead().col;

        switch(direction) {
            case UP -> headRow--;
            case DOWN -> headRow++;
            case LEFT -> headCol--;
            case RIGHT -> headCol++;
        }

        // border collision
        if(headRow < 0 || headRow >= ROWS || headCol < 0 || headCol >= COLS) {
            gameOver = true;
            return;
        }

        // self collision
        if(snake.hitsItself(headRow, headCol)) {
            gameOver = true;
            return;
        }

        boolean grow = (headRow == appleRow && headCol == appleCol);

        snake.move(headRow, headCol, grow);

        // reset grid and redraw snake
        for(int r = 0; r < ROWS; r++)
            for(int c = 0; c < COLS; c++)
                if(grid[r][c] == GameBoard.SNAKE)
                    grid[r][c] = GameBoard.EMPTY;

        for(SnakeSegment s : snake.getBody())
            grid[s.row][s.col] = GameBoard.SNAKE;

        if(grow) placeApple();
    }

    private void draw() {
        // background
        gc.setFill(Color.rgb(255,245,250));
        gc.fillRect(0,0,COLS*TILE_SIZE, ROWS*TILE_SIZE);

        // cute border
        gc.setStroke(Color.HOTPINK);
        gc.setLineWidth(6);
        gc.strokeRect(0,0,COLS*TILE_SIZE,ROWS*TILE_SIZE);

        // draw apple
        gc.setFill(Color.RED);
        gc.fillOval(appleCol*TILE_SIZE, appleRow*TILE_SIZE, TILE_SIZE, TILE_SIZE);

        // draw snake
        for(int i=0; i<snake.getBody().size(); i++) {
            SnakeSegment s = snake.getBody().get(i);
            double x = s.col*TILE_SIZE;
            double y = s.row*TILE_SIZE;

            if(i==0) { // head with eyes + mouth
                gc.setFill(Color.LIGHTGREEN);
                gc.fillRect(x, y, TILE_SIZE, TILE_SIZE);

                // eyes
                gc.setFill(Color.BLACK);
                gc.fillOval(x + 5, y + 5, 5, 5);
                gc.fillOval(x + TILE_SIZE - 10, y + 5, 5, 5);

                // mouth
                gc.setStroke(Color.BLACK);
                gc.setLineWidth(2);
                gc.strokeLine(x + 7, y + TILE_SIZE - 8, x + TILE_SIZE - 7, y + TILE_SIZE - 8);

            } else { // body
                gc.setFill(Color.MEDIUMSEAGREEN);
                gc.fillRect(x, y, TILE_SIZE, TILE_SIZE);
            }
        }

        if(gameOver) {
            gc.setFill(Color.DARKRED);
            gc.fillText("GAME OVER! Press SPACE to Restart", 30, ROWS*TILE_SIZE/2);
        }
    }
}
