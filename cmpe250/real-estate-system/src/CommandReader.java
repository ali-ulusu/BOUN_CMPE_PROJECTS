final class CommandReader {
    private final String line;
    private int position;

    CommandReader(String line) {
        this.line = line;
    }

    String next() {
        while (position < line.length() && line.charAt(position) <= ' ') {
            position++;
        }
        int start = position;
        while (position < line.length() && line.charAt(position) > ' ') {
            position++;
        }
        return line.substring(start, position);
    }

    int nextInt() {
        return (int) Long.parseLong(next());
    }
}
