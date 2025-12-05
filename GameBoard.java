import java.util.Random;

public class GameBoard {

    public static final int EMPTY = 0;
    public static final int SNAKE = 1;
    public static final int APPLE = 2;

    private final int rows;
    private final int cols;
    private final int[][] grid;
    private final Random rand = new Random();

    public GameBoard(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        this.grid = new int[rows][cols];
    }
    
    public int[][] getGrid() {
        return grid;
    }

    public void placeApple() {
        while (true) {
            int r = rand.nextInt(rows);
            int c = rand.nextInt(cols);
            if (grid[r][c] == EMPTY) {
                grid[r][c] = APPLE;
                return;
            }
        }
    }

    public boolean isInside(int r, int c) {
        return r >= 0 && r < rows && c >= 0 && c < cols;
    }
}
