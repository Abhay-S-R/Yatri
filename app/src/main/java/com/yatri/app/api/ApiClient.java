package com.yatri.app.api;

import com.yatri.app.model.Activity;
import com.yatri.app.model.ChecklistItem;
import com.yatri.app.model.DestinationDetail;
import com.yatri.app.model.DestinationSummary;
import com.yatri.app.model.Json;
import com.yatri.app.model.Trip;
import com.yatri.app.model.TripRequest;
import com.yatri.app.model.TripSummary;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.ProtocolException;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Blocking HTTP client for the FastAPI backend. Call from a background thread
 * (see ui.Async). Plain Java — no Android imports — so it is unit-testable on the JVM.
 */
public class ApiClient {

    public interface TokenProvider {
        String token();
    }

    public interface UnauthorizedListener {
        void onUnauthorized(ApiException e);
    }

    private static final String PREFIX = "/api/v1";
    private final String baseUrl;
    private final TokenProvider tokens;
    private final UnauthorizedListener onUnauthorized;
    private final int timeoutMs;

    public ApiClient(String baseUrl, TokenProvider tokens, UnauthorizedListener onUnauthorized,
                     int timeoutMs) {
        this.baseUrl = baseUrl.replaceAll("/+$", "") + PREFIX;
        this.tokens = tokens;
        this.onUnauthorized = onUnauthorized;
        this.timeoutMs = timeoutMs;
    }

    // ---- Endpoints -------------------------------------------------------------------

    public void health() throws ApiException {
        request("GET", "/health", null, false);
    }

    public void register(String email, String password) throws ApiException {
        request("POST", "/auth/register", credentials(email, password), false);
    }

    /** Returns the access token. */
    public String login(String email, String password) throws ApiException {
        JSONObject res = asObject(request("POST", "/auth/login", credentials(email, password), false));
        String token = Json.str(res, "access_token");
        if (token == null) throw new ApiException(500, "bad_response", "Login response had no token");
        return token;
    }

    public List<DestinationSummary> listDestinations() throws ApiException {
        String body = request("GET", "/destinations", null, false);
        try {
            return DestinationSummary.listFromJson(new JSONArray(body));
        } catch (JSONException e) {
            throw badResponse(e);
        }
    }

    public DestinationDetail getDestination(String id) throws ApiException {
        String body = request("GET", "/destinations/" + encode(id), null, false);
        try {
            return DestinationDetail.fromJson(new JSONObject(body));
        } catch (JSONException e) {
            throw badResponse(e);
        }
    }

    public Trip generateTrip(TripRequest req) throws ApiException {
        try {
            return parseTrip(request("POST", "/trips/generate", req.toJson(), true));
        } catch (JSONException e) {
            throw badResponse(e);
        }
    }

    public List<TripSummary> listTrips() throws ApiException {
        String body = request("GET", "/trips", null, true);
        try {
            return TripSummary.listFromJson(new JSONArray(body));
        } catch (JSONException e) {
            throw badResponse(e);
        }
    }

    public Trip getTrip(String id) throws ApiException {
        return parseTrip(request("GET", "/trips/" + encode(id), null, true));
    }

    public Trip updateDay(String tripId, int dayNo, String base, List<Activity> activities)
            throws ApiException {
        try {
            JSONObject body = new JSONObject();
            JSONArray acts = new JSONArray();
            for (Activity a : activities) acts.put(a.toJson());
            body.put("activities", acts);
            if (base != null && !base.trim().isEmpty()) body.put("base", base.trim());
            return parseTrip(request("PUT", "/trips/" + encode(tripId) + "/days/" + dayNo, body, true));
        } catch (JSONException e) {
            throw badResponse(e);
        }
    }

    public ChecklistItem setChecked(String tripId, String itemId, boolean checked) throws ApiException {
        try {
            JSONObject body = new JSONObject().put("checked", checked);
            String res = request("PATCH",
                    "/trips/" + encode(tripId) + "/checklist/" + encode(itemId), body, true);
            return ChecklistItem.fromJson(new JSONObject(res));
        } catch (JSONException e) {
            throw badResponse(e);
        }
    }

    public ChecklistItem addChecklistItem(String tripId, String label) throws ApiException {
        try {
            JSONObject body = new JSONObject().put("label", label);
            String res = request("POST", "/trips/" + encode(tripId) + "/checklist", body, true);
            return ChecklistItem.fromJson(new JSONObject(res));
        } catch (JSONException e) {
            throw badResponse(e);
        }
    }

