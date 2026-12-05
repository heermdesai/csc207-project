package interface_adapter.delete_group;

import org.junit.jupiter.api.Test;
import use_case.delete_group.DeleteGroupOutputData;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeleteGroupPresenterTest {

    @Test
    void successSaysWhichGroupWasDeleted() {
        final DeleteGroupViewModel viewModel = new DeleteGroupViewModel();
        final boolean[] fired = {false};
        viewModel.addPropertyChangeListener(evt -> fired[0] = true);

        new DeleteGroupPresenter(viewModel).prepareSuccessView(new DeleteGroupOutputData("Trip"));

        assertEquals("Trip", viewModel.getState().getDeletedGroupName());
        assertNull(viewModel.getState().getErrorMessage());
        assertTrue(fired[0]);
    }

    @Test
    void failureShowsTheErrorOnly() {
        final DeleteGroupViewModel viewModel = new DeleteGroupViewModel();

        new DeleteGroupPresenter(viewModel).prepareFailView("This group no longer exists.");

        assertEquals("This group no longer exists.", viewModel.getState().getErrorMessage());
        assertNull(viewModel.getState().getDeletedGroupName());
    }
}
