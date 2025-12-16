import java.util.Random;

/**
 * Backend engine for Snake Game - handles all game logic
 */
public class SnakeGameEngine {
    
    // Board configuration
    public static final int COLUMNS = 20;
    public static final int ROWS = 20;
    
    // Game state
    private SnakeBody snake;
    private Direction currentDirection;
    private Direction nextDirection;
    private boolean moved; // prevents reversing in the same tick
    private boolean running;
    private FoodItem food;
    private Random random;
    private int score;
    private long speed; // nanoseconds between moves (lower -> faster)
    private static final long INITIAL_SPEED = 150_000_000L;
    private static final long MIN_SPEED = 40_000_000L;
    private static final long SPEED_INCREMENT = 10_000_000L;
    private static final int SPEED_UP_INTERVAL = 50;
    
    // Game statistics
    private int foodsEaten;
    private int highScore;
    
    /**
     * Initialize the game engine
     */
    public SnakeGameEngine() {
        this.random = new Random();
        this.speed = INITIAL_SPEED;
        this.highScore = 0;
        reset();
    }
    
    /**
     * Reset the game to initial state
     */
    public void reset() {
        snake = new SnakeBody();
        // Start with 3 segments in center, facing right
        int startX = COLUMNS / 2;
        int startY = ROWS / 2;
        snake.addFirst(new Point(startX, startY));
        snake.addLast(new Point(startX - 1, startY));
        snake.addLast(new Point(startX - 2, startY));
        
        currentDirection = Direction.RIGHT;
        nextDirection = Direction.RIGHT;
        moved = true;
        score = 0;
        foodsEaten = 0;
        running = true;
        speed = INITIAL_SPEED;
        placeFood();
    }
    
    /**
     * Request a direction change
     * @param newDir the new direction
     */
    public void changeDirection(Direction newDir) {
        if (!moved) return; // Prevent multiple changes between ticks
        // Prevent reversing into itself
        if (currentDirection.isOpposite(newDir)) return;
        nextDirection = newDir;
        moved = false;
    }
    
    /**
     * Update game state (called each game tick)
     * @return GameUpdateResult containing the result of the update
     */
    public GameUpdateResult update() {
        if (!running) {
            return new GameUpdateResult(false, false, false);
        }
        
        // Apply direction change
        currentDirection = nextDirection;
        
        Point head = snake.peekFirst();
        Point newHead = head.move(currentDirection);
        
        // Check wall collision
        if (isWallCollision(newHead)) {
            running = false;
            updateHighScore();
            return new GameUpdateResult(false, false, true);
        }
        
        // Check food collision
        boolean ateFood = food != null && newHead.equals(food.position);
        
        // Check self collision (allow tail because it will move unless we eat food)
        if (isSelfCollision(newHead, ateFood)) {
            running = false;
            updateHighScore();
            return new GameUpdateResult(false, false, true);
        }
        
        // Move snake
        snake.addFirst(newHead);
        
        if (ateFood) {
            // Food eaten - grow snake and update score
            score += food.type.points;
            foodsEaten++;
            placeFood();
            // Speed up gradually
            if (score % SPEED_UP_INTERVAL == 0 && speed > MIN_SPEED) {
                speed -= SPEED_INCREMENT;
            }
            moved = true;
            return new GameUpdateResult(true, true, false);
        } else {
            // No food - remove tail
            snake.removeLast();
            moved = true;
            return new GameUpdateResult(true, false, false);
        }
    }
    
    /**
     * Check if point collides with walls
     */
    private boolean isWallCollision(Point point) {
        return point.x < 0 || point.x >= COLUMNS || point.y < 0 || point.y >= ROWS;
    }
    
    /**
     * Check if point collides with snake body
     */
    private boolean isSelfCollision(Point point, boolean ateFood) {
        if (!snake.contains(point)) {
            return false;
        }
        // Allow collision with tail only if we're not eating (tail will move)
        Point tail = snake.peekLast();
        return !(point.equals(tail) && !ateFood);
    }
    
    /**
     * Place food at a random empty location
     */
    private void placeFood() {
        int attempts = 0;
        int maxAttempts = COLUMNS * ROWS * 2; // Prevent infinite loop
        
        while (attempts < maxAttempts) {
            int fx = random.nextInt(COLUMNS);
            int fy = random.nextInt(ROWS);
            Point p = new Point(fx, fy);
            
            if (!snake.contains(p)) {
                // Randomly select food type with weighted probability
                FoodType type = getRandomFoodType();
                food = new FoodItem(p, type);
                return;
            }
            attempts++;
        }
        
        // Fallback: if no empty space found, place at (0,0) if available
        Point fallback = new Point(0, 0);
        if (!snake.contains(fallback)) {
            food = new FoodItem(fallback, FoodType.BLUE);
        }
    }
    
