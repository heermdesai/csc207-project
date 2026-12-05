package use_case.join_group;

import entity.Group;

import java.util.Locale;

/**
 * The Join Group use case: find the group with the code and add the user to it.
 */
public class JoinGroupInteractor implements JoinGroupInputBoundary {
    private final JoinGroupDataAccessInterface groupDataAccess;
    private final JoinGroupOutputBoundary presenter;

    /**
     * Creates a new join group interactor.
     * @param groupDataAccess the storage to use
     * @param presenter the presenter
     */
    public JoinGroupInteractor(JoinGroupDataAccessInterface groupDataAccess,
                               JoinGroupOutputBoundary presenter) {
        this.groupDataAccess = groupDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(JoinGroupInputData inputData) {
        final String email = inputData.getEmail();
        final String code = inputData.getJoinCode();

        if (email == null || email.trim().isEmpty()) {
            // 1. Must be logged in
            this.presenter.prepareFailView("You need to be logged in to join a group.");
        }
        else if (code == null || code.trim().isEmpty()) {
            // 2. Must have typed a code
            this.presenter.prepareFailView("Please enter a join code.");
        }
        else {
            // Codes are stored in capitals, so "k7x2qp " should still work
            joinWithCode(email, code.trim().toUpperCase(Locale.ROOT));
        }
    }

    /**
     * Finds the group with this code and adds the user to it.
     * @param email the user joining
     * @param code the join code, already trimmed and in capitals
     */
    private void joinWithCode(String email, String code) {
        // 3. Find the group
        final Group group = this.groupDataAccess.getByJoinCode(code);
        if (group == null) {
            this.presenter.prepareFailView("Invalid join code.");
        }
        else if (group.isMember(email)) {
            // 4. Already in the group: just open it, don't add them twice
            this.presenter.prepareSuccessView(new JoinGroupOutputData(group.getName(), group.getJoinCode(), true));
        }
        else {
            // 5. Add them, save, and report success
            group.addMember(email);
            this.groupDataAccess.save(group);
            this.presenter.prepareSuccessView(new JoinGroupOutputData(group.getName(), group.getJoinCode(), false));
        }
    }
}
