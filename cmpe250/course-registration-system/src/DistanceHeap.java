/** Indexed 4-heap of vertices, ordered by their tentative distances. */
final class DistanceHeap {
    private final int[] vertices, position, keys;
    private int[] dist;
    private int size;
    DistanceHeap(int n) { vertices = new int[n]; position = new int[n]; keys = new int[n]; }
    void reset(int[] distances) {
        dist = distances; size = 0;
        for (int i = 0; i < position.length; i++) position[i] = -1;
    }
    boolean empty() { return size == 0; }
    private void put(int i, int v, int key) { vertices[i] = v; keys[i] = key; position[v] = i; }
    void decreaseOrInsert(int v) {
        int hole = position[v], key = dist[v];
        if (hole < 0) hole = size++;
        // Four children per parent: the heap has fewer levels than a binary heap.
        while (hole > 0) {
            int parent = (hole - 1) / 4;
            int parentKey = keys[parent];
            if (parentKey <= key) break;
            put(hole, vertices[parent], parentKey); hole = parent;
        }
        put(hole, v, key);
    }
    int removeMin() {
        int result = vertices[0], v = vertices[--size], key = keys[size], hole = 0;
        if (size > 0) {
            while (hole * 4 + 1 < size) {
                int child = hole * 4 + 1;
                int end = Math.min(child + 4, size);
                int smallest = child;
                for (int j = child + 1; j < end; j++) {
                    if (keys[j] < keys[smallest]) smallest = j;
                }
                int childKey = keys[smallest];
                if (key <= childKey) break;
                put(hole, vertices[smallest], childKey); hole = smallest;
            }
            put(hole, v, key);
        }
        position[result] = -1;
        return result;
    }
}
