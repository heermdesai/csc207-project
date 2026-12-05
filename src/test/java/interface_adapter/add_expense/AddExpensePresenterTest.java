package interface_adapter.add_expense;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AddExpensePresenterTest {

    private static Map<String, BigDecimal> shares(String alice, String bob) {
        final Map<String, BigDecimal> shares = new LinkedHashMap<>();
        shares.put("alice@mail.com", new BigDecimal(alice));
        shares.put("bob@mail.com", new BigDecimal(bob));
        return shares;
    }

    @Test
    void groupCurrencyShowsOneAmount() {
        final String row = AddExpensePresenter.formatRow("Groceries", new BigDecimal("30.00"), "CAD",
                new BigDecimal("30.00"), "CAD", "alice@mail.com", shares("15.00", "15.00"));
        assertEquals("Groceries: 30.00 CAD paid by alice@mail.com (alice@mail.com 15.00, bob@mail.com 15.00)", row);
    }

    @Test
    void foreignCurrencyShowsBothAmounts() {
        final String row = AddExpensePresenter.formatRow("Dinner", new BigDecimal("50.00"), "EUR",
                new BigDecimal("75.00"), "CAD", "alice@mail.com", shares("37.50", "37.50"));
        assertEquals("Dinner: 50.00 EUR \u2192 75.00 CAD paid by alice@mail.com "
                + "(alice@mail.com 37.50, bob@mail.com 37.50)", row);
    }
}
