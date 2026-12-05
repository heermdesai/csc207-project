package interface_adapter.settle_up;

import use_case.settle_up.SettleUpOutputBoundary;
import use_case.settle_up.SettleUpOutputData;

import java.util.ArrayList;
import java.util.List;

/**
 * Converts use-case results into state for the Settle Up view.
 */
public class SettleUpPresenter implements SettleUpOutputBoundary {

    private final SettleUpViewModel viewModel;

    /**
     * Creates a new settle up presenter.
     * @param viewModel the view model
     */
    public SettleUpPresenter(SettleUpViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(SettleUpOutputData outputData) {
        final SettleUpState state = new SettleUpState();
        final List<SettleUpState.PaymentRow> rows = new ArrayList<>();
        for (SettleUpOutputData.TransferRow transfer : outputData.getTransfers()) {
            rows.add(new SettleUpState.PaymentRow(transfer.getFromEmail(), transfer.getToEmail(),
                    transfer.getAmount()));
        }
        state.setTransfers(rows);
        state.setCurrencyCode(outputData.getCurrencyCode());
        this.viewModel.setState(state);
        this.viewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final SettleUpState state = new SettleUpState();
        state.setError(errorMessage);
        this.viewModel.setState(state);
        this.viewModel.firePropertyChanged();
    }
}
