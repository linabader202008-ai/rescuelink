public class VolunteerRing {
    private static class Node {
        Volunteer data;
        Node next;
        Node(Volunteer data) { this.data = data; }
    }

    // The node after tail is always next on duty.
    private Node tail;

    public void add(Volunteer person) {
        Node node = new Node(person);
        if (tail == null) node.next = node;
        else {
            Node p = tail;
            do {
                if (p.data.id() == person.id()) throw new IllegalArgumentException("Duplicate volunteer ID.");
                p = p.next;
            } while (p != tail);
            node.next = tail.next;
            tail.next = node;
        }
        tail = node;
    }

    public Volunteer peek() {
        if (tail == null) throw new IllegalStateException("Register a volunteer first.");
        return tail.next.data;
    }

    public Volunteer next() {
        Volunteer person = peek();
        tail = tail.next;
        return person;
    }

    public String display() {
        if (tail == null) return "(empty)";
        StringBuilder result = new StringBuilder();
        Node p = tail.next;
        do {
            result.append(p.data).append('\n');
            p = p.next;
        } while (p != tail.next);
        return result.toString().trim();
    }
}
