package use_case.view_members;

import entity.Group;

import java.util.ArrayList;
import java.util.List;

/**
 * The View Members use case: show each group the user is in, with its join code and members.
 */
public class ViewMembersInteractor implements ViewMembersInputBoundary {
    private final ViewMembersDataAccessInterface groupDataAccess;
    private final ViewMembersOutputBoundary presenter;

    public ViewMembersInteractor(ViewMembersDataAccessInterface groupDataAccess,
                                 ViewMembersOutputBoundary presenter) {
        this.groupDataAccess = groupDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(ViewMembersInputData inputData) {
        String email = inputData.getEmail();
        if (email == null || email.trim().isEmpty()) {
            presenter.prepareFailView("You need to be logged in to see your groups.");
            return;
        }

        List<GroupMembersData> groups = new ArrayList<>();
        for (Group group : groupDataAccess.getGroupsForMember(email)) {
            groups.add(new GroupMembersData(group.getId(), group.getName(), group.getJoinCode(),
                    group.getBaseCurrency(), group.getMemberEmails()));
        }
        presenter.prepareSuccessView(new ViewMembersOutputData(groups));
    }
}
