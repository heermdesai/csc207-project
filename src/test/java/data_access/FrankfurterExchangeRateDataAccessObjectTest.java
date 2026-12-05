package data_access;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.ExchangeRateException;

import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests the Frankfurter storage against a pretend server on this computer,
 * which answers the way the real API does. No internet needed.
 */
class FrankfurterExchangeRateDataAccessObjectTest {
    private HttpServer server;
    private String url;
    private int status = 200;
    private String body = "{\"amount\":1.0,\"base\":\"EUR\",\"date\":\"2026-12-02\",\"rates\":{\"CAD\":1.4627}}";
    private String lastQuery;

    @BeforeEach
    void setUp() throws IOException {
        this.server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        this.server.createContext("/v1/latest", exchange -> {
            this.lastQuery = exchange.getRequestURI().getQuery();
            final byte[] bytes = this.body.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(this.status, bytes.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(bytes);
            }
        });
        this.server.start();
        this.url = "http://127.0.0.1:" + this.server.getAddress().getPort() + "/v1/latest";
    }

    @AfterEach
    void tearDown() {
        this.server.stop(0);
    }

    @Test
    void readsTheRateFromTheAnswer() throws ExchangeRateException {
        final BigDecimal rate = new FrankfurterExchangeRateDataAccessObject(this.url).getRate("EUR", "CAD");

        assertEquals(new BigDecimal("1.4627"), rate);
        assertEquals("base=EUR&symbols=CAD", this.lastQuery);
    }

    @Test
    void errorAnswerMeansNotSupported() {
        this.status = 404;
        this.body = "{\"message\":\"not found\"}";

        final ExchangeRateException e = assertThrows(ExchangeRateException.class,
                () -> new FrankfurterExchangeRateDataAccessObject(this.url).getRate("XYZ", "CAD"));
        assertEquals("XYZ to CAD is not supported.", e.getMessage());
    }

    @Test
    void missingRateMeansNotSupported() {
        this.body = "{\"amount\":1.0,\"base\":\"EUR\",\"date\":\"2026-12-02\",\"rates\":{}}";

        assertThrows(ExchangeRateException.class,
                () -> new FrankfurterExchangeRateDataAccessObject(this.url).getRate("EUR", "CAD"));
    }

    @Test
    void noServerMeansCheckInternet() {
        this.server.stop(0);

        final ExchangeRateException e = assertThrows(ExchangeRateException.class,
                () -> new FrankfurterExchangeRateDataAccessObject(this.url).getRate("EUR", "CAD"));
        assertEquals("Couldn't get the exchange rate. Check your internet connection.", e.getMessage());
    }

    @Test
    void tooManyRequestsSaysTryLater() {
        this.status = 429;
        this.body = "{}";

        final ExchangeRateException e = assertThrows(ExchangeRateException.class,
                () -> new FrankfurterExchangeRateDataAccessObject(this.url).getRate("EUR", "CAD"));
        assertEquals("Too many exchange-rate requests. Please try again later.", e.getMessage());
    }

    @Test
    void serverErrorSaysUnavailable() {
        this.status = 503;
        this.body = "{}";

        final ExchangeRateException e = assertThrows(ExchangeRateException.class,
                () -> new FrankfurterExchangeRateDataAccessObject(this.url).getRate("EUR", "CAD"));
        assertEquals("The exchange-rate service is temporarily unavailable. Please try again later.",
                e.getMessage());
    }
}