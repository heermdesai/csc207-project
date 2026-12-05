package use_case;

/**
 * Thrown when an exchange rate can't be found. The message is shown to the user.
 */
public class ExchangeRateException extends Exception {

    public ExchangeRateException(String message) {
        super(message);
    }
}
