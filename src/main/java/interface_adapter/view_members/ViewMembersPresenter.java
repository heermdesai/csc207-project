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

    /**
     * Creates a new view members presenter.
     * @param viewMembersViewModel the view model for view members
     */
    public ViewMembersPresenter(ViewMembersViewModel viewMembersViewModel) {
        this.viewMembersViewModel = viewMembersViewModel;
    }

    @Override
    public void prepareSuccessView(ViewMembersOutputData outputData) {
        final List<ViewMembersState.GroupRow> rows = new ArrayList<>();
        for (GroupMembersData group : outputData.getGroups()) {
            final List<String> members = group.getMemberEmails();
            String memberWord = " members";
            if (members.size() == 1) {
                memberWord = " member";
            }
            final String details = "Code " + group.getJoinCode() + " \u00b7 " + group.getBaseCurrency()
                    + " \u00b7 " + members.size() + memberWord;
            String inviteHint = null;
            if (members.size() == 1) {
                inviteHint = "Only you so far. Share code " + group.getJoinCode() + " so friends can join.";
            }
            rows.add(new ViewMembersState.GroupRow(group.getGroupId(), group.getGroupName(),
                    group.getJoinCode(), details, members, group.getMemberNames(), inviteHint,
                    group.getBaseCurrency()));
        }

        final ViewMembersState state = this.viewMembersViewModel.getState();
        state.setGroups(rows);
        state.setErrorMessage(null);
        this.viewMembersViewModel.setState(state);
        this.viewMembersViewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final ViewMembersState state = this.viewMembersViewModel.getState();
        state.setGroups(new ArrayList<>());
        state.setErrorMessage(errorMessage);
        this.viewMembersViewModel.setState(state);
        this.viewMembersViewModel.firePropertyChanged();
    }
}
