package interface_adapter.settle_up;

import org.junit.jupiter.api.Test;
import use_case.settle_up.SettleUpOutputData;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SettleUpPresenterTest {

    @Test
    void putsSuccessAndFailureResultsIntoTheViewModel() {
        final SettleUpViewModel viewModel = new SettleUpViewModel();
        final SettleUpPresenter presenter = new SettleUpPresenter(viewModel);
        final SettleUpOutputData.TransferRow transfer = new SettleUpOutputData.TransferRow(
                "bob@mail.com", "alice@mail.com", new BigDecimal("12.50"));

        presenter.prepareSuccessView(new SettleUpOutputData(List.of(transfer), "CAD"));

        assertEquals(1, viewModel.getState().getTransfers().size());
        assertEquals("CAD", viewModel.getState().getCurrencyCode());
        assertFalse(viewModel.getState().isNothingToSettle());
        assertNull(viewModel.getState().getError());
        assertEquals("bob@mail.com", viewModel.getState().getTransfers().get(0).getFromEmail());
        assertEquals("alice@mail.com", viewModel.getState().getTransfers().get(0).getToEmail());
        assertEquals(0, new BigDecimal("12.50").compareTo(
                viewModel.getState().getTransfers().get(0).getAmount()));

        presenter.prepareFailView("Could not load suggestions.");

        assertTrue(viewModel.getState().isNothingToSettle());
        assertEquals("Could not load suggestions.", viewModel.getState().getError());
    }
}
