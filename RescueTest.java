public class RescueTest {
    private static int checks;

    private static void check(boolean ok) {
        if (!ok) throw new AssertionError("Failed check " + (checks + 1));
        checks++;
    }

    private static void rejects(Runnable action) {
        try {
            action.run();
            throw new AssertionError("Expected rejection at check " + (checks + 1));
        } catch (IllegalStateException | IllegalArgumentException expected) {
            checks++;
        }
    }

    public static void main(String[] args) {
        RescueService app = new RescueService();
        for (int id : new int[]{100, 50, 150, 25, 75, 125, 175})
            app.register(new Beneficiary(id, "Demo " + id, "North", "-", 3));
        check(app.people.search(75).name().equals("Demo 75"));
        check(app.people.traverse(1).equals("25 50 75 100 125 150 175"));
        check(app.people.traverse(2).equals("100 50 25 75 150 125 175"));
        check(app.people.traverse(3).equals("25 75 50 125 175 150 100"));
        rejects(() -> app.register(app.people.search(75)));
        rejects(() -> app.request(999, 0, 1, 3));
        rejects(() -> app.load(true));
        rejects(() -> app.deliver(false));
        app.request(100, 0, 5, 3);
        app.request(50, 1, 3, 3);
        app.request(75, 1, 1, 2);
        app.request(25, 2, 31, 1);
        app.request(125, 2, 2, 1);
        check(app.nextRequest().id() == 504);
        app.load(true);
        rejects(() -> app.deliver(true));
        app.volunteers.add(new Volunteer(1, "Mira"));
        app.volunteers.add(new Volunteer(2, "Sam"));
        rejects(() -> app.volunteers.add(new Volunteer(1, "Duplicate")));
        rejects(() -> app.deliver(true));
        check(app.packages.size() == 1 && app.turns.peek() == 0 && app.volunteers.peek().id() == 1);
        check(app.inventory.total(2) == 100 && app.archive.find(504) == null);
        app.inventory.change(0, 2, 1);
        app.deliver(true);
        check(app.inventory.total(2) == 70 && app.archive.find(504).center().equals("North"));
        check(app.turns.peek() == 1 && app.volunteers.peek().id() == 2);
        for (int id : new int[]{505, 503, 501, 502}) {
            check(app.nextRequest().id() == id);
            app.load(false);
        }
        check(app.packages.peekFirst().id() == 505 && app.packages.peekEnd().id() == 502);
        app.deliver(true);
        check(app.volunteers.peek().id() == 1);
        app.deliver(true);
        check(app.turns.peek() == 0);
        app.deliver(true);
        app.deliver(false);
        check(app.archive.find(501).center().equals("North"));
        check(app.archive.find(502).center().equals("South"));
        check(app.history.peek().contains("R502") && app.history.pop().contains("R502"));
        app.archive.delete(504);
        app.archive.delete(502);
        check(app.archive.find(504) == null && app.archive.find(501) != null);
        rejects(() -> app.archive.delete(999));
        rejects(() -> app.turns.enqueue(0));
        int center = app.turns.dequeue();
        app.turns.enqueue(center);
        check(app.turns.display().equals("North -> South -> Central"));
        for (int i = 0; i < 3; i++) app.turns.dequeue();
        rejects(() -> app.turns.dequeue());
        Bag<String> tags = new Bag<>(1);
        tags.add("Water");
        rejects(() -> tags.add("Food"));
        check(tags.contains(new String("Water")));
        tags.remove("Water");
        check(tags.isEmpty());
        rejects(() -> tags.remove("Water"));
        rejects(() -> app.inventory.change(0, 0, Integer.MAX_VALUE));
        check(new Stack<String>().pop() == null);
        check(app.normal.dequeue() == null && app.urgent.poll() == null);
        check(app.packages.deleteEnd() == null && app.packages.deleteFirst() == null);
        System.out.println("Passed " + checks + " checks.");
    }
}
