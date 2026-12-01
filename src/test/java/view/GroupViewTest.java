package view;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GroupViewTest {

    @Test
    void positiveBalanceGetsMoneyBack() {
        assertEquals("gets back 30.00 CAD", GroupView.describe("30.00 CAD"));
    }

    @Test
    void negativeBalanceOwes() {
        assertEquals("owes 15.50 CAD", GroupView.describe("-15.50 CAD"));
    }

    @Test
    void zeroBalanceIsSettledUp() {
        assertEquals("settled up", GroupView.describe("0.00 CAD"));
        assertEquals("settled up", GroupView.describe("-0.00 CAD"));
    }
}
