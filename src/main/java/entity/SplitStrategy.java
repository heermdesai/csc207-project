package entity;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * A way of dividing an expense between people.
 * Equal split is the only one for now; a percentage split could be added later
 * as another class without changing Expense.
 */
public interface SplitStrategy {
    /**
     * Splits.
     * @param total the total
     * @param participantEmails the participant emails
     * @return the map of string to big decimal
     */
    Map<String, BigDecimal> split(BigDecimal total, List<String> participantEmails);
}
