package entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TransferSuggesterTest {

    @Test
    void findsTheSmallestNumberOfPayments() {
        final Map<String, BigDecimal> balances = new LinkedHashMap<>();
        balances.put("owed-four@mail.com", new BigDecimal("4"));
        balances.put("owed-three@mail.com", new BigDecimal("3"));
        balances.put("owed-two@mail.com", new BigDecimal("2"));
        balances.put("owes-five@mail.com", new BigDecimal("-5"));
        balances.put("owes-four@mail.com", new BigDecimal("-4"));

        final List<SuggestedTransfer> transfers = new TransferSuggester().suggest(balances);

        assertEquals(3, transfers.size());
        final Map<String, BigDecimal> afterPayments = new LinkedHashMap<>(balances);
        for (SuggestedTransfer transfer : transfers) {
            afterPayments.merge(transfer.getFromEmail(), transfer.getAmount(), BigDecimal::add);
            afterPayments.merge(transfer.getToEmail(), transfer.getAmount().negate(), BigDecimal::add);
        }
        assertTrue(afterPayments.values().stream().allMatch(amount -> amount.signum() == 0));
    }

    @Test
    void personOwedMoneyListedFirstStillGetsPaid() {
        final Map<String, BigDecimal> balances = new LinkedHashMap<>();
        balances.put("alice@mail.com", new BigDecimal("40.00"));
        balances.put("bob@mail.com", new BigDecimal("-15.00"));
        balances.put("chen@mail.com", new BigDecimal("-25.00"));

        final List<SuggestedTransfer> transfers = new TransferSuggester().suggest(balances);

        assertEquals(2, transfers.size());
        for (SuggestedTransfer transfer : transfers) {
            assertEquals("alice@mail.com", transfer.getToEmail());
        }
    }

    @Test
    void noBalancesMeansNoPayments() {
        final Map<String, BigDecimal> balances = new LinkedHashMap<>();
        balances.put("alice@mail.com", BigDecimal.ZERO);
        balances.put("bob@mail.com", BigDecimal.ZERO);

        assertEquals(0, new TransferSuggester().suggest(balances).size());
    }
}
