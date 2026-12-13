package com.yatri.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.yatri.app.api.ApiClient;
import com.yatri.app.api.ApiException;
import com.yatri.app.model.Trip;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/** Exercises ApiClient against a local TCP/HTTP test server using standard java.net sockets. */
public class ApiClientTest {
    private static final class RouteResponse {
        final int status;
        final String body;

        RouteResponse(int status, String body) {
            this.status = status;
            this.body = body;
        }
    }

    private ServerSocket server;
    private volatile boolean running;
    private String base;
    private final Map<String, RouteResponse> routes = new ConcurrentHashMap<>();
    private final AtomicReference<String> lastAuth = new AtomicReference<>();
    private final AtomicReference<String> lastBody = new AtomicReference<>();
    private final AtomicInteger unauthorized = new AtomicInteger();

    @Before
    public void start() throws Exception {
        server = new ServerSocket(0, 16, InetAddress.getByName("127.0.0.1"));
        running = true;
        route("/api/v1/auth/login", 200, "{\"access_token\":\"tok\",\"token_type\":\"bearer\",\"expires_in\":3600}");
        route("/api/v1/trips/t1", 200, Fixtures.TRIP);
        route("/api/v1/trips/expired", 401,
                "{\"error\":{\"code\":\"token_expired\",\"message\":\"Session expired\"}}");
        route("/api/v1/trips/missing", 404, "{\"error\":{\"code\":\"not_found\",\"message\":\"Trip not found\"}}");
        route("/api/v1/trips/broken", 500, "<html>oops</html>");

        Thread acceptThread = new Thread(this::serveLoop, "api-client-test-server");
        acceptThread.setDaemon(true);
        acceptThread.start();
        base = "http://127.0.0.1:" + server.getLocalPort();
    }

    private void route(String path, int status, String body) {
        routes.put(path, new RouteResponse(status, body));
    }

    private void serveLoop() {
        while (running) {
            try (Socket sock = server.accept()) {
                handle(sock);
            } catch (IOException ignored) {
                if (!running) break;
            }
        }
    }

    private void handle(Socket sock) throws IOException {
        InputStream in = new BufferedInputStream(sock.getInputStream());
        String requestLine = readLine(in);
        if (requestLine == null || requestLine.isEmpty()) return;
        String[] parts = requestLine.split(" ");
        String path = parts.length >= 2 ? parts[1] : "/";

        Map<String, String> headers = new HashMap<>();
        String line;
        while ((line = readLine(in)) != null && !line.isEmpty()) {
            int idx = line.indexOf(':');
            if (idx > 0) {
                headers.put(
                        line.substring(0, idx).trim().toLowerCase(Locale.ROOT),
                        line.substring(idx + 1).trim());
            }
        }

        int contentLength = 0;
        String lenVal = headers.get("content-length");
        if (lenVal != null) contentLength = Integer.parseInt(lenVal);
        byte[] reqBody = new byte[contentLength];
        int read = 0;
        while (read < contentLength) {
            int n = in.read(reqBody, read, contentLength - read);
            if (n < 0) break;
            read += n;
        }

        lastAuth.set(headers.get("authorization"));
        lastBody.set(new String(reqBody, StandardCharsets.UTF_8));

        RouteResponse res = routes.getOrDefault(path, new RouteResponse(404, "{}"));
        byte[] outBytes = res.body.getBytes(StandardCharsets.UTF_8);
        String header = "HTTP/1.1 " + res.status + " OK\r\n"
                + "Content-Type: application/json\r\n"
                + "Content-Length: " + outBytes.length + "\r\n"
                + "Connection: close\r\n\r\n";
        OutputStream out = sock.getOutputStream();
        out.write(header.getBytes(StandardCharsets.US_ASCII));
        out.write(outBytes);
        out.flush();
    }

    private static String readLine(InputStream in) throws IOException {
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        int b;
        while ((b = in.read()) != -1) {
            if (b == '\n') break;
            if (b != '\r') buf.write(b);
        }
        if (b == -1 && buf.size() == 0) return null;
        return buf.toString(StandardCharsets.US_ASCII.name());
    }

    @After
    public void stop() throws Exception {
        running = false;
        if (server != null) server.close();
    }

    private ApiClient client(String token) {
        return new ApiClient(base + "/", () -> token, e -> unauthorized.incrementAndGet(), 5000);
    }

    @Test
    public void loginReturnsTokenAndSendsCredentials() throws Exception {
        assertEquals("tok", client(null).login(" a@b.co ", "secret123"));
        assertTrue(lastBody.get().contains("\"a@b.co\""));
    }

    @Test
    public void sendsBearerTokenAndParsesTrip() throws Exception {
        Trip t = client("abc").getTrip("t1");
        assertEquals("Bearer abc", lastAuth.get());
        assertEquals("Ziro", t.destinationName);
    }

    @Test
    public void mapsErrorEnvelope() {
        try {
            client("abc").getTrip("missing");
            fail();
        } catch (ApiException e) {
            assertEquals(404, e.status);
            assertEquals("not_found", e.code);
            assertEquals("Trip not found", e.getMessage());
        }
    }

    @Test
    public void unauthorizedNotifiesListener() {
        try {
            client("abc").getTrip("expired");
            fail();
        } catch (ApiException e) {
            assertTrue(e.isAuth());
            assertTrue(e.isSessionExpired());
            assertEquals(1, unauthorized.get());
        }
    }

    @Test
    public void missingTokenFailsWithoutNetworkCall() {
        try {
            client(null).getTrip("t1");
            fail();
        } catch (ApiException e) {
            assertEquals(401, e.status);
            assertEquals(null, lastAuth.get());
        }
    }

    @Test
    public void nonJsonErrorBodyIsGeneric() {
        try {
            client("abc").getTrip("broken");
            fail();
        } catch (ApiException e) {
            assertEquals(500, e.status);
            assertEquals("http_error", e.code);
        }
    }

    @Test
    public void unreachableServerIsNetworkError() {
        ApiClient c = new ApiClient("http://127.0.0.1:1", () -> "x", null, 2000);
        try {
            c.health();
            fail();
        } catch (ApiException e) {
            assertTrue(e.isNetwork());
        }
    }
}
