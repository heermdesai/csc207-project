package use_case;

import java.math.BigDecimal;

/**
 * A pretend exchange-rate service for tests, so tests don't need the internet.
 * Always gives the same rate, or fails if told to, and counts how often it was asked.
 */
public class FakeExchangeRates implements ExchangeRateDataAccessInterface {
    private BigDecimal rate = new BigDecimal("1.5");
    private boolean fail = false;
    private int calls = 0;

    /**
     * Sets the rate.
     * @param rate the new rate
     */
    public void setRate(String rate) {
        this.rate = new BigDecimal(rate);
    }

    /**
     * Sets the fail.
     * @param fail the new fail
     */
    public void setFail(boolean fail) {
        this.fail = fail;
    }

    /**
     * Returns the calls.
     * @return the calls
     */
    public int getCalls() {
        return this.calls;
    }

    @Override
    public BigDecimal getRate(String fromCurrency, String toCurrency) throws ExchangeRateException {
        this.calls++;
        if (this.fail) {
            throw new ExchangeRateException("Couldn't get the exchange rate. Check your internet connection.");
        }
        return this.rate;
    }
}
