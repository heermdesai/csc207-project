package use_case.create_group;

import entity.Group;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CreateGroupInteractorTest {
    private static final String ANAHITA = "anahita@mail.com";

    private FakeGroupStorage storage;
    private FakePresenter presenter;
    private CreateGroupInteractor interactor;

    /** Pretend storage: keeps saved groups in a list. */
    private static class FakeGroupStorage implements CreateGroupDataAccessInterface {
        private final List<Group> savedGroups = new ArrayList<>();
        private int codesToRejectFirst = 0;
        private int existsCalls = 0;

        @Override
        public boolean existsByJoinCode(String joinCode) {
            this.existsCalls++;
            return this.existsCalls <= this.codesToRejectFirst;
        }

        @Override
        public void save(Group group) {
            this.savedGroups.add(group);
        }
    }

    /** Pretend presenter: remembers what the interactor told it. */
    private static class FakePresenter implements CreateGroupOutputBoundary {
        private CreateGroupOutputData successData;
        private String errorMessage;

        @Override
        public void prepareSuccessView(CreateGroupOutputData outputData) {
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
        this.interactor = new CreateGroupInteractor(this.storage, this.presenter);
    }

    private void createGroup(String name) {
        this.interactor.execute(new CreateGroupInputData(name, ANAHITA, "CAD"));
    }

    @Test
    void validGroupIsSavedWithCreatorAsMember() {
        createGroup("Trip to Montreal");

        assertNull(this.presenter.errorMessage);
        assertEquals(1, this.storage.savedGroups.size());
        final Group saved = this.storage.savedGroups.get(0);
        assertEquals("Trip to Montreal", saved.getName());
        assertEquals(List.of(ANAHITA), saved.getMemberEmails());
        assertEquals("CAD", saved.getBaseCurrency());
    }

    @Test
    void successViewGetsNameAndJoinCode() {
        createGroup("Roommates");

        assertEquals("Roommates", this.presenter.successData.getGroupName());
        assertEquals(this.storage.savedGroups.get(0).getJoinCode(), this.presenter.successData.getJoinCode());
    }

    @Test
    void joinCodeIsSixAllowedCharacters() {
        createGroup("Roommates");

        final String code = this.presenter.successData.getJoinCode();
        assertEquals(6, code.length());
        assertTrue(code.matches("[ABCDEFGHJKLMNPQRSTUVWXYZ23456789]{6}"));
    }

    @Test
    void nameIsTrimmed() {
        createGroup("   Roommates   ");

        assertEquals("Roommates", this.storage.savedGroups.get(0).getName());
    }

    @Test
    void takenJoinCodeIsReplaced() {
        this.storage.codesToRejectFirst = 2;

        createGroup("Roommates");

        assertEquals(3, this.storage.existsCalls);
        assertEquals(1, this.storage.savedGroups.size());
    }

    @Test
    void emptyNameFailsAndNothingIsSaved() {
        createGroup("   ");

        assertEquals("Group name cannot be empty.", this.presenter.errorMessage);
        assertNull(this.presenter.successData);
        assertTrue(this.storage.savedGroups.isEmpty());
    }

    @Test
    void nullNameFails() {
        createGroup(null);

        assertEquals("Group name cannot be empty.", this.presenter.errorMessage);
        assertTrue(this.storage.savedGroups.isEmpty());
    }

    @Test
    void twoGroupsGetDifferentIds() {
        createGroup("Group A");
        createGroup("Group B");

        assertNotEquals(this.storage.savedGroups.get(0).getId(), this.storage.savedGroups.get(1).getId());
    }
    @Test
    void missingCurrencyDefaultsToCad() {
        this.interactor.execute(new CreateGroupInputData("Roommates", ANAHITA, null));
        assertEquals("CAD", this.storage.savedGroups.get(0).getBaseCurrency());

        this.interactor.execute(new CreateGroupInputData("Roommates", ANAHITA, "   "));
        assertEquals("CAD", this.storage.savedGroups.get(1).getBaseCurrency());
    }
}
