package interface_adapter.join_group;

import use_case.join_group.JoinGroupInputBoundary;
import use_case.join_group.JoinGroupInputData;

/**
 * Takes what the view collected and starts the Join Group use case.
 */
public class JoinGroupController {
    private final JoinGroupInputBoundary joinGroupInteractor;

    /**
     * Creates a new join group controller.
     * @param joinGroupInteractor the join group interactor
     */
    public JoinGroupController(JoinGroupInputBoundary joinGroupInteractor) {
        this.joinGroupInteractor = joinGroupInteractor;
    }

    /**
     * Starts the Join Group use case with what the user entered.
     * @param joinCode the join code
     * @param email the email
     */
    public void execute(String joinCode, String email) {
        this.joinGroupInteractor.execute(new JoinGroupInputData(joinCode, email));
    }
}

