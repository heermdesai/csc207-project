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

    /**
     * Creates a new delete group interactor.
     * @param groupDataAccess the storage to use
     * @param expenseDataAccess the storage to use
     * @param presenter the presenter
     */
    public DeleteGroupInteractor(DeleteGroupDataAccessInterface groupDataAccess,
                                 DeleteGroupExpensesDataAccessInterface expenseDataAccess,
                                 DeleteGroupOutputBoundary presenter) {
        this.groupDataAccess = groupDataAccess;
        this.expenseDataAccess = expenseDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(DeleteGroupInputData inputData) {
        String email = "";
        if (inputData.getEmail() != null) {
            email = inputData.getEmail().trim().toLowerCase(Locale.ROOT);
        }
        Group group = null;
        if (!email.isEmpty()) {
            group = this.groupDataAccess.getGroup(inputData.getGroupId());
        }

        if (email.isEmpty()) {
            this.presenter.prepareFailView("You need to be logged in to delete a group.");
        }
        else if (group == null) {
            this.presenter.prepareFailView("This group no longer exists.");
        }
        else if (!email.equals(group.getCreatorEmail())) {
            this.presenter.prepareFailView("Only the person who created \u201c" + group.getName()
                    + "\u201d can delete it.");
        }
        else {
            this.expenseDataAccess.deleteAllForGroup(group.getId());
            this.groupDataAccess.deleteGroup(group.getId());
            this.presenter.prepareSuccessView(new DeleteGroupOutputData(group.getName()));
        }
    }
}
