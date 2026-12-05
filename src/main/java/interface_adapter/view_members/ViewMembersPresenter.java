package interface_adapter.view_members;

import use_case.view_members.GroupMembersData;
import use_case.view_members.ViewMembersOutputBoundary;
import use_case.view_members.ViewMembersOutputData;

import java.util.ArrayList;
import java.util.List;

/**
 * Turns each group into the text the screen shows.
 */
public class ViewMembersPresenter implements ViewMembersOutputBoundary {
    private final ViewMembersViewModel viewMembersViewModel;

    public ViewMembersPresenter(ViewMembersViewModel viewMembersViewModel) {
        this.viewMembersViewModel = viewMembersViewModel;
    }

    @Override
    public void prepareSuccessView(ViewMembersOutputData outputData) {
        List<ViewMembersState.GroupRow> rows = new ArrayList<>();
        for (GroupMembersData group : outputData.getGroups()) {
            List<String> members = group.getMemberEmails();
            String details = "Code " + group.getJoinCode() + " · " + group.getBaseCurrency()
                    + " · " + members.size() + (members.size() == 1 ? " member" : " members");
            String inviteHint = null;
            if (members.size() == 1) {
                inviteHint = "Only you so far. Share code " + group.getJoinCode() + " so friends can join.";
            }
            rows.add(new ViewMembersState.GroupRow(group.getGroupId(), group.getGroupName(), group.getJoinCode(), details,
                    members, group.getMemberNames(), inviteHint, group.getBaseCurrency()));
        }

        ViewMembersState state = viewMembersViewModel.getState();
        state.setGroups(rows);
        state.setErrorMessage(null);
        viewMembersViewModel.setState(state);
        viewMembersViewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        ViewMembersState state = viewMembersViewModel.getState();
        state.setGroups(new ArrayList<>());
        state.setErrorMessage(errorMessage);
        viewMembersViewModel.setState(state);
        viewMembersViewModel.firePropertyChanged();
    }
}
