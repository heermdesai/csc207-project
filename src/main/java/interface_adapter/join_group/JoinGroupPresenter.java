package interface_adapter.join_group;

import use_case.join_group.JoinGroupOutputBoundary;
import use_case.join_group.JoinGroupOutputData;

/**
 * Turns the result of Join Group into what the screen shows.
 */
public class JoinGroupPresenter implements JoinGroupOutputBoundary {
    private final JoinGroupViewModel joinGroupViewModel;

    public JoinGroupPresenter(JoinGroupViewModel joinGroupViewModel) {
        this.joinGroupViewModel = joinGroupViewModel;
    }

    @Override
    public void prepareSuccessView(JoinGroupOutputData outputData) {
        JoinGroupState state = joinGroupViewModel.getState();
        state.setGroupName(outputData.getGroupName());
        if (outputData.isAlreadyMember()) {
            state.setSuccessMessage("You're already in \u201c" + outputData.getGroupName() + "\u201d.");
        }
        else {
            state.setSuccessMessage("You joined \u201c" + outputData.getGroupName() + "\u201d.");
        }
        state.setErrorMessage(null);
        joinGroupViewModel.setState(state);
        joinGroupViewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        JoinGroupState state = joinGroupViewModel.getState();
        state.setGroupName("");
        state.setSuccessMessage("");
        state.setErrorMessage(errorMessage);
        joinGroupViewModel.setState(state);
        joinGroupViewModel.firePropertyChanged();
    }
}
