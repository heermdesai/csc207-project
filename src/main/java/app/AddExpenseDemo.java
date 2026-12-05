package app;

import data_access.FrankfurterExchangeRateDataAccessObject;
import data_access.InMemoryExpenseDataAccessObject;
import entity.EqualSplitStrategy;
import entity.Group;
import interface_adapter.add_expense.AddExpenseController;
import interface_adapter.add_expense.AddExpensePresenter;
import interface_adapter.add_expense.AddExpenseState;
import interface_adapter.add_expense.AddExpenseViewModel;
import interface_adapter.delete_expense.DeleteExpenseController;
import interface_adapter.delete_expense.DeleteExpensePresenter;
import interface_adapter.edit_expense.EditExpenseController;
import interface_adapter.edit_expense.EditExpensePresenter;
import use_case.add_expense.AddExpenseInteractor;
import use_case.delete_expense.DeleteExpenseInteractor;
import use_case.edit_expense.EditExpenseInteractor;
import view.AddExpenseView;

import javax.swing.JFrame;

/**
 * Temporary: opens just the Add Expense screen with a made-up group,
 * so it can be tried before the group page exists. Delete once it's wired into AppBuilder.
 */
public class AddExpenseDemo {
    /**
     * Starts the program.
     * @param args the command-line arguments (not used)
     */
    public static void main(String[] args) {
        // A made-up group, since Create Group isn't finished yet
        final InMemoryExpenseDataAccessObject dataAccessObject = new InMemoryExpenseDataAccessObject();
        final Group group = new Group("g1", "Roommates", "ABC123", "CAD", "alice@mail.com");
        group.addMember("bob@mail.com");
        group.addMember("chen@mail.com");
        dataAccessObject.addGroup(group);

        // Build the pieces and connect them (what AppBuilder will do)
        final AddExpenseViewModel viewModel = new AddExpenseViewModel();
        final AddExpenseView view = new AddExpenseView(viewModel);
        final AddExpensePresenter presenter = new AddExpensePresenter(viewModel);
        final FrankfurterExchangeRateDataAccessObject exchangeRates = new FrankfurterExchangeRateDataAccessObject();
        final AddExpenseInteractor interactor = new AddExpenseInteractor(dataAccessObject, presenter,
                new EqualSplitStrategy(), exchangeRates);
        view.setAddExpenseController(new AddExpenseController(interactor));

        // Delete Expense uses the same storage and the same screen
        final DeleteExpensePresenter deletePresenter = new DeleteExpensePresenter(viewModel);
        final DeleteExpenseInteractor deleteInteractor = new DeleteExpenseInteractor(dataAccessObject, deletePresenter);
        view.setDeleteExpenseController(new DeleteExpenseController(deleteInteractor));

        // Edit Expense also uses the same storage and the same screen
        final EditExpensePresenter editPresenter = new EditExpensePresenter(viewModel);
        final EditExpenseInteractor editInteractor = new EditExpenseInteractor(dataAccessObject, editPresenter,
                new EqualSplitStrategy(), exchangeRates);
        view.setEditExpenseController(new EditExpenseController(editInteractor));

        // What the group page will do when someone opens a group
        final AddExpenseState state = viewModel.getState();
        state.setGroupId(group.getId());
        state.setBaseCurrency(group.getBaseCurrency());
        state.setMemberEmails(group.getMemberEmails());
        viewModel.setState(state);
        viewModel.firePropertyChanged();

        final JFrame frame = new JFrame("Splitter: Add Expense");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(view);
        frame.setSize(720, 480);
        frame.setVisible(true);
    }
}
