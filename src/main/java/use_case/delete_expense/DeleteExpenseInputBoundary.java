package use_case.delete_expense;

/**
 * What the controller calls. The interactor implements this.
 */
public interface DeleteExpenseInputBoundary {
    void execute(DeleteExpenseInputData inputData);
}
