final class Hashing {
    private Hashing() {
    }

    static int index(String key, int capacity) {
        long hash = 0;
        for (int i = 0; i < key.length(); i++) {
            hash = (31 * hash + key.charAt(i)) % capacity;
        }
        return (int) hash;
    }
}
