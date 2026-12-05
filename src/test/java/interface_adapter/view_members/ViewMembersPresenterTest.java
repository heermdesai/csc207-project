package interface_adapter.view_members;

import org.junit.jupiter.api.Test;
import use_case.view_members.GroupMembersData;
import use_case.view_members.ViewMembersOutputData;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ViewMembersPresenterTest {

    @Test
    void onlyMemberGetsReminderToShareTheCode() {
        final ViewMembersViewModel viewModel = new ViewMembersViewModel();
        final ViewMembersPresenter presenter = new ViewMembersPresenter(viewModel);

        presenter.prepareSuccessView(new ViewMembersOutputData(List.of(
                new GroupMembersData("g1", "Solo", "K7X2QP", "CAD", List.of("a@mail.com"), Map.of("a@mail.com", "Ana")),
                new GroupMembersData("g2", "Trip", "ABC234", "USD", List.of("a@mail.com", "b@mail.com"),
                        Map.of("a@mail.com", "Ana", "b@mail.com", "Ben")))));

        final List<ViewMembersState.GroupRow> rows = viewModel.getState().getGroups();
        assertEquals("Only you so far. Share code K7X2QP so friends can join.", rows.get(0).getInviteHint());
        assertNull(rows.get(1).getInviteHint());
        assertEquals("Ana, Ben", rows.get(1).getMembers());
        assertEquals("Ben", rows.get(1).getNameFor("b@mail.com"));
        assertEquals("ABC234", rows.get(1).getJoinCode());
        assertEquals("c@mail.com", rows.get(1).getNameFor("c@mail.com"));
        assertEquals("Code ABC234 \u00b7 USD \u00b7 2 members", rows.get(1).getDetails());
        assertEquals("g2", rows.get(1).getGroupId());
        assertEquals(List.of("a@mail.com", "b@mail.com"), rows.get(1).getMemberEmails());
    }
}
