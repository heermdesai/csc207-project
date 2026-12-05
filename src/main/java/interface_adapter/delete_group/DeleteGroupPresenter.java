package interface_adapter.delete_group;

import use_case.delete_group.DeleteGroupOutputBoundary;
import use_case.delete_group.DeleteGroupOutputData;

/**
 * Tells the group page whether the group was deleted.
 */
public class DeleteGroupPresenter implements DeleteGroupOutputBoundary {
    private final DeleteGroupViewModel deleteGroupViewModel;

    /**
     * Creates a new delete group presenter.
     * @param deleteGroupViewModel the view model for delete group
     */
    public DeleteGroupPresenter(DeleteGroupViewModel deleteGroupViewModel) {
        this.deleteGroupViewModel = deleteGroupViewModel;
    }

    @Override
    public void prepareSuccessView(DeleteGroupOutputData outputData) {
        final DeleteGroupState state = new DeleteGroupState();
        state.setDeletedGroupName(outputData.getGroupName());
        this.deleteGroupViewModel.setState(state);
        this.deleteGroupViewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final DeleteGroupState state = new DeleteGroupState();
        state.setErrorMessage(errorMessage);
        this.deleteGroupViewModel.setState(state);
        this.deleteGroupViewModel.firePropertyChanged();
    }
}
