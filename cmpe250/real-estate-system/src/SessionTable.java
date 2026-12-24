final class SessionTable {
    private SearchSession[] buckets = new SearchSession[16];
    private int count;

    SearchSession get(String id) {
        int index = Hashing.index(id, buckets.length);
        for (SearchSession session = buckets[index]; session != null; session = session.next) {
            if (session.id.equals(id)) {
                return session;
            }
        }
        return null;
    }

    void add(SearchSession session) {
        if (count >= buckets.length * 3 / 4) {
            grow();
        }
        int index = Hashing.index(session.id, buckets.length);
        session.next = buckets[index];
        buckets[index] = session;
        count++;
    }

    boolean remove(String id) {
        int index = Hashing.index(id, buckets.length);
        SearchSession previous = null;
        SearchSession session = buckets[index];
        while (session != null) {
            if (session.id.equals(id)) {
                if (previous == null) {
                    buckets[index] = session.next;
                } else {
                    previous.next = session.next;
                }
                session.next = null;
                count--;
                return true;
            }
            previous = session;
            session = session.next;
        }
        return false;
    }

    private void grow() {
        SearchSession[] larger = new SearchSession[buckets.length * 2];
        for (int i = 0; i < buckets.length; i++) {
            SearchSession session = buckets[i];
            while (session != null) {
                SearchSession next = session.next;
                int index = Hashing.index(session.id, larger.length);
                session.next = larger[index];
                larger[index] = session;
                session = next;
            }
        }
        buckets = larger;
    }
}
