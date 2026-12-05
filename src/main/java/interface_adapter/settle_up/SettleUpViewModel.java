package interface_adapter.settle_up;

import interface_adapter.ViewModel;

/**
 * View model for the Settle Up screen.
 */
public class SettleUpViewModel extends ViewModel<SettleUpState> {

    public static final String VIEW_NAME = "settle up";

    /**
     * Creates a new settle up view model.
     */
    public SettleUpViewModel() {
        super(VIEW_NAME);
        setState(new SettleUpState());
    }
}
