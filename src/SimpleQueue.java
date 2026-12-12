public class SimpleQueue<T> {
    private static class Node<T> {
        T data;
        Node<T> next;
        Node(T data) {
            this.data = data;
            next = null;
        }
    }
    private Node<T> front;
    private Node<T> rear;
    private int size;

    public SimpleQueue() {
        front = null;
        rear = null;
        size = 0;
    }

    public void enqueue(T data) {
        Node<T> newNode = new Node<>(data);
        if (isEmpty()) {
            front = newNode;
        } else {
            rear.next = newNode;
        }
        rear = newNode;
        size++;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public T dequeue() {
        if (isEmpty()) {
            return null;
        }
        T data = front.data;
        front = front.next;
        if (front == null) {
            rear = null;
        }
        size--;
        return data;
    }

    public T peek() {
        if (isEmpty()) {
            return null;
        }
        return front.data;
    }

    public int size() {
        return size;
    }

    public String display() {
        StringBuilder result = new StringBuilder();
        for (Node<T> node = front; node != null; node = node.next) {
            result.append(node.data).append('\n');
        }
        return isEmpty() ? "(empty)" : result.toString().trim();
    }
}
