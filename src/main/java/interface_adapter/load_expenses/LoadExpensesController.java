package interface_adapter.load_expenses;

import use_case.load_expenses.LoadExpensesInputBoundary;
import use_case.load_expenses.LoadExpensesInputData;

/**
 * Loads a group's saved expenses into the expense list, e.g. when the group is opened.
 */
public class LoadExpensesController {
    private final LoadExpensesInputBoundary loadExpensesInteractor;

    /**
     * Creates a new load expenses controller.
     * @param loadExpensesInteractor the load expenses interactor
     */
    public LoadExpensesController(LoadExpensesInputBoundary loadExpensesInteractor) {
        this.loadExpensesInteractor = loadExpensesInteractor;
    }

    /**
     * Starts the Load Expenses use case with what the user entered.
     * @param groupId the group id
     */
    public void execute(String groupId) {
        this.loadExpensesInteractor.execute(new LoadExpensesInputData(groupId));
    }
}
