package entity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Finds a smallest set of payments that clears a group's balances.
 */
public class TransferSuggester {

    /**
     * Suggests.
     * @param balances the balances
     * @return the list of suggested transfers
     */
    public List<SuggestedTransfer> suggest(Map<String, BigDecimal> balances) {
        final List<String> emails = new ArrayList<>(balances.keySet());
        final List<BigDecimal> remaining = new ArrayList<>(balances.values());
        final List<SuggestedTransfer> best = new ArrayList<>();
        best.addAll(findBest(emails, remaining, new ArrayList<>(), null));
        return best;
    }

    private List<SuggestedTransfer> findBest(List<String> emails, List<BigDecimal> balances,
                                             List<SuggestedTransfer> payments,
                                             List<SuggestedTransfer> best) {
        final int first = firstNonZero(balances);
        if (first == -1) {
            if (best == null || payments.size() < best.size()) {
                return new ArrayList<>(payments);
            }
            return best;
        }
        if (best != null && payments.size() >= best.size()) {
            return best;
        }

        final BigDecimal firstBalance = balances.get(first);
        BigDecimal previousOtherBalance = null;
        for (int other = first + 1; other < balances.size(); other++) {
            final BigDecimal otherBalance = balances.get(other);
            if (firstBalance.signum() == otherBalance.signum() || otherBalance.signum() == 0) {
                continue;
            }
            // Equal balances lead to the same result, so try that choice only once.
            if (previousOtherBalance != null && previousOtherBalance.compareTo(otherBalance) == 0) {
                continue;
            }
            previousOtherBalance = otherBalance;

            final BigDecimal amount = firstBalance.abs().min(otherBalance.abs());
            SuggestedTransfer payment;
            if (firstBalance.signum() < 0) {
                payment = new SuggestedTransfer(emails.get(first), emails.get(other), amount);
                balances.set(first, firstBalance.add(amount));
                balances.set(other, otherBalance.subtract(amount));
            }
            else {
                payment = new SuggestedTransfer(emails.get(other), emails.get(first), amount);
                balances.set(first, firstBalance.subtract(amount));
                balances.set(other, otherBalance.add(amount));
            }

            payments.add(payment);
            best = findBest(emails, balances, payments, best);
            payments.remove(payments.size() - 1);
            balances.set(first, firstBalance);
            balances.set(other, otherBalance);
        }
        List<SuggestedTransfer> result = best;
        if (result == null) {
            result = new ArrayList<>();
        }
        return result;
    }

    private int firstNonZero(List<BigDecimal> balances) {
        for (int i = 0; i < balances.size(); i++) {
            if (balances.get(i).signum() != 0) {
                return i;
            }
        }
        return -1;
    }
}
