//console based snake game using linked list data structure
import java.util.Random;
import java.util.Scanner;

public class SnakeGameDSA {

    // Board config
    private static final int COLUMNS = 20;
    private static final int ROWS = 20;

    // Snake linked list
    private static class Node {
        Point point;
        Node next;
        Node(Point p) { this.point = p; this.next = null; }
    }

    private Node head;
    private Node tail;

    private Direction direction = Direction.RIGHT;
    private boolean running = false;
    private Point food;
    private int score = 0;
    private Random random = new Random();
    private Scanner scanner = new Scanner(System.in);

    private static class Point {
        int x, y;
        Point(int x, int y) { this.x = x; this.y = y; }
        Point move(Direction d) { return new Point(x + d.dx, y + d.dy); }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Point)) return false;
            Point p = (Point) o;
            return p.x == x && p.y == y;
        }
    }

    private enum Direction {
        UP(0, -1), DOWN(0, 1), LEFT(-1, 0), RIGHT(1, 0);
        final int dx, dy;
        Direction(int dx, int dy) { this.dx = dx; this.dy = dy; }
        boolean isOpposite(Direction other) { return this.dx + other.dx == 0 && this.dy + other.dy == 0; }
    }

    public SnakeGameDSA() {
        initGame();
    }

    private void initGame() {
        // Start snake with 3 segments
        head = new Node(new Point(COLUMNS / 2, ROWS / 2));
        Node second = new Node(new Point(COLUMNS / 2 - 1, ROWS / 2));
        Node third = new Node(new Point(COLUMNS / 2 - 2, ROWS / 2));
        head.next = second;
        second.next = third;
        tail = third;

        direction = Direction.RIGHT;
        score = 0;
        running = true;

        placeFood();
    }

    private void placeFood() {
        while (true) {
            int fx = random.nextInt(COLUMNS);
            int fy = random.nextInt(ROWS);
            Point p = new Point(fx, fy);
            if (!contains(p)) {
                food = p;
                break;
            }
        }
    }

    private boolean contains(Point p) {
        Node current = head;
        while (current != null) {
            if (current.point.equals(p)) return true;
            current = current.next;
        }
        return false;
    }

    private void changeDirection(Direction newDir) {
        if (!direction.isOpposite(newDir)) {
            direction = newDir;
        }
    }

    private void tick() {
        if (!running) return;

        Point newHeadPoint = head.point.move(direction);

        // Wall collision
        if (newHeadPoint.x < 0 || newHeadPoint.x >= COLUMNS || newHeadPoint.y < 0 || newHeadPoint.y >= ROWS) {
            running = false;
            return;
        }

        boolean eat = newHeadPoint.equals(food);

        // Self collision
        if (contains(newHeadPoint) && !(newHeadPoint.equals(tail.point) && !eat)) {
            running = false;
            return;
        }

        // Move head
        Node newHead = new Node(newHeadPoint);
        newHead.next = head;
        head = newHead;

        if (eat) {
            score += 10;
            placeFood();
        } else {
            // remove tail
            Node current = head;
            while (current.next != tail) {
                current = current.next;
            }
            current.next = null;
            tail = current;
        }
    }

    private void printBoard() {
    // Nice symbols
    final char EMPTY = ' ';
    final char FOOD_CHAR = '●';
    final char HEAD_CHAR = '◉';
    final char BODY_CHAR = '■';

    char[][] board = new char[ROWS][COLUMNS];

    // Fill with empty cells
    for (int y = 0; y < ROWS; y++) {
        for (int x = 0; x < COLUMNS; x++) {
            board[y][x] = EMPTY;
        }
    }

    // Place food
    board[food.y][food.x] = FOOD_CHAR;

    // Place snake
    Node current = head;
    boolean isHead = true;
    while (current != null) {
        Point p = current.point;
        board[p.y][p.x] = isHead ? HEAD_CHAR : BODY_CHAR;
        isHead = false;
        current = current.next;
    }

    // Top border
    System.out.println();
    System.out.print("  ");
    for (int x = 0; x < COLUMNS; x++) {
        System.out.print("─ ");
    }
    System.out.println();

    // Board rows with side borders
    for (int y = 0; y < ROWS; y++) {
        System.out.print("│ ");
        for (int x = 0; x < COLUMNS; x++) {
            System.out.print(board[y][x] + " ");
        }
        System.out.println("│");
    }

    // Bottom border
    System.out.print("  ");
    for (int x = 0; x < COLUMNS; x++) {
        System.out.print("─ ");
    }
    System.out.println();

    System.out.println("Score: " + score);
}


    public void run() {
        while (running) {
            printBoard();
            System.out.println("Enter direction (W/A/S/D): ");
            char input = scanner.nextLine().toUpperCase().charAt(0);
            switch (input) {
                case 'W' -> changeDirection(Direction.UP);
                case 'S' -> changeDirection(Direction.DOWN);
                case 'A' -> changeDirection(Direction.LEFT);
                case 'D' -> changeDirection(Direction.RIGHT);
            }
            tick();
            System.out.println();
        }

        System.out.println("Game Over! Final Score: " + score);
    }

    public static void main(String[] args) {
        SnakeGameDSA game = new SnakeGameDSA();
        game.run();
    }
}
