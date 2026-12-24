import java.io.BufferedWriter;
import java.io.IOException;

final class Output {
    private final BufferedWriter writer;

    Output(BufferedWriter writer) {
        this.writer = writer;
    }

    void write(String text) throws IOException {
        writer.write(text);
    }

    void write(char character) throws IOException {
        writer.write(character);
    }

    void write(long value) throws IOException {
        writer.write(Long.toString(value));
    }

    void line(String text) throws IOException {
        writer.write(text);
        writer.write('\n');
    }
}
