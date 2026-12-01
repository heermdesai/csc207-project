package interface_adapter.delete_group;

import use_case.delete_group.DeleteGroupOutputBoundary;
import use_case.delete_group.DeleteGroupOutputData;

/**
 * Tells the group page whether the group was deleted.
 */
public class DeleteGroupPresenter implements DeleteGroupOutputBoundary {
    private final DeleteGroupViewModel deleteGroupViewModel;

    public DeleteGroupPresenter(DeleteGroupViewModel deleteGroupViewModel) {
        this.deleteGroupViewModel = deleteGroupViewModel;
    }

    @Override
    public void prepareSuccessView(DeleteGroupOutputData outputData) {
        DeleteGroupState state = new DeleteGroupState();
        state.setDeletedGroupName(outputData.getGroupName());
        deleteGroupViewModel.setState(state);
        deleteGroupViewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        DeleteGroupState state = new DeleteGroupState();
        state.setErrorMessage(errorMessage);
        deleteGroupViewModel.setState(state);
        deleteGroupViewModel.firePropertyChanged();
    }
}
