package data_access;

import use_case.add_expense.AddExpenseDataAccessInterface;
import use_case.view_balances.ViewBalancesDataAccessInterface;

public interface ExpenseDataAccess extends AddExpenseDataAccessInterface, ViewBalancesDataAccessInterface {
}
