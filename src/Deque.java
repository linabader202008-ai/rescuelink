public class Deque<T> {
    private static class Node<T> {
        T data;
        Node<T> next;
        Node<T> previous;
        Node(T data) {
            this.data = data;
            next = null;
            previous = null;
        }
    }
    private Node<T> front;
    private Node<T> rear;
    private int size;

    public Deque() {
        front = null;
        rear = null;
        size = 0;
    }

    public void addFirst(T data) {
        Node<T> newNode = new Node<>(data);
        if (isEmpty()) {
            front = newNode;
            rear = newNode;
        } else {
            newNode.next = front;
            front.previous = newNode;
            front = newNode;
        }
        size++;
    }

    public void addEnd(T data) {
        Node<T> newNode = new Node<>(data);
        if (isEmpty()) {
            front = newNode;
            rear = newNode;
        } else {
            rear.next = newNode;
            newNode.previous = rear;
            rear = newNode;
        }
        size++;
    }

    public T deleteFirst() {
        if (isEmpty()) {
            return null;
        }
        T data = front.data;
        front = front.next;
        if (front == null) {
            rear = null;
        } else {
            front.previous = null;
        }
        size--;
        return data;
    }

    public T deleteEnd() {
        if (isEmpty()) {
            return null;
        }
        T data = rear.data;
        rear = rear.previous;
        if (rear == null) {
            front = null;
        } else {
            rear.next = null;
        }
        size--;
        return data;
    }

    public T peekEnd() {
        if (isEmpty()) {
            return null;
        }
        return rear.data;
    }

    public T peekFirst() {
        if (isEmpty()) {
            return null;
        }
        return front.data;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public String display() {
        StringBuilder result = new StringBuilder();
        for (Node<T> node = front; node != null; node = node.next) {
            result.append(node.data).append('\n');
        }
        return isEmpty() ? "(empty)" : result.toString().trim();
    }
}
