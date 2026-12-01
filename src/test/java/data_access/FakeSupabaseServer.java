package data_access;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A tiny pretend Supabase that runs on this computer, so the Supabase DAO tests
 * don't need the internet or a real project. It keeps every table in memory and
 * understands the requests SupabaseClient sends: eq/cs filters, upserts and deletes.
 */
class FakeSupabaseServer {
    static final String KEY = "sb_publishable_test";

    /** table name -> (row key -> row), in the order rows were first added */
    private final Map<String, Map<String, JSONObject>> tables = new HashMap<>();
    private HttpServer server;

    void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.createContext("/rest/v1/", this::handle);
        server.start();
    }

    void stop() {
        server.stop(0);
    }

    /** A client pointed at this fake, with the right key. */
    SupabaseClient client() {
        return client(KEY);
    }

    SupabaseClient client(String key) {
        return new SupabaseClient("http://localhost:" + server.getAddress().getPort() + "/", key);
    }

    /** How many rows a table has right now. */
    int rowCount(String table) {
        return table(table).size();
    }

    /** The stored row with this key, exactly as the app sent it. */
    JSONObject row(String table, String key) {
        return table(table).get(key);
    }

    private Map<String, JSONObject> table(String name) {
        return tables.computeIfAbsent(name, n -> new LinkedHashMap<>());
    }

    private void handle(HttpExchange exchange) throws IOException {
        if (!KEY.equals(exchange.getRequestHeaders().getFirst("apikey"))) {
            reply(exchange, 401, "{\"message\":\"Invalid API key\"}");
            return;
        }
        Map<String, JSONObject> rows = table(exchange.getRequestURI().getPath().substring("/rest/v1/".length()));
        Map<String, String> query = parse(exchange.getRequestURI().getRawQuery());
        switch (exchange.getRequestMethod()) {
            case "POST":
                JSONArray body = new JSONArray(new String(exchange.getRequestBody().readAllBytes(),
                        StandardCharsets.UTF_8));
                String key = query.get("on_conflict");
                for (int i = 0; i < body.length(); i++) {
                    JSONObject row = body.getJSONObject(i);
                    JSONObject existing = rows.get(row.getString(key));
                    if (existing == null) {
                        rows.put(row.getString(key), row);
                    }
                    else {
                        // merge-duplicates: update the columns that were sent
                        for (String column : row.keySet()) {
                            existing.put(column, row.get(column));
                        }
                    }
                }
                reply(exchange, 201, "");
                break;
            case "DELETE":
                rows.values().removeIf(row -> matches(row, query));
                reply(exchange, 204, "");
                break;
            default:
                JSONArray result = new JSONArray();
                for (JSONObject row : rows.values()) {
                    if (matches(row, query)) {
                        // Real Supabase sends numeric columns back as numbers
                        JSONObject copy = new JSONObject(row.toString());
                        if (copy.has("amount")) {
                            copy.put("amount", Double.parseDouble(copy.get("amount").toString()));
                        }
                        result.put(copy);
                    }
                }
                reply(exchange, 200, result.toString());
        }
    }

    private static Map<String, String> parse(String rawQuery) {
        Map<String, String> query = new LinkedHashMap<>();
        if (rawQuery != null) {
            for (String part : rawQuery.split("&")) {
                String[] keyValue = part.split("=", 2);
                query.put(keyValue[0], URLDecoder.decode(keyValue[1], StandardCharsets.UTF_8));
            }
        }
        return query;
    }

    private static boolean matches(JSONObject row, Map<String, String> query) {
        for (Map.Entry<String, String> filter : query.entrySet()) {
            String column = filter.getKey();
            String value = filter.getValue();
            if (value.startsWith("eq.") && !row.optString(column).equals(value.substring(3))) {
                return false;
            }
            if (value.startsWith("cs.")) {
                String wanted = new JSONArray(value.substring(3)).getString(0);
                if (!row.getJSONArray(column).toList().contains(wanted)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static void reply(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, bytes.length == 0 ? -1 : bytes.length);
        if (bytes.length > 0) {
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(bytes);
            }
        }
        exchange.close();
    }
}