    /**
     * Get random food type with weighted probability
     * Blue (common), Green (medium), Red (rare)
     */
    private FoodType getRandomFoodType() {
        int roll = random.nextInt(100);
        if (roll < 50) {
            return FoodType.BLUE; // 50% chance
        } else if (roll < 80) {
            return FoodType.GREEN; // 30% chance
        } else {
            return FoodType.RED; // 20% chance
        }
    }
    
    /**
     * Update high score if current score is higher
     */
    private void updateHighScore() {
        if (score > highScore) {
            highScore = score;
        }
    }
    
    // Getters for game state
    public Iterable<Point> getSnakeIterable() {
        return snake;
    }
    
    public Point getHead() {
        return snake.peekFirst();
    }
    
    public Direction getDirection() {
        return currentDirection;
    }
    
    public FoodItem getFood() {
        return food;
    }
    
    public int getScore() {
        return score;
    }
    
    public int getHighScore() {
        return highScore;
    }
    
    public int getFoodsEaten() {
        return foodsEaten;
    }
    
    public boolean isRunning() {
        return running;
    }
    
    public long getSpeed() {
        return speed;
    }
    
    public int getSnakeLength() {
        return snake.size();
    }
    
    // Helper classes
    public static class Point {
        public final int x;
        public final int y;
        
        public Point(int x, int y) {
            this.x = x;
            this.y = y;
        }
        
        public Point move(Direction d) {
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
        
        @Override
        public String toString() {
            return "(" + x + ", " + y + ")";
        }
    }
    
    public enum Direction {
        UP(0, -1), 
        DOWN(0, 1), 
        LEFT(-1, 0), 
        RIGHT(1, 0);
        
        public final int dx;
        public final int dy;
        
        Direction(int dx, int dy) {
            this.dx = dx;
            this.dy = dy;
        }
        
        public boolean isOpposite(Direction other) {
            return this.dx + other.dx == 0 && this.dy + other.dy == 0;
        }
    }
    
    public static class FoodItem {
        public final Point position;
        public final FoodType type;
        
        public FoodItem(Point position, FoodType type) {
            this.position = position;
            this.type = type;
        }
    }
    
    public enum FoodType {
        RED(30, 25),    // Highest score, largest size
        GREEN(20, 20),  // Medium score, medium size
        BLUE(10, 15);   // Lowest score, smallest size
        
        public final int points;
        public final int size; // size in pixels
        
        FoodType(int points, int size) {
            this.points = points;
            this.size = size;
        }
    }
    
    /**
     * Result of a game update tick
     */
    public static class GameUpdateResult {
        public final boolean updated;
        public final boolean foodEaten;
        public final boolean gameOver;
        
        public GameUpdateResult(boolean updated, boolean foodEaten, boolean gameOver) {
            this.updated = updated;
            this.foodEaten = foodEaten;
            this.gameOver = gameOver;
        }
    }

    /**
     * Custom snake body implementation (no Deque/LinkedList)
     * Stores segments from head (index 0) to tail (index size-1).
     */
    private static class SnakeBody implements Iterable<Point> {
        private final Point[] segments = new Point[COLUMNS * ROWS];
        private int size = 0;

        public void clear() {
            for (int i = 0; i < size; i++) {
                segments[i] = null;
            }
            size = 0;
        }

        public void addFirst(Point p) {
            if (size >= segments.length) return; // board is full
            // shift right
            for (int i = size; i > 0; i--) {
                segments[i] = segments[i - 1];
            }
            segments[0] = p;
            size++;
        }

        public void addLast(Point p) {
            if (size >= segments.length) return;
            segments[size++] = p;
        }

        public Point peekFirst() {
            return size == 0 ? null : segments[0];
        }

        public Point peekLast() {
            return size == 0 ? null : segments[size - 1];
        }

        public void removeLast() {
            if (size == 0) return;
            size--;
            segments[size] = null;
        }

        public boolean contains(Point p) {
            for (int i = 0; i < size; i++) {
                if (segments[i].equals(p)) return true;
            }
            return false;
        }

        public int size() {
            return size;
        }

        public boolean isEmpty() {
            return size == 0;
        }

        @Override
        public java.util.Iterator<Point> iterator() {
            return new java.util.Iterator<Point>() {
                private int index = 0;

                @Override
                public boolean hasNext() {
                    return index < size;
                }

                @Override
                public Point next() {
                    return segments[index++];
                }
            };
        }
    }
}