public class Bag<T> {
    private Object[] items;
    private int size;
    private int capacity;

    public Bag(int capacity) {
        this.capacity = capacity;
        this.items = new Object[capacity];
        this.size = 0;
    }

    public void add(T item) {
        if (size < capacity) {
            this.items[size] = item;
            size++;
        } else {
            throw new IllegalStateException("Tag bag is full.");
        }
    }

    public boolean contains(T item) {
        return indexOf(item) >= 0;
    }

    public int frequencyOf(T item) {
        int frequency = 0;
        if (size > 0) {
            for (int i = 0; i < size; i++) {
                if (java.util.Objects.equals(items[i], item)) {
                    frequency++;
                }
            }
        }
        return frequency;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return this.size;
    }

    public void remove(T item) {
        int index = indexOf(item);
        if (index < 0) throw new IllegalArgumentException("Tag not found.");
        for (int i = index; i < size - 1; i++) items[i] = items[i + 1];
        items[--size] = null;
    }

    public String display() {
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < size; i++) result.append(items[i]).append(' ');
        return isEmpty() ? "(empty)" : result.toString().trim();
    }

    public int indexOf(T item) {
        for (int i = 0; i < size; i++) {
            if (java.util.Objects.equals(items[i], item)) {
                return i;
            }
        }
        return -1;
    }
}
