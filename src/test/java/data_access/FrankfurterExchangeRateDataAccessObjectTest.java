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
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/v1/latest", exchange -> {
            lastQuery = exchange.getRequestURI().getQuery();
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(status, bytes.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(bytes);
            }
        });
        server.start();
        url = "http://127.0.0.1:" + server.getAddress().getPort() + "/v1/latest";
    }

    @AfterEach
    void tearDown() {
        server.stop(0);
    }

    @Test
    void readsTheRateFromTheAnswer() throws ExchangeRateException {
        BigDecimal rate = new FrankfurterExchangeRateDataAccessObject(url).getRate("EUR", "CAD");

        assertEquals(new BigDecimal("1.4627"), rate);
        assertEquals("base=EUR&symbols=CAD", lastQuery);
    }

    @Test
    void errorAnswerMeansNotSupported() {
        status = 404;
        body = "{\"message\":\"not found\"}";

        ExchangeRateException e = assertThrows(ExchangeRateException.class,
                () -> new FrankfurterExchangeRateDataAccessObject(url).getRate("XYZ", "CAD"));
        assertEquals("XYZ to CAD is not supported.", e.getMessage());
    }

    @Test
    void missingRateMeansNotSupported() {
        body = "{\"amount\":1.0,\"base\":\"EUR\",\"date\":\"2026-12-02\",\"rates\":{}}";

        assertThrows(ExchangeRateException.class,
                () -> new FrankfurterExchangeRateDataAccessObject(url).getRate("EUR", "CAD"));
    }

    @Test
    void noServerMeansCheckInternet() {
        server.stop(0);

        ExchangeRateException e = assertThrows(ExchangeRateException.class,
                () -> new FrankfurterExchangeRateDataAccessObject(url).getRate("EUR", "CAD"));
        assertEquals("Couldn't get the exchange rate. Check your internet connection.", e.getMessage());
    }

    @Test
    void tooManyRequestsSaysTryLater() {
        status = 429;
        body = "{}";

        ExchangeRateException e = assertThrows(ExchangeRateException.class,
                () -> new FrankfurterExchangeRateDataAccessObject(url).getRate("EUR", "CAD"));
        assertEquals("Too many exchange-rate requests. Please try again later.", e.getMessage());
    }

    @Test
    void serverErrorSaysUnavailable() {
        status = 503;
        body = "{}";

        ExchangeRateException e = assertThrows(ExchangeRateException.class,
                () -> new FrankfurterExchangeRateDataAccessObject(url).getRate("EUR", "CAD"));
        assertEquals("The exchange-rate service is temporarily unavailable. Please try again later.",
                e.getMessage());
    }
}