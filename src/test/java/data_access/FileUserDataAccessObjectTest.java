package data_access;

import entity.UserFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileUserDataAccessObjectTest {

    @TempDir
    Path folder;

    @Test
    void nameIsStillThereAfterReopening() throws IOException {
        final String csv = this.folder.resolve("users.csv").toString();
        new FileUserDataAccessObject(csv, new UserFactory())
                .save(new UserFactory().create("Saky, Garg", "saky@mail.com", "password123"));

        final FileUserDataAccessObject reopened = new FileUserDataAccessObject(csv, new UserFactory());
        assertEquals("Saky, Garg", reopened.get("saky@mail.com").getName());
        assertTrue(reopened.get("saky@mail.com").checkPassword("password123"));
    }

    @Test
    void oldFilesWithoutNamesStillLoad() throws IOException {
        final Path csv = this.folder.resolve("users.csv");
        final String hash = new UserFactory().create("x", "heer.desai@mail.com", "password123").getPassword();
        Files.writeString(csv, "email,password\nheer.desai@mail.com," + hash + "\n");

        final FileUserDataAccessObject users = new FileUserDataAccessObject(csv.toString(), new UserFactory());
        assertEquals("Heer", users.get("heer.desai@mail.com").getName());
        assertTrue(users.get("heer.desai@mail.com").checkPassword("password123"));
    }

    @Test
    void unknownMembersFallBackToTheirEmail() throws IOException {
        final FileUserDataAccessObject users =
                new FileUserDataAccessObject(this.folder.resolve("users.csv").toString(), new UserFactory());
        assertEquals("Saanvi", users.getName("saanvi@mail.com"));
    }
}
