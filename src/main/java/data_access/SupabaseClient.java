package data_access;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.io.Reader;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.Properties;

/**
 * Talks to one Supabase project. Supabase turns every database table into a web API:
 * GET reads rows, POST inserts (or updates) rows, DELETE removes rows.
 * All the Supabase DAOs share one of these, so the HTTP code lives in one place.
 */
public class SupabaseClient {
    // HTTP status codes 200-299 mean success: status / 100 == 2
    private static final int STATUS_CLASS = 100;
    private static final int SUCCESS_CLASS = 2;
    private final String projectUrl;
    private final String apiKey;
    private final HttpClient http = HttpClient.newHttpClient();

    /**
     * Creates a client for one Supabase project.
     * @param projectUrl the project's URL, like https://abcd1234.supabase.co
     * @param apiKey the project's publishable (or anon) key
     */
    public SupabaseClient(String projectUrl, String apiKey) {
        if (projectUrl == null || projectUrl.isBlank() || apiKey == null || apiKey.isBlank()) {
            throw new IllegalArgumentException("Supabase needs both a url and a key.");
        }
        String url = projectUrl.trim();
        if (url.endsWith("/")) {
            url = url.substring(0, url.length() - 1);
        }
        this.projectUrl = url;
        this.apiKey = apiKey.trim();
    }

    /**
     * Reads the url and key from a properties file (url=... and key=... lines).
     * @param configFile the file to read, usually supabase.properties
     * @return the client, or empty if the file doesn't exist (the app then uses local files)
     */
    public static Optional<SupabaseClient> fromConfigFile(Path configFile) {
        if (!Files.exists(configFile)) {
            return Optional.empty();
        }
        final Properties properties = new Properties();
        try (Reader reader = Files.newBufferedReader(configFile)) {
            properties.load(reader);
        }
        catch (IOException ex) {
            throw new RuntimeException("Could not read " + configFile, ex);
        }
        return Optional.of(new SupabaseClient(properties.getProperty("url"), properties.getProperty("key")));
    }

    /** Builds a filter that keeps rows where this column equals this value. */
    public static String eq(String column, String value) {
        return column + "=eq." + encode(value);
    }

    /** Builds a filter that keeps rows whose JSON list column contains this value. */
    public static String contains(String column, String value) {
        return column + "=cs." + encode(new JSONArray().put(value).toString());
    }

    /**
     * Reads the rows of a table that match the filter.
     * @param table the table name
     * @param filter a filter from eq/contains (several can be joined with &amp;)
     * @return the matching rows, oldest first
     */
    public JSONArray select(String table, String filter) {
        final HttpRequest request = withKey(table, "?select=*&order=created_at.asc&" + filter)
                .GET()
                .build();
        return new JSONArray(send(request));
    }

    /**
     * Inserts a row, or updates it if a row with the same value in keyColumn already exists.
     * @param table the table name
     * @param keyColumn the column that identifies the row (its primary key)
     * @param row the row to save
     */
    public void upsert(String table, String keyColumn, JSONObject row) {
        final HttpRequest request = withKey(table, "?on_conflict=" + keyColumn)
                .header("Content-Type", "application/json")
                .header("Prefer", "resolution=merge-duplicates,return=minimal")
                .POST(HttpRequest.BodyPublishers.ofString(new JSONArray().put(row).toString()))
                .build();
        send(request);
    }

    /**
     * Deletes the rows of a table that match the filter.
     * @param table the table name
     * @param filter a filter from eq (never empty, so a mistake can't wipe the table)
     */
    public void delete(String table, String filter) {
        if (filter == null || filter.isBlank()) {
            throw new IllegalArgumentException("Refusing to delete without a filter.");
        }
        final HttpRequest request = withKey(table, "?" + filter)
                .header("Prefer", "return=minimal")
                .DELETE()
                .build();
        send(request);
    }

    /** Starts a request to a table and adds the key. Older anon keys (starting eyJ) also go in Authorization. */
    private HttpRequest.Builder withKey(String table, String query) {
        final URI uri = URI.create(this.projectUrl + "/rest/v1/" + table + query);
        final HttpRequest.Builder builder = HttpRequest.newBuilder(uri).header("apikey", this.apiKey);
        if (this.apiKey.startsWith("eyJ")) {
            builder.header("Authorization", "Bearer " + this.apiKey);
        }
        return builder;
    }

    /** Sends a request and returns the response body, or throws if Supabase reports an error. */
    private String send(HttpRequest request) {
        try {
            final HttpResponse<String> response = this.http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() / STATUS_CLASS != SUCCESS_CLASS) {
                throw new RuntimeException("Supabase error " + response.statusCode() + ": " + response.body());
            }
            String body = response.body();
            if (body.isEmpty()) {
                body = "[]";
            }
            return body;
        }
        catch (IOException ex) {
            throw new RuntimeException("Could not reach Supabase. Check your internet connection.", ex);
        }
        catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted while contacting Supabase", ex);
        }
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
