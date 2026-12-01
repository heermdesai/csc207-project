package interface_adapter.load_expenses;

import use_case.load_expenses.LoadExpensesInputBoundary;
import use_case.load_expenses.LoadExpensesInputData;

/**
 * Loads a group's saved expenses into the expense list, e.g. when the group is opened.
 */
public class LoadExpensesController {
    private final LoadExpensesInputBoundary loadExpensesInteractor;

    public LoadExpensesController(LoadExpensesInputBoundary loadExpensesInteractor) {
        this.loadExpensesInteractor = loadExpensesInteractor;
    }

    public void execute(String groupId) {
        loadExpensesInteractor.execute(new LoadExpensesInputData(groupId));
    }
}
