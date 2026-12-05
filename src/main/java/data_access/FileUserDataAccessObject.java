package data_access;

import entity.User;
import entity.UserFactory;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * DAO for user data implemented using a File to persist the data.
 */
public class FileUserDataAccessObject implements UserDataAccess {

    private static final String HEADER = "email,password,name";
    private static final String OLD_HEADER = "email,password";

    private final File csvFile;
    private final Map<String, User> accounts = new LinkedHashMap<>();

    /**
     * Creates a new file user data access object.
     * @param csvPath the csv path
     * @param userFactory the user factory
     * @throws IOException if the file can't be read or written
     */
    public FileUserDataAccessObject(String csvPath, UserFactory userFactory) throws IOException {
        this.csvFile = new File(csvPath);

        if (this.csvFile.length() == 0) {
            save();
        }
        else {
            try (BufferedReader reader = new BufferedReader(new FileReader(this.csvFile))) {
                final String header = reader.readLine();
                if (!HEADER.equals(header) && !OLD_HEADER.equals(header)) {
                    throw new RuntimeException(String.format("header should be%n: %s%n but was:%n%s", HEADER, header));
                }

                String row;
                while ((row = reader.readLine()) != null) {
                    final String[] col = row.split(",", 3);
                    String name = "";
                    if (col.length > 2) {
                        name = col[2];
                    }
                    final User user = userFactory.restore(name, col[0], col[1]);
                    this.accounts.put(user.getEmail(), user);
                }
            }
        }
    }

    private void save() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(this.csvFile))) {
            writer.write(HEADER);
            writer.newLine();
            for (User user : this.accounts.values()) {
                writer.write(String.join(",", user.getEmail(), user.getPassword(), user.getName()));
                writer.newLine();
            }
        }
        catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }

    @Override
    public void save(User user) {
        this.accounts.put(user.getEmail(), user);
        this.save();
    }

    @Override
    public User get(String email) {
        return this.accounts.get(email);
    }

    @Override
    public String getName(String email) {
        final User user = this.accounts.get(email);
        if (user == null) {
            return UserFactory.nameFromEmail(email);
        }
        return user.getName();
    }

    @Override
    public boolean existsByEmail(String identifier) {
        return this.accounts.containsKey(identifier);
    }

    private String currentEmail;

    @Override
    public String getCurrentEmail() {
        return this.currentEmail;
    }

    @Override
    public void setCurrentEmail(String email) {
        this.currentEmail = email;
    }
}
