package entity;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Tests the Settlement entity's business rules: nobody can pay themselves,
 * and the amount must be more than zero.
 */
class SettlementTest {
    private static final LocalDate DAY = LocalDate.of(2026, 12, 5);

    @Test
    void validSettlementKeepsItsValues() {
        final Settlement settlement = new Settlement("s1", "g1", "bob@mail.com", "alice@mail.com",
                new BigDecimal("55.00"), DAY);

        assertEquals("s1", settlement.getId());
        assertEquals("g1", settlement.getGroupId());
        assertEquals("bob@mail.com", settlement.getFromEmail());
        assertEquals("alice@mail.com", settlement.getToEmail());
        assertEquals(new BigDecimal("55.00"), settlement.getAmount());
        assertEquals(DAY, settlement.getDate());
    }

    @Test
    void memberCannotPayThemselves() {
        final IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> new Settlement("s1", "g1", "bob@mail.com", "bob@mail.com", new BigDecimal("10"), DAY));
        assertEquals("A member cannot pay themselves.", error.getMessage());
    }

    @Test
    void amountMustBeMoreThanZero() {
        final IllegalArgumentException zero = assertThrows(IllegalArgumentException.class,
                () -> new Settlement("s1", "g1", "bob@mail.com", "alice@mail.com", BigDecimal.ZERO, DAY));
        assertEquals("Settlement amount must be positive.", zero.getMessage());

        assertThrows(IllegalArgumentException.class,
                () -> new Settlement("s1", "g1", "bob@mail.com", "alice@mail.com", new BigDecimal("-5"), DAY));
    }
}
