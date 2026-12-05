package use_case.join_group;

import entity.Group;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JoinGroupInteractorTest {
    private static final String CREATOR = "anahita@mail.com";
    private static final String FRIEND = "saanvi@mail.com";

    private FakeGroupStorage storage;
    private FakePresenter presenter;
    private JoinGroupInteractor interactor;
    private Group trip;

    /** Pretend storage holding a list of groups. */
    private static class FakeGroupStorage implements JoinGroupDataAccessInterface {
        private final List<Group> groups = new ArrayList<>();
        private int saveCalls = 0;

        @Override
        public Group getByJoinCode(String joinCode) {
            for (Group group : this.groups) {
                if (group.getJoinCode().equals(joinCode)) {
                    return group;
                }
            }
            return null;
        }

        @Override
        public void save(Group group) {
            this.saveCalls++;
        }
    }

    /** Pretend presenter: remembers what the interactor told it. */
    private static class FakePresenter implements JoinGroupOutputBoundary {
        private JoinGroupOutputData successData;
        private String errorMessage;

        @Override
        public void prepareSuccessView(JoinGroupOutputData outputData) {
            this.successData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }

    @BeforeEach
    void setUp() {
        this.storage = new FakeGroupStorage();
        this.presenter = new FakePresenter();
        this.interactor = new JoinGroupInteractor(this.storage, this.presenter);
        this.trip = new Group("g1", "Trip to Montreal", "K7X2QP", "CAD", CREATOR);
        this.storage.groups.add(this.trip);
    }

    @Test
    void validCodeAddsTheUserAndSaves() {
        this.interactor.execute(new JoinGroupInputData("K7X2QP", FRIEND));

        assertNull(this.presenter.errorMessage);
        assertTrue(this.trip.isMember(FRIEND));
        assertEquals(1, this.storage.saveCalls);
        assertEquals("Trip to Montreal", this.presenter.successData.getGroupName());
        assertFalse(this.presenter.successData.isAlreadyMember());
    }

    @Test
    void lowercaseCodeWithSpacesStillWorks() {
        this.interactor.execute(new JoinGroupInputData("  k7x2qp ", FRIEND));

        assertTrue(this.trip.isMember(FRIEND));
        assertEquals("K7X2QP", this.presenter.successData.getJoinCode());
    }

    @Test
    void unknownCodeFails() {
        this.interactor.execute(new JoinGroupInputData("ZZZ999", FRIEND));

        assertEquals("Invalid join code.", this.presenter.errorMessage);
        assertNull(this.presenter.successData);
        assertEquals(0, this.storage.saveCalls);
    }

    @Test
    void emptyCodeFails() {
        this.interactor.execute(new JoinGroupInputData("   ", FRIEND));

        assertEquals("Please enter a join code.", this.presenter.errorMessage);
        assertEquals(0, this.storage.saveCalls);
    }

    @Test
    void existingMemberIsNotAddedTwice() {
        this.interactor.execute(new JoinGroupInputData("K7X2QP", "Anahita@Mail.com"));

        assertTrue(this.presenter.successData.isAlreadyMember());
        assertEquals(List.of(CREATOR), this.trip.getMemberEmails());
        assertEquals(0, this.storage.saveCalls);
    }

    @Test
    void missingEmailFails() {
        this.interactor.execute(new JoinGroupInputData("K7X2QP", ""));

        assertEquals("You need to be logged in to join a group.", this.presenter.errorMessage);
        assertEquals(List.of(CREATOR), this.trip.getMemberEmails());
    }
}
