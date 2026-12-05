package interface_adapter.join_group;

import use_case.join_group.JoinGroupOutputBoundary;
import use_case.join_group.JoinGroupOutputData;

/**
 * Turns the result of Join Group into what the screen shows.
 */
public class JoinGroupPresenter implements JoinGroupOutputBoundary {
    private final JoinGroupViewModel joinGroupViewModel;

    /**
     * Creates a new join group presenter.
     * @param joinGroupViewModel the view model for join group
     */
    public JoinGroupPresenter(JoinGroupViewModel joinGroupViewModel) {
        this.joinGroupViewModel = joinGroupViewModel;
    }

    @Override
    public void prepareSuccessView(JoinGroupOutputData outputData) {
        final JoinGroupState state = this.joinGroupViewModel.getState();
        state.setGroupName(outputData.getGroupName());
        if (outputData.isAlreadyMember()) {
            state.setSuccessMessage("You're already in \u201c" + outputData.getGroupName() + "\u201d.");
        }
        else {
            state.setSuccessMessage("You joined \u201c" + outputData.getGroupName() + "\u201d.");
        }
        state.setErrorMessage(null);
        this.joinGroupViewModel.setState(state);
        this.joinGroupViewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final JoinGroupState state = this.joinGroupViewModel.getState();
        state.setGroupName("");
        state.setSuccessMessage("");
        state.setErrorMessage(errorMessage);
        this.joinGroupViewModel.setState(state);
        this.joinGroupViewModel.firePropertyChanged();
    }
}
