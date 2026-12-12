public class CircularQueue {
    private final int[] centers;
    private int front;
    private int size;

    public CircularQueue(int capacity) {
        centers = new int[capacity];
    }

    public void enqueue(int center) {
        if (size == centers.length) throw new IllegalStateException("Center queue full.");
        for (int i = 0; i < size; i++)
            if (centers[(front + i) % centers.length] == center)
                throw new IllegalArgumentException("Center already queued.");
        centers[(front + size++) % centers.length] = center;
    }

    public int peek() {
        if (size == 0) throw new IllegalStateException("No centers queued.");
        return centers[front];
    }

    public int dequeue() {
        int center = peek();
        front = (front + 1) % centers.length;
        size--;
        return center;
    }

    public void rotate() {
        int center = dequeue();
        centers[(front + size++) % centers.length] = center;
    }

    public String display() {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < size; i++) {
            if (i > 0) result.append(" -> ");
            result.append(Inventory.CENTERS[centers[(front + i) % centers.length]]);
        }
        return size == 0 ? "(empty)" : result.toString();
    }
}