    public void deleteChecklistItem(String tripId, String itemId) throws ApiException {
        request("DELETE", "/trips/" + encode(tripId) + "/checklist/" + encode(itemId), null, true);
    }

    /** Raw offline-pack JSON; validated and stored by OfflineRepository. */
    public String offlinePackJson(String tripId) throws ApiException {
        return request("GET", "/trips/" + encode(tripId) + "/offline-pack", null, true);
    }

    // ---- Transport -------------------------------------------------------------------

    String request(String method, String path, JSONObject body, boolean auth) throws ApiException {
        String token = null;
        if (auth) {
            token = tokens == null ? null : tokens.token();
            if (token == null) {
                ApiException e = new ApiException(401, "unauthorized", "Please sign in to continue.");
                if (onUnauthorized != null) onUnauthorized.onUnauthorized(e);
                throw e;
            }
        }
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(baseUrl + path).openConnection();
            setMethod(conn, method);
            conn.setConnectTimeout(Math.min(timeoutMs, 10_000));
            conn.setReadTimeout(timeoutMs);
            conn.setRequestProperty("Accept", "application/json");
            if (token != null) conn.setRequestProperty("Authorization", "Bearer " + token);
            if (body != null) {
                conn.setDoOutput(true);
                conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                try (OutputStream os = conn.getOutputStream()) {
                    os.write(body.toString().getBytes(StandardCharsets.UTF_8));
                }
            }
            int status = conn.getResponseCode();
            InputStream stream = status >= 400 ? conn.getErrorStream() : conn.getInputStream();
            String text = stream == null ? "" : readAll(stream);
            if (status >= 200 && status < 300) return text;

            ApiException err = parseError(status, text);
            if (status == 401 && auth && onUnauthorized != null) onUnauthorized.onUnauthorized(err);
            throw err;
        } catch (SocketTimeoutException e) {
            throw new ApiException(0, "timeout",
                    "The request took too long. Check your connection and try again.");
        } catch (IOException e) {
            throw new ApiException(0, "network_error",
                    "Can't reach Yatri. Check your internet connection.");
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    /** Some HttpURLConnection implementations reject PATCH; the backend accepts
     *  POST + X-HTTP-Method-Override: PATCH as an equivalent. */
    private static void setMethod(HttpURLConnection conn, String method) throws ProtocolException {
        try {
            conn.setRequestMethod(method);
        } catch (ProtocolException e) {
            if (!"PATCH".equals(method)) throw e;
            conn.setRequestMethod("POST");
            conn.setRequestProperty("X-HTTP-Method-Override", "PATCH");
        }
    }

    static ApiException parseError(int status, String text) {
        String code = "http_error";
        String message = "Request failed (" + status + ")";
        try {
            JSONObject err = new JSONObject(text).optJSONObject("error");
            if (err != null) {
                String c = Json.str(err, "code");
                String m = Json.str(err, "message");
                if (c != null) code = c;
                if (m != null) message = m;
            }
        } catch (JSONException ignored) {
            // non-JSON error body: keep generic message
        }
        return new ApiException(status, code, message);
    }

    private Trip parseTrip(String body) throws ApiException {
        try {
            return Trip.fromJson(new JSONObject(body));
        } catch (JSONException e) {
            throw badResponse(e);
        }
    }

    private static JSONObject asObject(String body) throws ApiException {
        try {
            return new JSONObject(body);
        } catch (JSONException e) {
            throw badResponse(e);
        }
    }

    private static JSONObject credentials(String email, String password) throws ApiException {
        try {
            return new JSONObject().put("email", email.trim()).put("password", password);
        } catch (JSONException e) {
            throw badResponse(e);
        }
    }

    private static ApiException badResponse(JSONException e) {
        return new ApiException(500, "bad_response", "Unexpected response from server: " + e.getMessage());
    }

    private static String encode(String s) {
        try {
            // URLEncoder.encode(String, Charset) needs API 33; minSdk is 26.
            return URLEncoder.encode(s, "UTF-8").replace("+", "%20");
        } catch (UnsupportedEncodingException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String readAll(InputStream in) throws IOException {
        try (InputStream is = in; ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = is.read(buf)) != -1) out.write(buf, 0, n);
            return out.toString("UTF-8");
        }
    }
}
