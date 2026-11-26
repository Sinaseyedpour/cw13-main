package webserver;

import lombok.Getter;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public class LineReader {
    private final InputStream in;
    private final byte[] buffer = new byte[1];
    private int position = 0;
    @Getter
    private int available = 0;

    public LineReader(InputStream in) {
        this.in = in;
    }

    public String readLine() throws IOException {
        ByteArrayOutputStream line = new ByteArrayOutputStream();
        boolean gotNewline = false;

        while (!gotNewline) {

            if (position >= available) {
                available = in.read(buffer);
                if (available <= 0) {
                    break;
                }
                position = 0;
            }

            for (int i = position; i < available; i++) {
                if (buffer[i] == '\n') {
                    line.write(buffer, position, i - position);
                    position = i + 1;
                    gotNewline = true;
                    break;
                }
            }

            if (!gotNewline) {
                line.write(buffer, position, available - position);
                position = available;
            }
        }

        if (line.size() == 0 && !gotNewline) {
            return null;
        }

        byte[] bytes = line.toByteArray();
        if (bytes.length > 0 && bytes[bytes.length - 1] == '\r') {
            return new String(bytes, 0, bytes.length - 1, StandardCharsets.UTF_8);
        }
        return new String(bytes, StandardCharsets.UTF_8);
    }
}