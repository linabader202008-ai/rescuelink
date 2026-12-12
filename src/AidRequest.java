public record AidRequest(int id, int beneficiary, int item, int amount, int priority) {
    public String toString() {
        return "R" + id + " | ID " + beneficiary + " | " + amount + " x "
                + Inventory.ITEMS[item] + " | " + switch (priority) {
                    case 1 -> "Critical";
                    case 2 -> "High";
                    default -> "Normal";
                };
    }
}
