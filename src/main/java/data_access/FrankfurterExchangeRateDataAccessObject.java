package data_access;

import org.json.JSONException;
import org.json.JSONObject;
import use_case.ExchangeRateDataAccessInterface;
import use_case.ExchangeRateException;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Gets exchange rates from the free Frankfurter API (https://frankfurter.dev). No key is needed.
 * Example: https://api.frankfurter.dev/v1/latest?base=EUR&symbols=CAD
 * returns {"amount":1.0,"base":"EUR","date":"2026-12-02","rates":{"CAD":1.46}}
 */
public class FrankfurterExchangeRateDataAccessObject implements ExchangeRateDataAccessInterface {
    private static final String API_URL = "https://api.frankfurter.dev/v1/latest";
    private static final int OK = 200;
    private static final int TOO_MANY_REQUESTS = 429;
    private static final int SERVER_ERROR = 500;
    private static final int BAD_REQUEST = 400;
    private static final int CONNECT_TIMEOUT_SECONDS = 5;
    private static final int REQUEST_TIMEOUT_SECONDS = 10;

    // Give up instead of waiting forever: 5 s to connect, 10 s for the whole answer
    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(CONNECT_TIMEOUT_SECONDS))
            .build();
    private final String apiUrl;

    /** Uses the real Frankfurter API. */
    public FrankfurterExchangeRateDataAccessObject() {
        this(API_URL);
    }

    /** Uses another address with the same answers; tests use this with a pretend server. */
    FrankfurterExchangeRateDataAccessObject(String apiUrl) {
        this.apiUrl = apiUrl;
    }

    @Override
    public BigDecimal getRate(String fromCurrency, String toCurrency) throws ExchangeRateException {
        final HttpRequest request = HttpRequest.newBuilder(
                        URI.create(this.apiUrl + "?base=" + fromCurrency + "&symbols=" + toCurrency))
                .timeout(Duration.ofSeconds(REQUEST_TIMEOUT_SECONDS))
                .GET()
                .build();

        // 1. Ask the API
        final HttpResponse<String> response;
        try {
            response = this.http.send(request, HttpResponse.BodyHandlers.ofString());
        }
        catch (IOException e) {
            throw new ExchangeRateException("Couldn't get the exchange rate. Check your internet connection.");
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ExchangeRateException("Couldn't get the exchange rate.");
        }

        // 2. Say what went wrong if the API didn't answer with OK
        final int statusCode = response.statusCode();
        if (statusCode == TOO_MANY_REQUESTS) {
            throw new ExchangeRateException("Too many exchange-rate requests. Please try again later.");
        }
        if (statusCode >= SERVER_ERROR) {
            throw new ExchangeRateException(
                    "The exchange-rate service is temporarily unavailable. Please try again later.");
        }
        if (statusCode >= BAD_REQUEST) {
            throw new ExchangeRateException(fromCurrency + " to " + toCurrency + " is not supported.");
        }
        if (statusCode != OK) {
            throw new ExchangeRateException("The exchange-rate service returned an unexpected response.");
        }

        // 3. Read the rate out of the JSON
        try {
            final JSONObject rates = new JSONObject(response.body()).getJSONObject("rates");
            if (!rates.has(toCurrency)) {
                throw new ExchangeRateException(fromCurrency + " to " + toCurrency + " is not supported.");
            }
            return rates.getBigDecimal(toCurrency);
        }
        catch (JSONException e) {
            throw new ExchangeRateException("The exchange rate service sent an unexpected answer.");
        }
    }
}