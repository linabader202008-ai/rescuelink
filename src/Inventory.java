public class Inventory {
    static final String[] CENTERS = {"North", "South", "Central"};
    static final String[] ITEMS = {"Water", "Food", "Medical", "Shelter", "Clothing"};
    private final int[][] stock = {{100,80,30,12,20}, {70,60,20,10,15}, {120,90,50,18,30}};
    private final int[] totals = new int[ITEMS.length];

    public Inventory() {
        for (int[] row : stock)
            for (int i = 0; i < totals.length; i++) totals[i] += row[i];
    }

    public int total(int item) { return totals[item]; }

    public void change(int center, int item, int delta) {
        long value = (long) stock[center][item] + delta;
        if (value < 0) throw new IllegalStateException("Insufficient stock. Restock or rotate centers.");
        if ((long) totals[item] + delta > Integer.MAX_VALUE)
            throw new IllegalArgumentException("Quantity too large.");
        stock[center][item] += delta;
        totals[item] += delta;
    }

    public String display() {
        StringBuilder result = new StringBuilder(String.format("%-12s", "Center"));
        for (String item : ITEMS) result.append(String.format("%12s", item));
        for (int i = 0; i <= CENTERS.length; i++) {
            boolean last = i == CENTERS.length;
            result.append(String.format("%n%-12s", last ? "Total" : CENTERS[i]));
            for (int value : last ? totals : stock[i]) result.append(String.format("%12d", value));
        }
        return result.toString();
    }
}
