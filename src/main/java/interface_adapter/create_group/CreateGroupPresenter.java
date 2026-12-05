package interface_adapter.create_group;

import use_case.create_group.CreateGroupOutputBoundary;
import use_case.create_group.CreateGroupOutputData;

/**
 * Turns the result of Create Group into what the screen shows.
 */
public class CreateGroupPresenter implements CreateGroupOutputBoundary {
    private final CreateGroupViewModel createGroupViewModel;

    /**
     * Creates a new create group presenter.
     * @param createGroupViewModel the view model for create group
     */
    public CreateGroupPresenter(CreateGroupViewModel createGroupViewModel) {
        this.createGroupViewModel = createGroupViewModel;
    }

    @Override
    public void prepareSuccessView(CreateGroupOutputData outputData) {
        final CreateGroupState state = this.createGroupViewModel.getState();
        state.setGroupName(outputData.getGroupName());
        state.setJoinCode(outputData.getJoinCode());
        state.setErrorMessage(null);
        this.createGroupViewModel.setState(state);
        this.createGroupViewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final CreateGroupState state = this.createGroupViewModel.getState();
        state.setJoinCode("");
        state.setErrorMessage(errorMessage);
        this.createGroupViewModel.setState(state);
        this.createGroupViewModel.firePropertyChanged();
    }
}