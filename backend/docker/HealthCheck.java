import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;

/** Checks whether the backend is accepting TCP connections, without requiring a shell. */
public final class HealthCheck {
    private HealthCheck() {}

    public static void main(String[] args) throws IOException {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress("127.0.0.1", 8080), 2000);
        }
    }
}
