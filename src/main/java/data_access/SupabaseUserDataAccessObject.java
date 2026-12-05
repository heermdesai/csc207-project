package data_access;

import entity.User;
import entity.UserFactory;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

/**
 * Stores accounts in Supabase's "users" table, so you can log in from any computer.
 * Only password hashes are stored (see PasswordHasher), never the passwords themselves.
 * Who is logged in right now is only kept on this computer, not online.
 */
public class SupabaseUserDataAccessObject implements UserDataAccess {
    private static final String TABLE = "users";
    private static final String EMAIL = "email";
    private static final String PASSWORD_HASH = "password_hash";
    private static final String NAME = "name";

    private final SupabaseClient supabase;
    private final UserFactory userFactory;
    private String currentEmail;
    private final Map<String, String> names = new HashMap<>();

    /**
     * Creates a new supabase user data access object.
     * @param supabase the supabase
     * @param userFactory the user factory
     */
    public SupabaseUserDataAccessObject(SupabaseClient supabase, UserFactory userFactory) {
        this.supabase = supabase;
        this.userFactory = userFactory;
    }

    @Override
    public boolean existsByEmail(String email) {
        return get(email) != null;
    }

    @Override
    public User get(String email) {
        final JSONArray rows = this.supabase.select(TABLE, SupabaseClient.eq(EMAIL, email));
        if (rows.isEmpty()) {
            return null;
        }
        final JSONObject row = rows.getJSONObject(0);
        return this.userFactory.restore(row.optString(NAME, ""), row.getString(EMAIL), row.getString(PASSWORD_HASH));
    }

    @Override
    public void save(User user) {
        final JSONObject row = new JSONObject();
        row.put(EMAIL, user.getEmail());
        row.put(PASSWORD_HASH, user.getPassword());
        row.put(NAME, user.getName());
        this.supabase.upsert(TABLE, EMAIL, row);
    }

    @Override
    public String getName(String email) {
        return this.names.computeIfAbsent(email, key -> {
            final User user = get(key);
            final String name;
            if (user == null) {
                name = UserFactory.nameFromEmail(key);
            }
            else {
                name = user.getName();
            }
            return name;
        });
    }

    @Override
    public String getCurrentEmail() {
        return this.currentEmail;
    }

    @Override
    public void setCurrentEmail(String email) {
        this.currentEmail = email;
    }
}
