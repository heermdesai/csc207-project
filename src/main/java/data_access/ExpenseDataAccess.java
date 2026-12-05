package data_access;

import use_case.add_expense.AddExpenseDataAccessInterface;
import use_case.delete_expense.DeleteExpenseDataAccessInterface;
import use_case.delete_group.DeleteGroupExpensesDataAccessInterface;
import use_case.edit_expense.EditExpenseDataAccessInterface;
import use_case.load_expenses.LoadExpensesDataAccessInterface;
import use_case.settle_up.SettleUpDataAccessInterface;
import use_case.view_balances.ViewBalancesDataAccessInterface;
import use_case.view_dashboard.ViewDashboardExpenseDataAccessInterface;

/**
 * Everything the expense use cases need from storage, combined into one interface
 * so a single storage object (file or Supabase) can serve all of them.
 */
public interface ExpenseDataAccess extends AddExpenseDataAccessInterface, ViewBalancesDataAccessInterface,
        DeleteExpenseDataAccessInterface, EditExpenseDataAccessInterface, LoadExpensesDataAccessInterface,
        ViewDashboardExpenseDataAccessInterface, SettleUpDataAccessInterface,
        DeleteGroupExpensesDataAccessInterface {
}
