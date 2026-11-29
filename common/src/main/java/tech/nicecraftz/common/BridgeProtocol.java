package tech.nicecraftz.common;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.UTFDataFormatException;
import java.io.UncheckedIOException;

/**
 * Wire format of the backend → proxy plugin message: a single {@link DataOutputStream#writeUTF} string.
 */
public final class BridgeProtocol {
    public static final String CHANNEL = "grimbridge:msg";

    private BridgeProtocol() {
    }

    public static byte[] encode(String command) {
        var bytes = new ByteArrayOutputStream();
        try (var out = new DataOutputStream(bytes)) {
            out.writeUTF(command);
        } catch (UTFDataFormatException e) {
            throw new IllegalArgumentException("Command is too long to send to the proxy", e);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return bytes.toByteArray();
    }

    public static String decode(byte[] data) throws IOException {
        try (var in = new DataInputStream(new ByteArrayInputStream(data))) {
            String command = in.readUTF();
            if (in.available() > 0) {
                throw new IOException("Unexpected bytes after the command");
            }
            return command;
        }
    }
}
