package com.clearledger.fde;

import com.fasterxml.jackson.core.type.TypeReference;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * HTTP client for the ClearLedger Bank simulator.
 *
 * <p>Labs call these methods instead of hitting the API directly. Tests point it at
 * their own bank instance with {@link #useBaseUrl(String)}.
 */
public final class BankClient {

    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .proxy(HttpClient.Builder.NO_PROXY)
            .build();
    private static final TypeReference<Map<String, Object>> MAP = new TypeReference<>() {};
    private static final TypeReference<List<Map<String, Object>>> LIST = new TypeReference<>() {};

    private static String baseUrl = Config.API_URL;

    private BankClient() {}

    /** Raised for any 4xx or 5xx answer from the bank. */
    public static class BankException extends RuntimeException {
        public final int status;
        public final String detail;

        public BankException(int status, String detail) {
            super(status + ": " + detail);
            this.status = status;
            this.detail = detail;
        }
    }

    /** Point the bank client at another bank (for tests). */
    public static void useBaseUrl(String url) {
        baseUrl = url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    public static String baseUrl() {
        return baseUrl;
    }

    // ---------------------------------------------------------------- API

    public static Map<String, Object> getCustomer(String customerId) {
        return call("GET", "/customers/" + customerId, null, Map.of(), MAP);
    }

    public static Map<String, Object> getAccount(String accountId) {
        return call("GET", "/accounts/" + accountId, null, Map.of(), MAP);
    }

    public static List<Map<String, Object>> listTransactions(String accountId, int limit) {
        return call("GET", "/accounts/" + accountId + "/transactions?limit=" + limit, null, Map.of(), LIST);
    }

    public static Map<String, Object> getTransaction(String txnId) {
        return call("GET", "/transactions/" + txnId, null, Map.of(), MAP);
    }

    public static Map<String, Object> getCard(String cardId) {
        return call("GET", "/cards/" + cardId, null, Map.of(), MAP);
    }

    public static Map<String, Object> freezeCard(String cardId, String reason) {
        return call("POST", "/cards/" + cardId + "/freeze", Map.of("reason", reason), Map.of(), MAP);
    }

    public static Map<String, Object> createDispute(String txnId, String customerId, String category,
                                                    double amount, String description, String idempotencyKey) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("txn_id", txnId);
        body.put("customer_id", customerId);
        body.put("category", category);
        body.put("amount", amount);
        body.put("description", description == null ? "" : description);
        Map<String, String> headers = idempotencyKey == null ? Map.of() : Map.of("Idempotency-Key", idempotencyKey);
        return call("POST", "/disputes", body, headers, MAP);
    }

    public static Map<String, Object> getDispute(String disputeId) {
        return call("GET", "/disputes/" + disputeId, null, Map.of(), MAP);
    }

    public static List<Map<String, Object>> listDisputes(String customerId) {
        String q = customerId == null ? "" : "?customer_id=" + URLEncoder.encode(customerId, StandardCharsets.UTF_8);
        return call("GET", "/disputes" + q, null, Map.of(), LIST);
    }

    public static Map<String, Object> health() {
        return call("GET", "/health", null, Map.of(), MAP);
    }

    public static Map<String, Object> reset() {
        return call("POST", "/admin/reset", null, Map.of(), MAP);
    }

    /** Raw GET returning the body as text (used by the UI smoke test). */
    public static String getText(String path) {
        HttpResponse<String> r = send("GET", path, null, Map.of());
        if (r.statusCode() >= 400) {
            throw new BankException(r.statusCode(), r.body());
        }
        return r.body();
    }

    // ---------------------------------------------------------------- plumbing

    private static <T> T call(String method, String path, Object body, Map<String, String> headers,
                              TypeReference<T> type) {
        HttpResponse<String> r = send(method, path, body, headers);
        if (r.statusCode() >= 400) {
            String detail = r.body();
            try {
                Object d = Json.parseMap(r.body()).get("detail");
                if (d != null) {
                    detail = d.toString();
                }
            } catch (IOException ignored) {
                // body was not JSON; keep the raw text
            }
            throw new BankException(r.statusCode(), detail);
        }
        try {
            return Json.MAPPER.readValue(r.body(), type);
        } catch (IOException e) {
            throw new BankException(r.statusCode(), "Bad JSON from bank: " + r.body());
        }
    }

    private static HttpResponse<String> send(String method, String path, Object body, Map<String, String> headers) {
        HttpRequest.Builder req = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .timeout(Duration.ofSeconds(10))
                .header("Accept", "application/json");
        headers.forEach(req::header);
        if (body == null) {
            req.method(method, HttpRequest.BodyPublishers.noBody());
        } else {
            req.header("Content-Type", "application/json");
            req.method(method, HttpRequest.BodyPublishers.ofString(Json.write(body)));
        }
        try {
            return HTTP.send(req.build(), HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new BankException(0, "Bank not reachable at " + baseUrl
                    + ". Start it with ./bank (" + e.getClass().getSimpleName() + ")");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BankException(0, "Interrupted");
        }
    }
}
