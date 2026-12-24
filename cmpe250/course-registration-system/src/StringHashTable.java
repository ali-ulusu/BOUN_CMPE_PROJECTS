/** Separate-chaining hash table for string keys. */
final class StringHashTable<T> {
    private static final class Entry<T> {
        final String key;
        final T value;
        Entry<T> next;
        Entry(String key, T value, Entry<T> next) {
            this.key = key; this.value = value; this.next = next;
        }
    }
    private Entry<T>[] buckets;
    private int size;
    @SuppressWarnings("unchecked")
    StringHashTable() { buckets = (Entry<T>[]) new Entry<?>[16]; }
    private int index(String key) {
        int h = 0;
        for (int i = 0; i < key.length(); i++) h = 31 * h + key.charAt(i);
        return (h ^ (h >>> 16)) & (buckets.length - 1);
    }
    T get(String key) {
        for (Entry<T> e = buckets[index(key)]; e != null; e = e.next)
            if (e.key.equals(key)) return e.value;
        return null;
    }
    // Caller has already checked that the key is absent.
    void insert(String key, T value) {
        if (size >= buckets.length * 3 / 4) grow();
        int i = index(key);
        buckets[i] = new Entry<>(key, value, buckets[i]);
        size++;
    }
    @SuppressWarnings("unchecked")
    private void grow() {
        Entry<T>[] old = buckets;
        buckets = (Entry<T>[]) new Entry<?>[old.length * 2];
        for (Entry<T> e : old) {
            while (e != null) {
                Entry<T> next = e.next;
                int i = index(e.key);
                e.next = buckets[i]; buckets[i] = e; e = next;
            }
        }
    }
}
