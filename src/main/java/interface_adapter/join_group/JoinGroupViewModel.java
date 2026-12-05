package interface_adapter.join_group;

import interface_adapter.ViewModel;

/**
 * The View Model for the Join Group screen.
 */
public class JoinGroupViewModel extends ViewModel<JoinGroupState> {
    public static final String VIEW_NAME = "join group";

    /**
     * Creates a new join group view model.
     */
    public JoinGroupViewModel() {
        super(VIEW_NAME);
        setState(new JoinGroupState());
    }
}