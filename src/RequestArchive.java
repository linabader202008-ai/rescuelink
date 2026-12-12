public class RequestArchive {
    private static class Node {
        Delivery data;
        Node next;
        Node(Delivery data, Node next) {
            this.data = data;
            this.next = next;
        }
    }

    private Node head;

    public void add(Delivery delivery) {
        head = new Node(delivery, head);
    }

    public Delivery find(int id) {
        for (Node p = head; p != null; p = p.next)
            if (p.data.request().id() == id) return p.data;
        return null;
    }

    public void delete(int id) {
        Node previous = null;
        Node current = head;
        while (current != null && current.data.request().id() != id) {
            previous = current;
            current = current.next;
        }
        if (current == null) throw new IllegalArgumentException("Request not archived.");
        if (previous == null) head = current.next;
        else previous.next = current.next;
    }

    public String display() {
        StringBuilder result = new StringBuilder();
        for (Node p = head; p != null; p = p.next) result.append(p.data).append('\n');
        return head == null ? "(empty)" : result.toString().trim();
    }
}
