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
            for (Group group : groups) {
                if (group.getJoinCode().equals(joinCode)) {
                    return group;
                }
            }
            return null;
        }

        @Override
        public void save(Group group) {
            saveCalls++;
        }
    }

    /** Pretend presenter: remembers what the interactor told it. */
    private static class FakePresenter implements JoinGroupOutputBoundary {
        private JoinGroupOutputData successData;
        private String errorMessage;

        @Override
        public void prepareSuccessView(JoinGroupOutputData outputData) {
            successData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }

    @BeforeEach
    void setUp() {
        storage = new FakeGroupStorage();
        presenter = new FakePresenter();
        interactor = new JoinGroupInteractor(storage, presenter);
        trip = new Group("g1", "Trip to Montreal", "K7X2QP", "CAD", CREATOR);
        storage.groups.add(trip);
    }

    @Test
    void validCodeAddsTheUserAndSaves() {
        interactor.execute(new JoinGroupInputData("K7X2QP", FRIEND));

        assertNull(presenter.errorMessage);
        assertTrue(trip.isMember(FRIEND));
        assertEquals(1, storage.saveCalls);
        assertEquals("Trip to Montreal", presenter.successData.getGroupName());
        assertFalse(presenter.successData.isAlreadyMember());
    }

    @Test
    void lowercaseCodeWithSpacesStillWorks() {
        interactor.execute(new JoinGroupInputData("  k7x2qp ", FRIEND));

        assertTrue(trip.isMember(FRIEND));
        assertEquals("K7X2QP", presenter.successData.getJoinCode());
    }

    @Test
    void unknownCodeFails() {
        interactor.execute(new JoinGroupInputData("ZZZ999", FRIEND));

        assertEquals("Invalid join code.", presenter.errorMessage);
        assertNull(presenter.successData);
        assertEquals(0, storage.saveCalls);
    }

    @Test
    void emptyCodeFails() {
        interactor.execute(new JoinGroupInputData("   ", FRIEND));

        assertEquals("Please enter a join code.", presenter.errorMessage);
        assertEquals(0, storage.saveCalls);
    }

    @Test
    void existingMemberIsNotAddedTwice() {
        interactor.execute(new JoinGroupInputData("K7X2QP", "Anahita@Mail.com"));

        assertTrue(presenter.successData.isAlreadyMember());
        assertEquals(List.of(CREATOR), trip.getMemberEmails());
        assertEquals(0, storage.saveCalls);
    }

    @Test
    void missingEmailFails() {
        interactor.execute(new JoinGroupInputData("K7X2QP", ""));

        assertEquals("You need to be logged in to join a group.", presenter.errorMessage);
        assertEquals(List.of(CREATOR), trip.getMemberEmails());
    }
}
