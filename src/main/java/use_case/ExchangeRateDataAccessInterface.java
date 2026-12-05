package use_case;

import java.math.BigDecimal;

/**
 * Gives the exchange rate between two currencies.
 * Used by Add Expense and Edit Expense when someone enters an amount in another currency.
 */
public interface ExchangeRateDataAccessInterface {

    /**
     * How much 1 unit of fromCurrency is worth in toCurrency (e.g. EUR to CAD = 1.46).
     * @param fromCurrency the currency the user typed, like "EUR"
     * @param toCurrency the group's currency, like "CAD"
     * @return the rate
     * @throws ExchangeRateException if the rate can't be found (no internet, unknown currency, ...)
     */
    BigDecimal getRate(String fromCurrency, String toCurrency) throws ExchangeRateException;
}
