package data_access;

import entity.Group;
import entity.Settlement;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class InMemoryExpenseDataAccessObjectTest {

    @Test
    void storesSettlementsAndReturnsDataForTheRequestedGroup() {
        final InMemoryExpenseDataAccessObject storage = new InMemoryExpenseDataAccessObject();
        final Group group = new Group("g1", "Roommates", "ABC123", "CAD", "alice@mail.com");
        storage.addGroup(group);
        storage.setCurrentEmail("alice@mail.com");

        final Settlement settlement = new Settlement("s1", "g1", "bob@mail.com", "alice@mail.com",
                new BigDecimal("10.00"), LocalDate.of(2026, 1, 1));
        storage.saveSettlement(settlement);

        assertEquals("alice@mail.com", storage.getCurrentEmail());
        assertEquals(List.of(settlement), storage.getSettlements("g1"));
        assertEquals(0, storage.getSettlements("other-group").size());
    }
}
