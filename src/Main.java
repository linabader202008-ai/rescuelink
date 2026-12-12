import java.util.Scanner;

public class Main {
    private final Scanner input = new Scanner(System.in);
    private final RescueService app = new RescueService();
    private static final String[] MENUS = {
        "Beneficiaries|Aid requests|Inventory|Distribution|Volunteers|History|Reports",
        "Register|Search|List records|Inorder|Preorder|Postorder",
        "New request|Next to load|Pending requests|Archive|Find archived ID|Delete archived ID",
        "Stock|Adjust stock (+/-)|List tags|Add tag|Find tag|Remove tag",
        "Center turns|Enqueue center|Remove next center|Rotate centers|Load front|Load rear|Deliver front|Deliver rear|Packages",
        "Register|Rotation|Advance volunteer",
        "Latest|All recent operations|Pop latest log entry",
        "Inventory|Pending requests|Delivered requests|Full report"
    };

    public static void main(String[] args) {
        new Main().run();
    }

    private String read(String label) {
        while (true) {
            System.out.print(label + ": ");
            if (!input.hasNextLine()) throw new java.util.NoSuchElementException();
            String value = input.nextLine().trim();
            if (!value.isEmpty()) return value;
            System.out.println("Enter a non-empty value.");
        }
    }

    private int number(String label, int min, int max) {
        while (true) {
            try {
                int value = Integer.parseInt(read(label));
                if (value >= min && value <= max) return value;
            } catch (NumberFormatException ignored) {
                // Repeat the same prompt after invalid input.
            }
            System.out.println("Enter an integer from " + min + " to " + max + ".");
        }
    }

    private int positive(String label) { return number(label, 1, Integer.MAX_VALUE); }

    private int choose(String[] options) {
        for (int i = 0; i < options.length; i++) System.out.println((i + 1) + ". " + options[i]);
        return number("Select", 1, options.length) - 1;
    }

    private void run() {
        int module = 0;
        try {
            while (true) {
                String[] options = MENUS[module].split("[|]");
                System.out.println("\n=== " + (module == 0 ? "RESCUELINK" : MENUS[0].split("[|]")[module - 1]) + " ===");
                for (int i = 0; i < options.length; i++) System.out.println((i + 1) + ". " + options[i]);
                System.out.println(module == 0 ? "0. Exit" : "0. Back");
                int choice = number("Choice", 0, options.length);
                if (module == 0 && choice == 0) break;
                if (module == 0 || choice == 0) {
                    module = choice;
                    continue;
                }
                try {
                    Object result = action(module, choice);
                    System.out.println(result == null ? "Empty or not found." : result);
                } catch (IllegalArgumentException | IllegalStateException e) {
                    System.out.println(e.getMessage());
                }
            }
        } catch (java.util.NoSuchElementException end) {
            System.out.println("End of input.");
        }
        System.out.println("Goodbye.");
    }

    private Object action(int module, int choice) {
        return switch (module) {
            case 1 -> switch (choice) {
                case 1 -> app.register(new Beneficiary(positive("ID"), read("Name"), read("Area"),
                        read("Phone or -"), positive("Family size")));
                case 2 -> app.people.search(positive("ID"));
                case 3 -> app.people.traverse(4);
                default -> app.people.traverse(choice - 3);
            };
            case 2 -> switch (choice) {
                case 1 -> app.request(positive("Beneficiary ID"), choose(Inventory.ITEMS),
                        positive("Quantity"), number("1 Critical, 2 High, 3 Normal", 1, 3));
                case 2 -> app.nextRequest();
                case 3 -> app.pending();
                case 4 -> app.archive.display();
                case 5 -> app.archive.find(positive("Request number without R"));
                default -> {
                    int id = positive("Request number without R");
                    app.archive.delete(id);
                    yield app.log("Deleted archive entry R" + id);
                }
            };
            case 3 -> inventory(choice);
            case 4 -> distribution(choice);
            case 5 -> switch (choice) {
                case 1 -> {
                    Volunteer person = new Volunteer(positive("Volunteer ID"), read("Name"));
                    app.volunteers.add(person);
                    yield app.log("Registered volunteer " + person.id());
                }
                case 2 -> app.volunteers.display();
                default -> app.log("Advanced past " + app.volunteers.next().name());
            };
            case 6 -> switch (choice) {
                case 1 -> app.history.peek();
                case 2 -> app.history.display();
                default -> app.history.pop();
            };
            default -> switch (choice) {
                case 1 -> app.inventory.display();
                case 2 -> app.pending();
                case 3 -> app.archive.display();
                default -> app.inventory.display() + "\n" + app.pending() + "\nDelivered\n" + app.archive.display();
            };
        };
    }

    private String inventory(int choice) {
        if (choice == 1) return app.inventory.display();
        if (choice == 2) {
            int center = choose(Inventory.CENTERS);
            int item = choose(Inventory.ITEMS);
            int delta = number("Signed adjustment", -Integer.MAX_VALUE, Integer.MAX_VALUE);
            app.inventory.change(center, item, delta);
            return app.log(Inventory.CENTERS[center] + " " + Inventory.ITEMS[item] + " adjustment " + delta);
        }
        if (choice == 3) return app.tags.display();
        String tag = read("Tag (case sensitive)");
        if (choice == 5) return app.tags.contains(tag) ? "Found" : "Not found";
        if (choice == 4) app.tags.add(tag);
        else app.tags.remove(tag);
        return app.log((choice == 4 ? "Added " : "Removed ") + tag);
    }

    private String distribution(int choice) {
        return switch (choice) {
            case 1 -> app.turns.display();
            case 2 -> {
                app.turns.enqueue(choose(Inventory.CENTERS));
                yield app.log("Turns: " + app.turns.display());
            }
            case 3 -> app.log("Removed " + Inventory.CENTERS[app.turns.dequeue()]);
            case 4 -> {
                app.turns.rotate();
                yield app.log("Turns: " + app.turns.display());
            }
            case 5, 6 -> app.load(choice == 5);
            case 7, 8 -> app.deliver(choice == 7);
            default -> app.packages.display();
        };
    }
}
