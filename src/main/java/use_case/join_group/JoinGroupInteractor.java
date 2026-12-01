package use_case.join_group;

import entity.Group;

import java.util.Locale;

/**
 * The Join Group use case: find the group with the code and add the user to it.
 */
public class JoinGroupInteractor implements JoinGroupInputBoundary {
    private final JoinGroupDataAccessInterface groupDataAccess;
    private final JoinGroupOutputBoundary presenter;

    public JoinGroupInteractor(JoinGroupDataAccessInterface groupDataAccess,
                               JoinGroupOutputBoundary presenter) {
        this.groupDataAccess = groupDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(JoinGroupInputData inputData) {
        // 1. Must be logged in
        String email = inputData.getEmail();
        if (email == null || email.trim().isEmpty()) {
            presenter.prepareFailView("You need to be logged in to join a group.");
            return;
        }

        // 2. Must have typed a code
        String code = inputData.getJoinCode();
        if (code == null || code.trim().isEmpty()) {
            presenter.prepareFailView("Please enter a join code.");
            return;
        }
        // Codes are stored in capitals, so "k7x2qp " should still work
        code = code.trim().toUpperCase(Locale.ROOT);

        // 3. Find the group
        Group group = groupDataAccess.getByJoinCode(code);
        if (group == null) {
            presenter.prepareFailView("Invalid join code.");
            return;
        }

        // 4. Already in the group: just open it, don't add them twice
        if (group.isMember(email)) {
            presenter.prepareSuccessView(new JoinGroupOutputData(group.getName(), group.getJoinCode(), true));
            return;
        }

        // 5. Add them, save, and report success
        group.addMember(email);
        groupDataAccess.save(group);
        presenter.prepareSuccessView(new JoinGroupOutputData(group.getName(), group.getJoinCode(), false));
    }
}
