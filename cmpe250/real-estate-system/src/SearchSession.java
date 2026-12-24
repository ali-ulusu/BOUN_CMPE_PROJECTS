final class SearchSession {
    final String id;
    final House[] results;
    final long[] versions;
    SearchSession next;

    SearchSession(String id, int count) {
        this.id = id;
        results = new House[count];
        versions = new long[count];
    }
}
