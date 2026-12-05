package interface_adapter.view_dashboard;

import org.junit.jupiter.api.Test;
import use_case.view_dashboard.GroupBalanceData;
import use_case.view_dashboard.RecentExpenseData;
import use_case.view_dashboard.ViewDashboardOutputData;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ViewDashboardPresenterTest {

    @Test
    void balancesAndExpensesBecomeReadableText() {
        final ViewDashboardViewModel viewModel = new ViewDashboardViewModel();
        new ViewDashboardPresenter(viewModel).prepareSuccessView(new ViewDashboardOutputData(
                List.of(new GroupBalanceData("Roommates", "CAD", new BigDecimal("-45")),
                        new GroupBalanceData("Trip", "USD", new BigDecimal("20.004")),
                        new GroupBalanceData("Book club", "CAD", new BigDecimal("0.001"))),
                List.of(new RecentExpenseData("Groceries", "Roommates", "Heer", false, new BigDecimal("90"),
                                "CAD", LocalDate.of(2026, 11, 30)),
                        new RecentExpenseData("Gas", "Trip", "Saky", true, new BigDecimal("40.5"),
                                "USD", LocalDate.of(2026, 12, 1)))));

        final ViewDashboardState state = viewModel.getState();
        assertNull(state.getErrorMessage());
        assertEquals("You owe 45.00 CAD", state.getBalances().get(0).getText());
        assertEquals(-1, state.getBalances().get(0).getSign());
        assertEquals("You get back 20.00 USD", state.getBalances().get(1).getText());
        assertEquals("Settled up", state.getBalances().get(2).getText());
        assertEquals(0, state.getBalances().get(2).getSign());
        assertEquals("Groceries", state.getRecentExpenses().get(0).getTitle());
        assertEquals("Heer paid 90.00 CAD \u00b7 Roommates \u00b7 Nov 30",
                state.getRecentExpenses().get(0).getDetails());
        assertEquals("You paid 40.50 USD \u00b7 Trip \u00b7 Dec 1", state.getRecentExpenses().get(1).getDetails());
    }

    @Test
    void failureClearsTheCards() {
        final ViewDashboardViewModel viewModel = new ViewDashboardViewModel();
        new ViewDashboardPresenter(viewModel).prepareFailView("You need to be logged in to see your dashboard.");

        assertEquals("You need to be logged in to see your dashboard.", viewModel.getState().getErrorMessage());
        assertTrue(viewModel.getState().getBalances().isEmpty());
    }
}
