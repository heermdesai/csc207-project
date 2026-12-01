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
            return groups.get(groupId);
        }

        @Override
        public void deleteGroup(String groupId) {
            groups.remove(groupId);
        }
    }

    /** Pretend expense storage that remembers which groups had their expenses removed. */
    private static class FakeExpenses implements DeleteGroupExpensesDataAccessInterface {
        private final List<String> clearedGroups = new ArrayList<>();

        @Override
        public void deleteAllForGroup(String groupId) {
            clearedGroups.add(groupId);
        }
    }

    /** Remembers what the interactor told the presenter. */
    private static class FakePresenter implements DeleteGroupOutputBoundary {
        private DeleteGroupOutputData success;
        private String error;

        @Override
        public void prepareSuccessView(DeleteGroupOutputData outputData) {
            success = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }

    private FakeGroups groups;
    private FakeExpenses expenses;
    private FakePresenter presenter;
    private DeleteGroupInteractor interactor;

    @BeforeEach
    void setUp() {
        groups = new FakeGroups();
        expenses = new FakeExpenses();
        presenter = new FakePresenter();
        interactor = new DeleteGroupInteractor(groups, expenses, presenter);

        Group trip = new Group("g1", "Trip", "ABC234", "CAD", "anahita@mail.com");
        trip.addMember("saky@mail.com");
        groups.groups.put("g1", trip);
    }

    @Test
    void creatorDeletesTheGroupAndItsExpenses() {
        interactor.execute(new DeleteGroupInputData("g1", "anahita@mail.com"));

        assertNotNull(presenter.success);
        assertEquals("Trip", presenter.success.getGroupName());
        assertNull(groups.getGroup("g1"));
        assertEquals(List.of("g1"), expenses.clearedGroups);
    }

    @Test
    void creatorEmailIsMatchedIgnoringCaseAndSpaces() {
        interactor.execute(new DeleteGroupInputData("g1", "  Anahita@Mail.com "));

        assertNotNull(presenter.success);
        assertNull(groups.getGroup("g1"));
    }

    @Test
    void otherMembersCannotDeleteIt() {
        interactor.execute(new DeleteGroupInputData("g1", "saky@mail.com"));

        assertEquals("Only the person who created “Trip” can delete it.", presenter.error);
        assertNotNull(groups.getGroup("g1"));
        assertTrue(expenses.clearedGroups.isEmpty());
    }

    @Test
    void missingGroupIsReported() {
        interactor.execute(new DeleteGroupInputData("nope", "anahita@mail.com"));

        assertEquals("This group no longer exists.", presenter.error);
        assertTrue(expenses.clearedGroups.isEmpty());
    }

    @Test
    void mustBeLoggedIn() {
        interactor.execute(new DeleteGroupInputData("g1", " "));

        assertEquals("You need to be logged in to delete a group.", presenter.error);
        assertNotNull(groups.getGroup("g1"));
    }
}
