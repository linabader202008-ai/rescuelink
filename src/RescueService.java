public class RescueService {
    final BinarySearchTree people = new BinarySearchTree();
    final SimpleQueue<AidRequest> normal = new SimpleQueue<>();
    final PriorityQueue<AidRequest> urgent = new PriorityQueue<>();
    final Deque<AidRequest> packages = new Deque<>();
    final RequestArchive archive = new RequestArchive();
    final Stack<String> history = new Stack<>();
    final CircularQueue turns = new CircularQueue(Inventory.CENTERS.length);
    final VolunteerRing volunteers = new VolunteerRing();
    final Bag<String> tags = new Bag<>(12);
    final Inventory inventory = new Inventory();
    private int nextId = 501;

    public RescueService() {
        for (String item : Inventory.ITEMS) tags.add(item);
        for (int i = 0; i < Inventory.CENTERS.length; i++) turns.enqueue(i);
    }

    String log(String message) {
        history.push(message);
        return message;
    }

    String register(Beneficiary person) {
        if (people.search(person.id()) != null) throw new IllegalArgumentException("Duplicate beneficiary ID.");
        people.insert(person);
        return log("Registered beneficiary " + person.id());
    }

    String request(int id, int item, int quantity, int priority) {
        if (people.search(id) == null) throw new IllegalArgumentException("Unknown beneficiary.");
        if (item < 0 || item >= Inventory.ITEMS.length || quantity < 1 || priority < 1 || priority > 3)
            throw new IllegalArgumentException("Invalid request.");
        AidRequest r = new AidRequest(nextId++, id, item, quantity, priority);
        if (priority == 3) normal.enqueue(r);
        else urgent.add(r, priority);
        return log("Queued " + r);
    }

    AidRequest nextRequest() {
        return urgent.isEmpty() ? normal.peek() : urgent.peek();
    }

    String load(boolean front) {
        if (nextRequest() == null) throw new IllegalStateException("No requests waiting.");
        AidRequest r = urgent.isEmpty() ? normal.dequeue() : urgent.poll();
        if (front) packages.addFirst(r);
        else packages.addEnd(r);
        return log("Loaded " + r);
    }

    String deliver(boolean front) {
        AidRequest r = front ? packages.peekFirst() : packages.peekEnd();
        if (r == null) throw new IllegalStateException("No packages loaded.");
        int center = turns.peek();
        Volunteer person = volunteers.peek();
        // Validate stock before advancing either rotation or removing the package.
        inventory.change(center, r.item(), -r.amount());
        if (front) packages.deleteFirst();
        else packages.deleteEnd();
        archive.add(new Delivery(r, Inventory.CENTERS[center], person));
        turns.rotate();
        volunteers.next();
        return log("Delivered R" + r.id() + " at " + Inventory.CENTERS[center] + " by " + person.name());
    }

    String pending() {
        return "Emergency\n" + urgent.display() + "\nNormal\n" + normal.display()
                + "\nLoaded\n" + packages.display();
    }
}
