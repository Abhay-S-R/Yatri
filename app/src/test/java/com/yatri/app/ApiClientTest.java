package com.yatri.app;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.sun.net.httpserver.HttpServer;
import com.yatri.app.api.ApiClient;
import com.yatri.app.api.ApiException;
import com.yatri.app.model.Trip;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/** Exercises ApiClient against a local JDK HTTP server. */
public class ApiClientTest {
    private HttpServer server;
    private String base;
    private final AtomicReference<String> lastAuth = new AtomicReference<>();
    private final AtomicReference<String> lastBody = new AtomicReference<>();
    private final AtomicInteger unauthorized = new AtomicInteger();

    @Before
    public void start() throws Exception {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        route("/api/v1/auth/login", 200, "{\"access_token\":\"tok\",\"token_type\":\"bearer\",\"expires_in\":3600}");
        route("/api/v1/trips/t1", 200, Fixtures.TRIP);
        route("/api/v1/trips/expired", 401,
                "{\"error\":{\"code\":\"token_expired\",\"message\":\"Session expired\"}}");
        route("/api/v1/trips/missing", 404, "{\"error\":{\"code\":\"not_found\",\"message\":\"Trip not found\"}}");
        route("/api/v1/trips/broken", 500, "<html>oops</html>");
        server.start();
        base = "http://127.0.0.1:" + server.getAddress().getPort();
    }

    private void route(String path, int status, String body) {
        server.createContext(path, ex -> {
            lastAuth.set(ex.getRequestHeaders().getFirst("Authorization"));
            lastBody.set(new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
            byte[] b = body.getBytes(StandardCharsets.UTF_8);
            ex.getResponseHeaders().set("Content-Type", "application/json");
            ex.sendResponseHeaders(status, b.length);
            try (OutputStream os = ex.getResponseBody()) {
                os.write(b);
            }
        });
    }

    @After
    public void stop() {
        server.stop(0);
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
