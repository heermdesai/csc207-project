package use_case.edit_expense;

/**
 * What the controller calls. The interactor implements this.
 */
public interface EditExpenseInputBoundary {
    void execute(EditExpenseInputData inputData);
}
