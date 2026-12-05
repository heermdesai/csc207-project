package interface_adapter.view_members;

import interface_adapter.ViewModel;

/**
 * The View Model for the list of the user's groups and their members.
 */
public class ViewMembersViewModel extends ViewModel<ViewMembersState> {
    public static final String VIEW_NAME = "view members";

    /**
     * Creates a new view members view model.
     */
    public ViewMembersViewModel() {
        super(VIEW_NAME);
        setState(new ViewMembersState());
    }
}
