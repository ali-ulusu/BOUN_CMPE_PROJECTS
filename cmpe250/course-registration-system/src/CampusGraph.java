/** Static undirected weighted graph, stored as adjacency lists in primitive arrays. */
final class CampusGraph {
    static final int INF = 1_000_000_000;
    private final StringHashTable<Integer> nodes = new StringHashTable<>();
    private int[] head = new int[16], to = new int[32], weight = new int[32], next = new int[32];
    private int n, edges;
    private int[] component, offset, indexByNode;
    private DistanceHeap heap;
    private int[][] rows;
    private int[] sourceAt, slotOf, older, newer;
    private int oldest = -1, newest = -1, used;
    int node(String name) {
        Integer id = nodes.get(name); return id == null ? -1 : id;
    }
    private int addNode(String name) {
        int id = node(name);
        if (id >= 0) return id;
        if (n == head.length) head = grow(head);
        head[n] = -1; nodes.insert(name, n); return n++;
    }
    private static int[] grow(int[] a) {
        int[] b = new int[a.length * 2]; System.arraycopy(a, 0, b, 0, a.length); return b;
    }
    private void edge(int a, int b, int w) {
        if (edges == to.length) { to = grow(to); weight = grow(weight); next = grow(next); }
        to[edges] = b; weight[edges] = w; next[edges] = head[a]; head[a] = edges++;
    }
    void addPath(String a, String b, int w) {
        int u = addNode(a), v = addNode(b); edge(u,v,w); edge(v,u,w);
    }
    // BFS labels components once, so disconnected queries never run Dijkstra.
    void finish() {
        component = new int[n]; int[] queue = new int[n]; int label = 0;
        int first = 0, last = 0;
        for (int i = 0; i < n; i++) {
            if (component[i] != 0) continue;
            component[i] = ++label; queue[last++] = i;
            while (first < last) {
                int u = queue[first++];
                for (int e = head[u]; e >= 0; e = next[e]) {
                    int v = to[e];
                    if (component[v] == 0) { component[v] = label; queue[last++] = v; }
                }
            }
        }
        // Pack each vertex's adjacency list into consecutive array cells.
        // This keeps the same graph representation but improves repeated traversal locality.
        // Number vertices in BFS order, putting nearby vertices close in memory.
        indexByNode = new int[n];
        for (int i = 0; i < n; i++) indexByNode[queue[i]] = i;
        offset = new int[n + 1];
        int[] packedTo = new int[edges], packedWeight = new int[edges];
        int k = 0;
        for (int i = 0; i < n; i++) {
            int u = queue[i];
            offset[i] = k;
            for (int e = head[u]; e >= 0; e = next[e]) {
                packedTo[k] = indexByNode[to[e]]; packedWeight[k++] = weight[e];
            }
        }
        offset[n] = k;
        to = packedTo; weight = packedWeight; head = null; next = null;
        heap = new DistanceHeap(n);
        int cap = n == 0 ? 0 : Math.min(n, Math.max(1, (48 * 1024 * 1024) / (4*n)));
        rows = new int[cap][]; sourceAt = new int[cap]; slotOf = new int[n];
        older = new int[cap]; newer = new int[cap];
        for (int i = 0; i < n; i++) slotOf[i] = -1;
        for (int i = 0; i < cap; i++) { older[i] = -1; newer[i] = -1; }
    }
    private void unlink(int s) {
        int a = older[s], b = newer[s];
        if (a < 0) oldest = b; else newer[a] = b;
        if (b < 0) newest = a; else older[b] = a;
    }
    private void append(int s) {
        older[s] = newest; newer[s] = -1;
        if (newest < 0) oldest = s; else newer[newest] = s;
        newest = s;
    }
    private void touch(int s) { if (s != newest) { unlink(s); append(s); } }
    int distance(int a, int b) {
        if (a < 0 || b < 0 || component[a] != component[b]) return INF;
        if (a == b) return 0;
        a = indexByNode[a]; b = indexByNode[b];
        int s = slotOf[a];
        if (s >= 0) { touch(s); return rows[s][b]; }
        s = slotOf[b];
        if (s >= 0) { touch(s); return rows[s][a]; }
        if (used < rows.length) { s = used++; rows[s] = new int[n]; }
        else { s = oldest; unlink(s); slotOf[sourceAt[s]] = -1; }
        dijkstra(a, rows[s]); slotOf[a] = s; sourceAt[s] = a; append(s);
        return rows[s][b];
    }
    // Standard single-source Dijkstra. Positive edge weights make each extracted minimum final.
    private void dijkstra(int source, int[] dist) {
        for (int i = 0; i < n; i++) dist[i] = INF;
        heap.reset(dist); dist[source] = 0; heap.decreaseOrInsert(source);
        while (!heap.empty()) {
            int u = heap.removeMin(), d = dist[u];
            for (int e = offset[u]; e < offset[u + 1]; e++) {
                int v = to[e], candidate = d + weight[e];
                if (candidate < dist[v]) { dist[v] = candidate; heap.decreaseOrInsert(v); }
            }
        }
    }
}
