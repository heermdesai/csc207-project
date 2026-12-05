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
        this.supabase = new FakeSupabaseServer();
        this.supabase.start();
        this.dao = new SupabaseUserDataAccessObject(this.supabase.client(), this.userFactory);
    }

    @AfterEach
    void tearDown() {
        this.supabase.stop();
    }

    @Test
    void savedUserCanBeFoundAndTheirPasswordChecked() {
        this.dao.save(this.userFactory.create("Anahita", "anahita@mail.com", "password123"));

        assertTrue(this.dao.existsByEmail("anahita@mail.com"));
        assertTrue(this.dao.get("anahita@mail.com").checkPassword("password123"));
        assertEquals("Anahita", this.dao.get("anahita@mail.com").getName());
        assertEquals("Anahita", this.dao.getName("anahita@mail.com"));
        assertFalse(this.dao.get("anahita@mail.com").checkPassword("wrongpass"));
    }

    @Test
    void onlyTheHashIsStoredOnline() {
        this.dao.save(this.userFactory.create("Anahita", "anahita@mail.com", "password123"));

        final String stored = this.supabase.row("users", "anahita@mail.com").getString("password_hash");
        assertFalse(stored.contains("password123"));
        assertFalse(this.supabase.row("users", "anahita@mail.com").has("password"));
    }

    @Test
    void unknownEmailDoesNotExist() {
        assertFalse(this.dao.existsByEmail("nobody@mail.com"));
        assertNull(this.dao.get("nobody@mail.com"));
    }

    @Test
    void accountMadeOnOneComputerCanLogInOnAnother() {
        this.dao.save(this.userFactory.create("Anahita", "anahita@mail.com", "password123"));

        final SupabaseUserDataAccessObject otherLaptop = new SupabaseUserDataAccessObject(this.supabase.client(),
                this.userFactory);

        assertTrue(otherLaptop.get("anahita@mail.com").checkPassword("password123"));
    }

    @Test
    void whoIsLoggedInStaysOnThisComputer() {
        this.dao.setCurrentEmail("anahita@mail.com");
        final SupabaseUserDataAccessObject otherLaptop = new SupabaseUserDataAccessObject(this.supabase.client(),
                this.userFactory);

        assertEquals("anahita@mail.com", this.dao.getCurrentEmail());
        assertNull(otherLaptop.getCurrentEmail());
        assertEquals(0, this.supabase.rowCount("users"));
    }
}
