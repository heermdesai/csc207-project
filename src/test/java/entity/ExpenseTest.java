package entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ExpenseTest {
    private static final String ALICE = "alice@mail.com";
    private static final LocalDate DAY = LocalDate.of(2026, 12, 5);

    /** Builds a converted expense: 75.00 CAD from the given original amount, currency and rate. */
    private static Expense converted(BigDecimal originalAmount, String originalCurrency, BigDecimal rate) {
        return new Expense("e1", "g1", "Dinner", ALICE, List.of(ALICE), new BigDecimal("75.00"), "CAD",
                DAY, new EqualSplitStrategy(), originalAmount, originalCurrency, rate);
    }

    private static String errorFrom(BigDecimal originalAmount, String originalCurrency, BigDecimal rate) {
        return assertThrows(IllegalArgumentException.class,
                () -> converted(originalAmount, originalCurrency, rate)).getMessage();
    }

    @Test
    void validConvertedExpenseKeepsAllValues() {
        final Expense expense = converted(new BigDecimal("50.00"), "EUR", new BigDecimal("1.5"));

        assertEquals(new BigDecimal("75.00"), expense.getAmount());
        assertEquals(new BigDecimal("50.00"), expense.getOriginalAmount());
        assertEquals("EUR", expense.getOriginalCurrency());
        assertEquals(new BigDecimal("1.5"), expense.getExchangeRate());
    }

    @Test
    void sameCurrencyConstructorUsesRateOne() {
        final Expense expense = new Expense("e1", "g1", "Groceries", ALICE, List.of(ALICE), new BigDecimal("30.00"),
                "CAD", DAY, new EqualSplitStrategy());

        assertEquals(new BigDecimal("30.00"), expense.getOriginalAmount());
        assertEquals("CAD", expense.getOriginalCurrency());
        assertEquals(BigDecimal.ONE, expense.getExchangeRate());
    }

    @Test
    void originalAmountMustBeAboveZero() {
        final String message = "Original amount must be greater than zero.";
        assertEquals(message, errorFrom(null, "EUR", new BigDecimal("1.5")));
        assertEquals(message, errorFrom(BigDecimal.ZERO, "EUR", new BigDecimal("1.5")));
        assertEquals(message, errorFrom(new BigDecimal("-5"), "EUR", new BigDecimal("1.5")));
    }

    @Test
    void originalCurrencyCannotBeEmpty() {
        final String message = "Original currency cannot be empty.";
        assertEquals(message, errorFrom(new BigDecimal("50"), null, new BigDecimal("1.5")));
        assertEquals(message, errorFrom(new BigDecimal("50"), "  ", new BigDecimal("1.5")));
    }

    @Test
    void exchangeRateMustBeAboveZero() {
        final String message = "Exchange rate must be greater than zero.";
        assertEquals(message, errorFrom(new BigDecimal("50"), "EUR", null));
        assertEquals(message, errorFrom(new BigDecimal("50"), "EUR", BigDecimal.ZERO));
        assertEquals(message, errorFrom(new BigDecimal("50"), "EUR", new BigDecimal("-1")));
    }
}
