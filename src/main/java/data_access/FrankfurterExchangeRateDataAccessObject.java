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

/**
 * Gets exchange rates from the free Frankfurter API (https://frankfurter.dev). No key is needed.
 * Example: https://api.frankfurter.dev/v1/latest?base=EUR&symbols=CAD
 * returns {"amount":1.0,"base":"EUR","date":"2026-12-02","rates":{"CAD":1.46}}
 */
public class FrankfurterExchangeRateDataAccessObject implements ExchangeRateDataAccessInterface {
    private static final String API_URL = "https://api.frankfurter.dev/v1/latest";
    private static final int OK = 200;

    private final HttpClient http = HttpClient.newHttpClient();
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
        HttpRequest request = HttpRequest.newBuilder(
                URI.create(apiUrl + "?base=" + fromCurrency + "&symbols=" + toCurrency)).GET().build();

        // 1. Ask the API
        HttpResponse<String> response;
        try {
            response = http.send(request, HttpResponse.BodyHandlers.ofString());
        }
        catch (IOException e) {
            throw new ExchangeRateException("Couldn't get the exchange rate. Check your internet connection.");
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ExchangeRateException("Couldn't get the exchange rate.");
        }

        // 2. The API answers with an error for currencies it doesn't know
        if (response.statusCode() != OK) {
            throw new ExchangeRateException(fromCurrency + " to " + toCurrency + " is not supported.");
        }

        // 3. Read the rate out of the JSON
        try {
            JSONObject rates = new JSONObject(response.body()).getJSONObject("rates");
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
