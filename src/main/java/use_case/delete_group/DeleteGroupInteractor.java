package use_case.delete_group;

import entity.Group;

import java.util.Locale;

/**
 * The Delete Group use case: only the person who created a group can delete it.
 * Its expenses and settlements are removed too, so nothing is left pointing at a missing group.
 */
public class DeleteGroupInteractor implements DeleteGroupInputBoundary {
    private final DeleteGroupDataAccessInterface groupDataAccess;
    private final DeleteGroupExpensesDataAccessInterface expenseDataAccess;
    private final DeleteGroupOutputBoundary presenter;

    public DeleteGroupInteractor(DeleteGroupDataAccessInterface groupDataAccess,
                                 DeleteGroupExpensesDataAccessInterface expenseDataAccess,
                                 DeleteGroupOutputBoundary presenter) {
        this.groupDataAccess = groupDataAccess;
        this.expenseDataAccess = expenseDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(DeleteGroupInputData inputData) {
        String email = inputData.getEmail() == null ? "" : inputData.getEmail().trim().toLowerCase(Locale.ROOT);
        if (email.isEmpty()) {
            presenter.prepareFailView("You need to be logged in to delete a group.");
            return;
        }

        Group group = groupDataAccess.getGroup(inputData.getGroupId());
        if (group == null) {
            presenter.prepareFailView("This group no longer exists.");
            return;
        }

        if (!email.equals(group.getCreatorEmail())) {
            presenter.prepareFailView("Only the person who created “" + group.getName()
                    + "” can delete it.");
            return;
        }

        expenseDataAccess.deleteAllForGroup(group.getId());
        groupDataAccess.deleteGroup(group.getId());
        presenter.prepareSuccessView(new DeleteGroupOutputData(group.getName()));
    }
}
