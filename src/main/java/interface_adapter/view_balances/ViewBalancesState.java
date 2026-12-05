package interface_adapter.view_balances;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Display state for the balances screen.
 */
public class ViewBalancesState {

    private List<String> balanceLines = new ArrayList<>();
    private boolean allSettledUp;
    private String error;

    /**
     * Returns the balance lines.
     * @return the balance lines
     */
    public List<String> getBalanceLines() {
        return Collections.unmodifiableList(this.balanceLines);
    }

    /**
     * Sets the balance lines.
     * @param balanceLines the new balance lines
     */
    public void setBalanceLines(List<String> balanceLines) {
        this.balanceLines = new ArrayList<>(balanceLines);
    }

    /**
     * Returns whether this view balances state is all settled up.
     * @return true if all settled up, false otherwise
     */
    public boolean isAllSettledUp() {
        return this.allSettledUp;
    }

    /**
     * Sets the all settled up.
     * @param allSettledUp the new all settled up
     */
    public void setAllSettledUp(boolean allSettledUp) {
        this.allSettledUp = allSettledUp;
    }

    /**
     * Returns the error.
     * @return the error
     */
    public String getError() {
        return this.error;
    }

    /**
     * Sets the error.
     * @param error the new error
     */
    public void setError(String error) {
        this.error = error;
    }
}
