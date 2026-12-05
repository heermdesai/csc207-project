package use_case.view_members;

import entity.Group;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ViewMembersInteractorTest {
    private static final String ANAHITA = "anahita@mail.com";
    private static final String SAANVI = "saanvi@mail.com";

    private FakeGroupStorage storage;
    private FakePresenter presenter;
    private ViewMembersInteractor interactor;

    /** Pretend storage holding a list of groups. */
    private static class FakeGroupStorage implements ViewMembersDataAccessInterface {
        private final List<Group> groups = new ArrayList<>();

        @Override
        public List<Group> getGroupsForMember(String email) {
            final List<Group> result = new ArrayList<>();
            for (Group group : this.groups) {
                if (group.isMember(email)) {
                    result.add(group);
                }
            }
            return result;
        }
    }

    /** Pretend presenter: remembers what the interactor told it. */
    private static class FakePresenter implements ViewMembersOutputBoundary {
        private ViewMembersOutputData successData;
        private String errorMessage;

        @Override
        public void prepareSuccessView(ViewMembersOutputData outputData) {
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
        this.interactor = new ViewMembersInteractor(this.storage, email -> email.split("@")[0].toUpperCase(),
                this.presenter);

        final Group trip = new Group("g1", "Trip", "K7X2QP", "CAD", ANAHITA);
        trip.addMember(SAANVI);
        this.storage.groups.add(trip);
        this.storage.groups.add(new Group("g2", "Saanvi's roommates", "ABC234", "USD", SAANVI));
    }

    @Test
    void showsOnlyTheUsersGroupsWithMembers() {
        this.interactor.execute(new ViewMembersInputData(ANAHITA));

        assertNull(this.presenter.errorMessage);
        final List<GroupMembersData> groups = this.presenter.successData.getGroups();
        assertEquals(1, groups.size());
        assertEquals("g1", groups.get(0).getGroupId());
        assertEquals("Trip", groups.get(0).getGroupName());
        assertEquals("K7X2QP", groups.get(0).getJoinCode());
        assertEquals(List.of(ANAHITA, SAANVI), groups.get(0).getMemberEmails());
        assertEquals(ANAHITA.split("@")[0].toUpperCase(), groups.get(0).getMemberNames().get(ANAHITA));
    }

    @Test
    void userInSeveralGroupsSeesAllOfThem() {
        this.interactor.execute(new ViewMembersInputData(SAANVI));

        assertEquals(2, this.presenter.successData.getGroups().size());
    }

    @Test
    void userWithNoGroupsGetsAnEmptyList() {
        this.interactor.execute(new ViewMembersInputData("new@mail.com"));

        assertTrue(this.presenter.successData.getGroups().isEmpty());
    }

    @Test
    void missingEmailFails() {
        this.interactor.execute(new ViewMembersInputData(" "));

        assertEquals("You need to be logged in to see your groups.", this.presenter.errorMessage);
        assertNull(this.presenter.successData);
    }
}
