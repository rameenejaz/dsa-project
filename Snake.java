//file number 2
import java.util.LinkedList;

public class Snake {

    private LinkedList<SnakeSegment> body = new LinkedList<>();

    public Snake(int startRow, int startCol) {
        body.add(new SnakeSegment(startRow, startCol));
    }

    public LinkedList<SnakeSegment> getBody() {
        return body;
    }

    public SnakeSegment getHead() {
        return body.getFirst();
    }

    public void move(int newRow, int newCol, boolean grow) {
        body.addFirst(new SnakeSegment(newRow, newCol));
        if (!grow) {
            body.removeLast();
        }
    }

    public boolean hitsItself(int r, int c) {
        for (int i = 1; i < body.size(); i++) {
            if (body.get(i).row == r && body.get(i).col == c) return true;
        }
        return false;
    }
}
