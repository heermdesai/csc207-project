package data_access;

import entity.Group;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Stores groups in Supabase, so every computer running the app sees the same groups.
 * One row per group in the "groups" table, with its members stored as a JSON list.
 */
public class SupabaseGroupDataAccessObject implements GroupDataAccess {
    private static final String TABLE = "groups";
    private static final String ID = "id";
    private static final String NAME = "name";
    private static final String JOIN_CODE = "join_code";
    private static final String BASE_CURRENCY = "base_currency";
    private static final String MEMBERS = "members";

    private final SupabaseClient supabase;

    /**
     * Creates a new supabase group data access object.
     * @param supabase the supabase
     */
    public SupabaseGroupDataAccessObject(SupabaseClient supabase) {
        this.supabase = supabase;
    }

    @Override
    public boolean existsByJoinCode(String joinCode) {
        return getByJoinCode(joinCode) != null;
    }

    @Override
    public Group getByJoinCode(String joinCode) {
        return first(select(SupabaseClient.eq(JOIN_CODE, joinCode)));
    }

    @Override
    public Group getGroup(String groupId) {
        return first(select(SupabaseClient.eq(ID, groupId)));
    }

    @Override
    public List<Group> getGroupsForMember(String email) {
        // Group stores emails lowercased, so search the same way
        return select(SupabaseClient.contains(MEMBERS, email.trim().toLowerCase(Locale.ROOT)));
    }

    @Override
    public void deleteGroup(String groupId) {
        this.supabase.delete(TABLE, SupabaseClient.eq(ID, groupId));
    }

    @Override
    public void save(Group group) {
        this.supabase.upsert(TABLE, ID, toJson(group));
    }

    private List<Group> select(String filter) {
        final JSONArray rows = this.supabase.select(TABLE, filter);
        final List<Group> groups = new ArrayList<>();
        for (int i = 0; i < rows.length(); i++) {
            groups.add(fromJson(rows.getJSONObject(i)));
        }
        return groups;
    }

    private static Group first(List<Group> groups) {
        Group group = null;
        if (!groups.isEmpty()) {
            group = groups.get(0);
        }
        return group;
    }

    private static JSONObject toJson(Group group) {
        final JSONObject json = new JSONObject();
        json.put(ID, group.getId());
        json.put(NAME, group.getName());
        json.put(JOIN_CODE, group.getJoinCode());
        json.put(BASE_CURRENCY, group.getBaseCurrency());
        json.put(MEMBERS, new JSONArray(group.getMemberEmails()));
        return json;
    }

    private static Group fromJson(JSONObject json) {
        try {
            final JSONArray members = json.getJSONArray(MEMBERS);
            // The first member is the creator; the rest joined later
            final Group group = new Group(json.getString(ID), json.getString(NAME), json.getString(JOIN_CODE),
                    json.getString(BASE_CURRENCY), members.getString(0));
            for (int i = 1; i < members.length(); i++) {
                group.addMember(members.getString(i));
            }
            return group;
        }
        catch (JSONException ex) {
            throw new RuntimeException("A group row in Supabase is missing data: " + json, ex);
        }
    }
}
