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
        supabase = new FakeSupabaseServer();
        supabase.start();
        dao = new SupabaseGroupDataAccessObject(supabase.client());
    }

    @AfterEach
    void tearDown() {
        supabase.stop();
    }

    @Test
    void savedGroupCanBeFoundByJoinCodeAndId() {
        dao.save(new Group("g1", "Roommates", "ABC234", "CAD", "a@mail.com"));

        assertTrue(dao.existsByJoinCode("ABC234"));
        assertEquals("Roommates", dao.getByJoinCode("ABC234").getName());
        assertEquals("ABC234", dao.getGroup("g1").getJoinCode());
    }

    @Test
    void unknownJoinCodeDoesNotExist() {
        assertFalse(dao.existsByJoinCode("ZZZ999"));
        assertNull(dao.getByJoinCode("ZZZ999"));
        assertNull(dao.getGroup("nope"));
    }

    @Test
    void savingAgainUpdatesTheMembers() {
        Group trip = new Group("g1", "Trip", "XYZ789", "USD", "a@mail.com");
        dao.save(trip);
        trip.addMember("b@mail.com");
        dao.save(trip);

        assertEquals(List.of("a@mail.com", "b@mail.com"), dao.getByJoinCode("XYZ789").getMemberEmails());
        assertEquals(1, supabase.rowCount("groups"));
    }

    @Test
    void findsOnlyGroupsTheEmailBelongsTo() {
        Group trip = new Group("g1", "Trip", "XYZ789", "USD", "a@mail.com");
        trip.addMember("b@mail.com");
        dao.save(trip);
        dao.save(new Group("g2", "Other", "ABC234", "CAD", "c@mail.com"));

        assertEquals(1, dao.getGroupsForMember("B@Mail.com").size());
        assertEquals("Trip", dao.getGroupsForMember("b@mail.com").get(0).getName());
        assertTrue(dao.getGroupsForMember("nobody@mail.com").isEmpty());
    }

    @Test
    void anotherComputerSeesTheSameGroups() {
        dao.save(new Group("g1", "Trip", "XYZ789", "USD", "a@mail.com"));

        SupabaseGroupDataAccessObject otherLaptop = new SupabaseGroupDataAccessObject(supabase.client());

        assertEquals("Trip", otherLaptop.getByJoinCode("XYZ789").getName());
    }

    @Test
    void wrongKeyIsReported() {
        SupabaseGroupDataAccessObject wrongKey = new SupabaseGroupDataAccessObject(supabase.client("wrong"));

        assertThrows(RuntimeException.class, () -> wrongKey.existsByJoinCode("ABC234"));
    }

    @Test
    void deletedGroupIsGone() {
        dao.save(new Group("g1", "Trip", "XYZ789", "USD", "a@mail.com"));
        dao.save(new Group("g2", "Other", "ABC234", "CAD", "a@mail.com"));

        dao.deleteGroup("g1");

        assertNull(dao.getGroup("g1"));
        assertEquals(1, supabase.rowCount("groups"));
    }
}
