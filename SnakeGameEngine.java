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
    private static final long INITIAL_SPEED = 150_000_000L; // initial speed
    private static final long MIN_SPEED = 40_000_000L;  // max speed
    private static final long SPEED_INCREMENT = 10_000_000L;  // speed increase per interval
    private static final int SPEED_UP_INTERVAL = 50; // increase speed every 50 points
    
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
        snake = new SnakeBody(); //consists of an internal array of Points representing snake segments
        // Start with 3 segments in center, facing right
        int startX = COLUMNS / 2; 
        int startY = ROWS / 2;
        snake.addFirst(new Point(startX, startY)); //add head
        snake.addLast(new Point(startX - 1, startY)); //add body 1 on left of head (center-1), columns
        snake.addLast(new Point(startX - 2, startY)); //add body 2 on left of body 1 (center-2), rows
        
        currentDirection = Direction.RIGHT; //initially facing right
        nextDirection = Direction.RIGHT;
        moved = true;
        score = 0;
        foodsEaten = 0;
        running = true;
        speed = INITIAL_SPEED; //lowest speed
        placeFood();
    }
    
    /**
     * Request a direction change
     * @param newDir the new direction
     */
    public void changeDirection(Direction newDir) { 
        if (!moved) 
            return; // Prevent multiple changes between ticks
        
        // Prevent reversing into itself
        if (currentDirection.isOpposite(newDir)) 
            return; //if right and tries to go left, return
        nextDirection = newDir;
        moved = false;
    }
    
    /**
     * Update game state (called each game tick)
     * @return GameUpdateResult containing the result of the update
     */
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

    // Compute new head position
    int newX = head.x + currentDirection.dx;
    int newY = head.y + currentDirection.dy;

    
    // If snake goes beyond left/right border, wrap horizontally
    if (newX < 0) {
        newX = COLUMNS - 1;
    } else if (newX >= COLUMNS) {
        newX = 0;
    }

    // If snake goes beyond top/bottom border, wrap vertically
    if (newY < 0) {
        newY = ROWS - 1;
    } else if (newY >= ROWS) {
        newY = 0;
    }

    Point newHead = new Point(newX, newY);

    // Check food collision
    boolean ateFood = food != null && newHead.equals(food.position);

    // Check self collision
    if (isSelfCollision(newHead, ateFood)) {
        running = false;
        updateHighScore();
        return new GameUpdateResult(false, false, true);
    }

    // Move snake (add new head)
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
    Point head = snake.peekFirst();

    // Compute new head position with wrap-around at borders
    
    // Horizontal wrap
    
    /**
     * Check if point collides with snake body
     */
    private boolean isSelfCollision(Point point, boolean ateFood) {
        if (!snake.contains(point)) { //if the snake does not contain the point, no collision
            return false;
        }
        // Allow collision with tail only if we're not eating (tail will move)
        Point tail = snake.peekLast();
        return !(point.equals(tail) && !ateFood); //return true when colliding with body except tail when not eating
    }
    
    /**
     * Place food at a random empty location
     */
    private void placeFood() {
        int attempts = 0; //keeps track of the attempts to find empty space
        int maxAttempts = COLUMNS * ROWS * 2; // Prevent infinite loop
        
        while (attempts < maxAttempts) {
            int fx = random.nextInt(COLUMNS); //fx represents columns
            int fy = random.nextInt(ROWS);  //fy represents rows
            Point p = new Point(fx, fy); 
            
            if (!snake.contains(p)) {
                // Randomly select food type with weighted probability
                FoodType type = getRandomFoodType(); //from blue,red and green
                food = new FoodItem(p, type);
                return;
            }
            attempts++;
        }
        
        // Fallback: if no empty space found, place at (0,0) if available
        Point fallback = new Point(0, 0); //runs only when attemps exceed maxAttempts
        if (!snake.contains(fallback)) {
            food = new FoodItem(fallback, FoodType.BLUE); //place blue food of lowest value and rapid no speed incrase 
        }
    }
    
    /**
     * Get random food type with weighted probability
     * Blue (common), Green (medium), Red (rare)
     */
    private FoodType getRandomFoodType() {
        int roll = random.nextInt(100); //probability of generating a random number between 0-99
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
    public Iterable<Point> getSnakeIterable() { //allows read-only access to snake body by UI, no add/remove can be done 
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
        public boolean equals(Object o) { //checks for self collision of snake body
            if (this == o) 
                return true;
            if (!(o instanceof Point)) 
                return false;
            Point p = (Point) o;
            return p.x == x && p.y == y;
        }
        
        @Override
        public int hashCode() { //if two objects are equal, they must have same hashcode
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
        public final boolean updated; // true if snake moved, false if game over
        public final boolean foodEaten;
        public final boolean gameOver;
        
        public GameUpdateResult(boolean updated, boolean foodEaten, boolean gameOver) {
            this.updated = updated;
            this.foodEaten = foodEaten;
            this.gameOver = gameOver;
        }
    }

    /**
     * Custom snake body implementation.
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

        public void addFirst(Point p) { //adds new head to the snake body
            if (size >= segments.length) 
                return; // board is full
            // shift right
            for (int i = size; i > 0; i--) {
                segments[i] = segments[i - 1]; //shift right
            }
            segments[0] = p; //new head at index 0
            size++;
        }

        public void addLast(Point p) {
            if (size >= segments.length) // board is full
                return;
            segments[size++] = p; //add new tail at the end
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

        public boolean contains(Point p) { //checks if the snake body contains the given point to prevent self collision
            for (int i = 0; i < size; i++) { //linear search used here
                if (segments[i].equals(p)) 
                    return true; //found the point in snake body to prevent self collision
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
            return new java.util.Iterator<Point>() { //iterator for snake body segments
                private int index = 0;

                @Override
                public boolean hasNext() { //checks if there is a next segment in the snake body
                    return index < size;
                }

                @Override
                public Point next() { //returns the next segment in the snake body
                    return segments[index++];
                }
            };
        }
    }
}