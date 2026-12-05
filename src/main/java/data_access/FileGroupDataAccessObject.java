package data_access;

import entity.Group;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Stores groups in a JSON file so they are still there after the app closes.
 */
public class FileGroupDataAccessObject implements GroupDataAccess {
    private final Path file;
    private final Map<String, Group> groupsById = new LinkedHashMap<>();

    /**
     * Creates a new file group data access object.
     * @param filePath the file path
     */
    public FileGroupDataAccessObject(String filePath) {
        this.file = Path.of(filePath);
        if (Files.exists(this.file)) {
            load();
        }
    }

    @Override
    public boolean existsByJoinCode(String joinCode) {
        return getByJoinCode(joinCode) != null;
    }

    @Override
    public void save(Group group) {
        this.groupsById.put(group.getId(), group);
        writeFile();
    }

    /** Returns the group with this id, or null if there isn't one. */
    @Override
    public Group getGroup(String groupId) {
        return this.groupsById.get(groupId);
    }

    /** Returns the group with this join code, or null if there isn't one. */
    @Override
    public Group getByJoinCode(String joinCode) {
        for (Group group : this.groupsById.values()) {
            if (group.getJoinCode().equals(joinCode)) {
                return group;
            }
        }
        return null;
    }

    /** Returns every group this email is a member of. */
    @Override
    public List<Group> getGroupsForMember(String email) {
        final List<Group> groups = new ArrayList<>();
        for (Group group : this.groupsById.values()) {
            if (group.isMember(email)) {
                groups.add(group);
            }
        }
        return groups;
    }

    @Override
    public void deleteGroup(String groupId) {
        if (this.groupsById.remove(groupId) != null) {
            writeFile();
        }
    }

    private void load() {
        try {
            final String text = Files.readString(this.file, StandardCharsets.UTF_8);
            final JSONArray groupsJson = new JSONArray(text);
            for (int i = 0; i < groupsJson.length(); i++) {
                final JSONObject groupJson = groupsJson.getJSONObject(i);
                final JSONArray membersJson = groupJson.getJSONArray("members");

                // The first member is the creator; the rest are added after
                final Group group = new Group(groupJson.getString("id"), groupJson.getString("name"),
                        groupJson.getString("joinCode"), groupJson.getString("baseCurrency"),
                        membersJson.getString(0));
                for (int j = 1; j < membersJson.length(); j++) {
                    group.addMember(membersJson.getString(j));
                }
                this.groupsById.put(group.getId(), group);
            }
        }
        catch (IOException ex) {
            throw new RuntimeException("Could not read " + this.file, ex);
        }
    }

    private void writeFile() {
        final JSONArray groupsJson = new JSONArray();
        for (Group group : this.groupsById.values()) {
            final JSONObject groupJson = new JSONObject();
            groupJson.put("id", group.getId());
            groupJson.put("name", group.getName());
            groupJson.put("joinCode", group.getJoinCode());
            groupJson.put("baseCurrency", group.getBaseCurrency());

            final JSONArray membersJson = new JSONArray();
            final List<String> members = group.getMemberEmails();
            for (String email : members) {
                membersJson.put(email);
            }
            groupJson.put("members", membersJson);
            groupsJson.put(groupJson);
        }
        try {
            Files.writeString(this.file, groupsJson.toString(2), StandardCharsets.UTF_8);
        }
        catch (IOException ex) {
            throw new RuntimeException("Could not write " + this.file, ex);
        }
    }
}