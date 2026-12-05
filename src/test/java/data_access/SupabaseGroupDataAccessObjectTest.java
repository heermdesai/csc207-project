package data_access;

import entity.Group;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SupabaseGroupDataAccessObjectTest {
    private FakeSupabaseServer supabase;
    private SupabaseGroupDataAccessObject dao;

    @BeforeEach
    void setUp() throws IOException {
        this.supabase = new FakeSupabaseServer();
        this.supabase.start();
        this.dao = new SupabaseGroupDataAccessObject(this.supabase.client());
    }

    @AfterEach
    void tearDown() {
        this.supabase.stop();
    }

    @Test
    void savedGroupCanBeFoundByJoinCodeAndId() {
        this.dao.save(new Group("g1", "Roommates", "ABC234", "CAD", "a@mail.com"));

        assertTrue(this.dao.existsByJoinCode("ABC234"));
        assertEquals("Roommates", this.dao.getByJoinCode("ABC234").getName());
        assertEquals("ABC234", this.dao.getGroup("g1").getJoinCode());
    }

    @Test
    void unknownJoinCodeDoesNotExist() {
        assertFalse(this.dao.existsByJoinCode("ZZZ999"));
        assertNull(this.dao.getByJoinCode("ZZZ999"));
        assertNull(this.dao.getGroup("nope"));
    }

    @Test
    void savingAgainUpdatesTheMembers() {
        final Group trip = new Group("g1", "Trip", "XYZ789", "USD", "a@mail.com");
        this.dao.save(trip);
        trip.addMember("b@mail.com");
        this.dao.save(trip);

        assertEquals(List.of("a@mail.com", "b@mail.com"), this.dao.getByJoinCode("XYZ789").getMemberEmails());
        assertEquals(1, this.supabase.rowCount("groups"));
    }

    @Test
    void findsOnlyGroupsTheEmailBelongsTo() {
        final Group trip = new Group("g1", "Trip", "XYZ789", "USD", "a@mail.com");
        trip.addMember("b@mail.com");
        this.dao.save(trip);
        this.dao.save(new Group("g2", "Other", "ABC234", "CAD", "c@mail.com"));

        assertEquals(1, this.dao.getGroupsForMember("B@Mail.com").size());
        assertEquals("Trip", this.dao.getGroupsForMember("b@mail.com").get(0).getName());
        assertTrue(this.dao.getGroupsForMember("nobody@mail.com").isEmpty());
    }

    @Test
    void anotherComputerSeesTheSameGroups() {
        this.dao.save(new Group("g1", "Trip", "XYZ789", "USD", "a@mail.com"));

        final SupabaseGroupDataAccessObject otherLaptop = new SupabaseGroupDataAccessObject(this.supabase.client());

        assertEquals("Trip", otherLaptop.getByJoinCode("XYZ789").getName());
    }

    @Test
    void wrongKeyIsReported() {
        final SupabaseGroupDataAccessObject wrongKey = new SupabaseGroupDataAccessObject(this.supabase.client("wrong"));

        assertThrows(RuntimeException.class, () -> wrongKey.existsByJoinCode("ABC234"));
    }

    @Test
    void deletedGroupIsGone() {
        this.dao.save(new Group("g1", "Trip", "XYZ789", "USD", "a@mail.com"));
        this.dao.save(new Group("g2", "Other", "ABC234", "CAD", "a@mail.com"));

        this.dao.deleteGroup("g1");

        assertNull(this.dao.getGroup("g1"));
        assertEquals(1, this.supabase.rowCount("groups"));
    }
}
