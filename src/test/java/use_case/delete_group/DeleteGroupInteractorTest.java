package use_case.delete_group;

import entity.Group;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DeleteGroupInteractorTest {

    /** Pretend group storage. */
    private static class FakeGroups implements DeleteGroupDataAccessInterface {
        private final Map<String, Group> groups = new HashMap<>();

        @Override
        public Group getGroup(String groupId) {
            return this.groups.get(groupId);
        }

        @Override
        public void deleteGroup(String groupId) {
            this.groups.remove(groupId);
        }
    }

    /** Pretend expense storage that remembers which groups had their expenses removed. */
    private static class FakeExpenses implements DeleteGroupExpensesDataAccessInterface {
        private final List<String> clearedGroups = new ArrayList<>();

        @Override
        public void deleteAllForGroup(String groupId) {
            this.clearedGroups.add(groupId);
        }
    }

    /** Remembers what the interactor told the presenter. */
    private static class FakePresenter implements DeleteGroupOutputBoundary {
        private DeleteGroupOutputData success;
        private String error;

        @Override
        public void prepareSuccessView(DeleteGroupOutputData outputData) {
            this.success = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.error = errorMessage;
        }
    }

    private FakeGroups groups;
    private FakeExpenses expenses;
    private FakePresenter presenter;
    private DeleteGroupInteractor interactor;

    @BeforeEach
    void setUp() {
        this.groups = new FakeGroups();
        this.expenses = new FakeExpenses();
        this.presenter = new FakePresenter();
        this.interactor = new DeleteGroupInteractor(this.groups, this.expenses, this.presenter);

        final Group trip = new Group("g1", "Trip", "ABC234", "CAD", "anahita@mail.com");
        trip.addMember("saky@mail.com");
        this.groups.groups.put("g1", trip);
    }

    @Test
    void creatorDeletesTheGroupAndItsExpenses() {
        this.interactor.execute(new DeleteGroupInputData("g1", "anahita@mail.com"));

        assertNotNull(this.presenter.success);
        assertEquals("Trip", this.presenter.success.getGroupName());
        assertNull(this.groups.getGroup("g1"));
        assertEquals(List.of("g1"), this.expenses.clearedGroups);
    }

    @Test
    void creatorEmailIsMatchedIgnoringCaseAndSpaces() {
        this.interactor.execute(new DeleteGroupInputData("g1", "  Anahita@Mail.com "));

        assertNotNull(this.presenter.success);
        assertNull(this.groups.getGroup("g1"));
    }

    @Test
    void otherMembersCannotDeleteIt() {
        this.interactor.execute(new DeleteGroupInputData("g1", "saky@mail.com"));

        assertEquals("Only the person who created \u201cTrip\u201d can delete it.", this.presenter.error);
        assertNotNull(this.groups.getGroup("g1"));
        assertTrue(this.expenses.clearedGroups.isEmpty());
    }

    @Test
    void missingGroupIsReported() {
        this.interactor.execute(new DeleteGroupInputData("nope", "anahita@mail.com"));

        assertEquals("This group no longer exists.", this.presenter.error);
        assertTrue(this.expenses.clearedGroups.isEmpty());
    }

    @Test
    void mustBeLoggedIn() {
        this.interactor.execute(new DeleteGroupInputData("g1", " "));

        assertEquals("You need to be logged in to delete a group.", this.presenter.error);
        assertNotNull(this.groups.getGroup("g1"));
    }
}
