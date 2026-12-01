package interface_adapter.join_group;

import use_case.join_group.JoinGroupInputBoundary;
import use_case.join_group.JoinGroupInputData;

/**
 * Takes what the view collected and starts the Join Group use case.
 */
public class JoinGroupController {
    private final JoinGroupInputBoundary joinGroupInteractor;

    public JoinGroupController(JoinGroupInputBoundary joinGroupInteractor) {
        this.joinGroupInteractor = joinGroupInteractor;
    }

    public void execute(String joinCode, String email) {
        joinGroupInteractor.execute(new JoinGroupInputData(joinCode, email));
    }
}

