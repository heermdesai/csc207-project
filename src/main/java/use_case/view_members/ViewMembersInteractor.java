package use_case.view_members;

import entity.Group;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The View Members use case: show each group the user is in, with its join code and members.
 */
public class ViewMembersInteractor implements ViewMembersInputBoundary {
    private final ViewMembersDataAccessInterface groupDataAccess;
    private final MemberNameDataAccessInterface nameDataAccess;
    private final ViewMembersOutputBoundary presenter;

    /**
     * Creates a new view members interactor.
     * @param groupDataAccess the storage to use
     * @param nameDataAccess the storage to use
     * @param presenter the presenter
     */
    public ViewMembersInteractor(ViewMembersDataAccessInterface groupDataAccess,
                                 MemberNameDataAccessInterface nameDataAccess,
                                 ViewMembersOutputBoundary presenter) {
        this.groupDataAccess = groupDataAccess;
        this.nameDataAccess = nameDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(ViewMembersInputData inputData) {
        final String email = inputData.getEmail();
        if (email == null || email.trim().isEmpty()) {
            this.presenter.prepareFailView("You need to be logged in to see your groups.");
        }
        else {
            final List<GroupMembersData> groups = new ArrayList<>();
            for (Group group : this.groupDataAccess.getGroupsForMember(email)) {
                final Map<String, String> names = new LinkedHashMap<>();
                for (String member : group.getMemberEmails()) {
                    names.put(member, this.nameDataAccess.getName(member));
                }
                groups.add(new GroupMembersData(group.getId(), group.getName(), group.getJoinCode(),
                        group.getBaseCurrency(), group.getMemberEmails(), names));
            }
            this.presenter.prepareSuccessView(new ViewMembersOutputData(groups));
        }
    }
}
