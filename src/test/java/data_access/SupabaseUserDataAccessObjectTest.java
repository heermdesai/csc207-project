package data_access;

import entity.UserFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SupabaseUserDataAccessObjectTest {
    private FakeSupabaseServer supabase;
    private SupabaseUserDataAccessObject dao;
    private final UserFactory userFactory = new UserFactory();

    @BeforeEach
    void setUp() throws IOException {
        supabase = new FakeSupabaseServer();
        supabase.start();
        dao = new SupabaseUserDataAccessObject(supabase.client(), userFactory);
    }

    @AfterEach
    void tearDown() {
        supabase.stop();
    }

    @Test
    void savedUserCanBeFoundAndTheirPasswordChecked() {
        dao.save(userFactory.create("Anahita", "anahita@mail.com", "password123"));

        assertTrue(dao.existsByEmail("anahita@mail.com"));
        assertTrue(dao.get("anahita@mail.com").checkPassword("password123"));
        assertEquals("Anahita", dao.get("anahita@mail.com").getName());
        assertEquals("Anahita", dao.getName("anahita@mail.com"));
        assertFalse(dao.get("anahita@mail.com").checkPassword("wrongpass"));
    }

    @Test
    void onlyTheHashIsStoredOnline() {
        dao.save(userFactory.create("Anahita", "anahita@mail.com", "password123"));

        String stored = supabase.row("users", "anahita@mail.com").getString("password_hash");
        assertFalse(stored.contains("password123"));
        assertFalse(supabase.row("users", "anahita@mail.com").has("password"));
    }

    @Test
    void unknownEmailDoesNotExist() {
        assertFalse(dao.existsByEmail("nobody@mail.com"));
        assertNull(dao.get("nobody@mail.com"));
    }

    @Test
    void accountMadeOnOneComputerCanLogInOnAnother() {
        dao.save(userFactory.create("Anahita", "anahita@mail.com", "password123"));

        SupabaseUserDataAccessObject otherLaptop = new SupabaseUserDataAccessObject(supabase.client(), userFactory);

        assertTrue(otherLaptop.get("anahita@mail.com").checkPassword("password123"));
    }

    @Test
    void whoIsLoggedInStaysOnThisComputer() {
        dao.setCurrentEmail("anahita@mail.com");
        SupabaseUserDataAccessObject otherLaptop = new SupabaseUserDataAccessObject(supabase.client(), userFactory);

        assertEquals("anahita@mail.com", dao.getCurrentEmail());
        assertNull(otherLaptop.getCurrentEmail());
        assertEquals(0, supabase.rowCount("users"));
    }
}
