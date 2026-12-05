package data_access;

import entity.Group;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileGroupDataAccessObjectTest {

    @TempDir
    Path tempDir;

    private String groupsFile() {
        return this.tempDir.resolve("groups.json").toString();
    }

    @Test
    void savedGroupCanBeFoundByJoinCode() {
        final FileGroupDataAccessObject dao = new FileGroupDataAccessObject(groupsFile());
        dao.save(new Group("g1", "Roommates", "ABC234", "CAD", "a@mail.com"));

        assertTrue(dao.existsByJoinCode("ABC234"));
        assertEquals("Roommates", dao.getByJoinCode("ABC234").getName());
    }

    @Test
    void unknownJoinCodeDoesNotExist() {
        final FileGroupDataAccessObject dao = new FileGroupDataAccessObject(groupsFile());

        assertEquals(false, dao.existsByJoinCode("ZZZ999"));
        assertNull(dao.getByJoinCode("ZZZ999"));
    }

    @Test
    void groupsAreStillThereAfterReopening() {
        final FileGroupDataAccessObject first = new FileGroupDataAccessObject(groupsFile());
        final Group group = new Group("g1", "Trip", "XYZ789", "USD", "a@mail.com");
        group.addMember("b@mail.com");
        first.save(group);

        // A new DAO reading the same file, like restarting the app
        final FileGroupDataAccessObject reopened = new FileGroupDataAccessObject(groupsFile());
        final Group loaded = reopened.getGroup("g1");

        assertEquals("Trip", loaded.getName());
        assertEquals("XYZ789", loaded.getJoinCode());
        assertEquals("USD", loaded.getBaseCurrency());
        assertEquals(List.of("a@mail.com", "b@mail.com"), loaded.getMemberEmails());
    }

    @Test
    void deletedGroupIsGoneAfterReopening() {
        final FileGroupDataAccessObject dao = new FileGroupDataAccessObject(groupsFile());
        dao.save(new Group("g1", "Roommates", "ABC234", "CAD", "a@mail.com"));
        dao.save(new Group("g2", "Trip", "XYZ789", "CAD", "a@mail.com"));

        dao.deleteGroup("g1");
        final FileGroupDataAccessObject reopened = new FileGroupDataAccessObject(groupsFile());

        assertNull(reopened.getGroup("g1"));
        assertEquals("Trip", reopened.getGroup("g2").getName());
    }
}
