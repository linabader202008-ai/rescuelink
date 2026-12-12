public class PriorityQueue<T> {
    private static class Node<T> {
        T data;
        Node<T> next;
        int pri;
        Node(T data, int pri) {
            this.pri = pri;
            this.data = data;
            next = null;
        }
    }
    private int size;
    private Node<T> head;

    public PriorityQueue() {
        head = null;
        size = 0;
    }

    public void add(T data, int pri) {
        Node<T> newNode = new Node<>(data, pri);
        if (isEmpty() || head.pri > pri) {
            newNode.next = head;
            head = newNode;
        } else {
            Node<T> current = head;
            while (current.next != null && current.next.pri <= pri) {
                current = current.next;
            }
            newNode.next = current.next;
            current.next = newNode;
        }
        size++;
    }

    public T poll() {
        if (isEmpty()) {
            return null;
        }
        T data = head.data;
        head = head.next;
        size--;
        return data;
    }

    public T peek() {
        if (isEmpty()) {
            return null;
        }
        return head.data;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    public String display() {
        StringBuilder result = new StringBuilder();
        for (Node<T> node = head; node != null; node = node.next) {
            result.append(node.data).append('\n');
        }
        return isEmpty() ? "(empty)" : result.toString().trim();
    }
}
