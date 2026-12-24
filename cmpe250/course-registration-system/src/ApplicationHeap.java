/** Indexed binary heap: strongest-first for waiting, weakest-first for enrolled. */
final class ApplicationHeap {
    private Application[] items = new Application[0];
    private int size;
    private final boolean strongestFirst;
    ApplicationHeap(boolean strongestFirst) { this.strongestFirst = strongestFirst; }
    int size() { return size; }
    Application peek() { return items[0]; }
    private boolean before(Application a, Application b) {
        int c = Application.compare(a, b);
        return strongestFirst ? c < 0 : c > 0;
    }
    private void put(int index, Application application) {
        items[index] = application;
        application.heapIndex = index;
    }
    void insert(Application a) {
        if (size == items.length) {
            Application[] grown = new Application[Math.max(2, size * 2)];
            System.arraycopy(items, 0, grown, 0, size);
            items = grown;
        }
        up(size++, a);
    }
    private void up(int hole, Application a) {
        while (hole > 0) {
            int parent = (hole - 1) / 2;
            if (!before(a, items[parent])) break;
            put(hole, items[parent]); hole = parent;
        }
        put(hole, a);
    }
    private void down(int hole, Application a) {
        while (hole * 2 + 1 < size) {
            int child = hole * 2 + 1;
            if (child + 1 < size && before(items[child + 1], items[child])) child++;
            if (!before(items[child], a)) break;
            put(hole, items[child]); hole = child;
        }
        put(hole, a);
    }
    Application removeRoot() { return removeAt(0); }
    // Move the last element into the hole and restore heap order in either direction.
    Application removeAt(int index) {
        Application removed = items[index];
        Application last = items[--size];
        items[size] = null;
        if (index < size) {
            if (index > 0 && before(last, items[(index - 1) / 2])) up(index, last);
            else down(index, last);
        }
        removed.heapIndex = -1;
        return removed;
    }
    Application[] snapshot() {
        Application[] copy = new Application[size];
        System.arraycopy(items, 0, copy, 0, size);
        return copy;
    }
}
