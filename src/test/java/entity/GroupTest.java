package entity;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the Group entity: the creator is the first member, emails are compared without
 * case or spaces, and nobody is added twice.
 */
class GroupTest {

    private static Group trip() {
        return new Group("g1", "Trip", "K7X2QP", "CAD", "alice@mail.com");
    }

    @Test
    void creatorIsTheFirstMember() {
        final Group group = trip();

        assertEquals("Trip", group.getName());
        assertEquals("K7X2QP", group.getJoinCode());
        assertEquals("CAD", group.getBaseCurrency());
        assertEquals("alice@mail.com", group.getCreatorEmail());
        assertEquals(List.of("alice@mail.com"), group.getMemberEmails());
    }

    @Test
    void addedMembersAreKeptInOrder() {
        final Group group = trip();
        group.addMember("bob@mail.com");
        group.addMember("chen@mail.com");

        assertEquals(List.of("alice@mail.com", "bob@mail.com", "chen@mail.com"), group.getMemberEmails());
    }

    @Test
    void emailsIgnoreCaseAndSpaces() {
        final Group group = new Group("g1", "Trip", "K7X2QP", "CAD", "  Alice@Mail.com ");
        group.addMember(" BOB@mail.com");

        assertEquals("alice@mail.com", group.getCreatorEmail());
        assertTrue(group.isMember("ALICE@MAIL.COM"));
        assertTrue(group.isMember("bob@mail.com"));
        assertFalse(group.isMember("chen@mail.com"));
    }

    @Test
    void addingSomeoneTwiceDoesNothing() {
        final Group group = trip();
        group.addMember("bob@mail.com");
        group.addMember("Bob@Mail.com");

        assertEquals(2, group.getMemberEmails().size());
    }

    @Test
    void memberListCannotBeChangedFromOutside() {
        final Group group = trip();
        group.getMemberEmails().add("hacker@mail.com");

        assertFalse(group.isMember("hacker@mail.com"));
    }
}
