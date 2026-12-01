package view;

import interface_adapter.logged_in.LoggedInState;
import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.logout.LogoutController;
import interface_adapter.view_dashboard.ViewDashboardController;
import interface_adapter.view_dashboard.ViewDashboardViewModel;
import interface_adapter.view_members.ViewMembersController;
import interface_adapter.view_members.ViewMembersState;
import interface_adapter.view_members.ViewMembersViewModel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.CardLayout;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.beans.PropertyChangeEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeListener;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The home screen shown after logging in.
 */
public class HomeView extends JPanel implements PropertyChangeListener {

    private static final int SIDEBAR_WIDTH = 248;
    private static final int GAP = 20;
    private static final int NOON = 12;
    private static final int EVENING = 17;
    private static final Color SIDEBAR_MUTED = new Color(140, 139, 133);
    private static final Color SIDEBAR_HOVER = new Color(40, 40, 40);
    private static final Color SIDEBAR_CARD = new Color(32, 32, 32);
    private static final String DASHBOARD = "dashboard";
    private static final String GROUP = "group";

    private final LoggedInViewModel loggedInViewModel;
    private final JLabel greeting = AuthLayout.text(" ", Font.BOLD, 28f, Theme.INK);
    private final JLabel nameLabel = AuthLayout.text(" ", Font.PLAIN, 13f, Color.WHITE);
    private final JLabel emailLabel = AuthLayout.text(" ", Font.PLAIN, 12f, SIDEBAR_MUTED);
    private final JPanel groupsSlot = slot("Groups you create or join will show up here.");
    private final JPanel balancesSlot = slot("Who owes whom will show up here.");
    private final JPanel expensesSlot = slot("Expenses added to your groups will show up here.");
    private final JPanel sidebarGroups = AuthLayout.formColumn();
    private final CardLayout contentLayout = new CardLayout();
    private final JPanel content = new JPanel(contentLayout);
    private List<ViewMembersState.GroupRow> groups = new ArrayList<>();
    private ViewDashboardController viewDashboardController;
    private GroupView groupView;
    private LogoutController logoutController;
    private CreateGroupView createGroupView;
    private JoinGroupView joinGroupView;
    private ViewMembersController viewMembersController;

    public HomeView(LoggedInViewModel loggedInViewModel) {
        this.loggedInViewModel = loggedInViewModel;
        loggedInViewModel.addPropertyChangeListener(this);

        setLayout(new BorderLayout());
        setBackground(Theme.CANVAS);
        add(sidebar(), BorderLayout.WEST);
        content.setOpaque(false);
        content.add(mainArea(), DASHBOARD);
        add(content, BorderLayout.CENTER);
    }

    private JPanel sidebar() {
        final JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(Theme.INK);
        sidebar.setPreferredSize(new Dimension(SIDEBAR_WIDTH, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(28, 20, 20, 20));
        sidebar.add(AuthLayout.logo(), BorderLayout.NORTH);

        final JPanel middle = AuthLayout.formColumn();
        middle.setBorder(BorderFactory.createEmptyBorder(40, 4, 0, 0));
        middle.add(AuthLayout.text("YOUR GROUPS", Font.BOLD, 11f, SIDEBAR_MUTED));
        middle.add(Box.createVerticalStrut(10));
        middle.add(sidebarGroups);
        showSidebarGroups(new ArrayList<>());
        sidebar.add(middle, BorderLayout.CENTER);

        final RoundedPanel account = new RoundedPanel(new BorderLayout(0, 12), 20, SIDEBAR_CARD, null);
        account.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        final JPanel who = AuthLayout.formColumn();
        who.add(AuthLayout.text("Signed in as", Font.BOLD, 13f, Color.WHITE));
        who.add(Box.createVerticalStrut(4));
        who.add(nameLabel);
        who.add(Box.createVerticalStrut(2));
        who.add(emailLabel);
        account.add(who, BorderLayout.NORTH);
        final SecondaryButton logOut = new SecondaryButton("Log out", Color.WHITE, SIDEBAR_MUTED, SIDEBAR_HOVER);
        logOut.addActionListener(evt -> logoutController.execute());
        account.add(logOut, BorderLayout.SOUTH);
        sidebar.add(account, BorderLayout.SOUTH);
        return sidebar;
    }

    private JPanel mainArea() {
        final JPanel main = new JPanel(new BorderLayout(0, 28));
        main.setBackground(Theme.CANVAS);
        main.setBorder(BorderFactory.createEmptyBorder(36, 40, 36, 40));

        final JPanel header = AuthLayout.formColumn();
        header.add(greeting);
        header.add(Box.createVerticalStrut(6));
        header.add(AuthLayout.text("Here's where things stand across your groups.", Font.PLAIN, 14f, Theme.MUTED));
        final JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(header, BorderLayout.CENTER);
        final PrimaryButton newGroup = new PrimaryButton("+ New group");
        newGroup.setPreferredSize(new Dimension(150, 40));
        newGroup.addActionListener(evt -> openCreateGroup());
        final SecondaryButton joinGroup = new SecondaryButton("Join group", Theme.INK, Theme.INK, Theme.LIME);
        joinGroup.setPreferredSize(new Dimension(130, 40));
        joinGroup.addActionListener(evt -> openJoinGroup());
        final JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(joinGroup);
        buttons.add(newGroup);
        final JPanel actions = new JPanel(new BorderLayout());
        actions.setOpaque(false);
        actions.add(buttons, BorderLayout.NORTH);
        top.add(actions, BorderLayout.EAST);
        main.add(top, BorderLayout.NORTH);

        final JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        final GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1;

        c.gridx = 0;
        c.gridy = 0;
        c.weightx = 0.6;
        c.insets = new Insets(0, 0, GAP, GAP);
        grid.add(card("Your groups", groupsSlot), c);

        c.gridx = 1;
        c.weightx = 0.4;
        c.insets = new Insets(0, 0, GAP, 0);
        grid.add(card("Balances", balancesSlot), c);

        c.gridx = 0;
        c.gridy = 1;
        c.gridwidth = 2;
        c.insets = new Insets(0, 0, 0, 0);
        grid.add(card("Recent expenses", expensesSlot), c);

        main.add(grid, BorderLayout.CENTER);
        return main;
    }

    private static JPanel card(String title, JPanel content) {
        final RoundedPanel card = new RoundedPanel(new BorderLayout(0, 14), 24, Theme.SURFACE, Theme.BORDER);
        card.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));
        card.add(AuthLayout.text(title, Font.BOLD, 16f, Theme.INK), BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private static JPanel slot(String placeholder) {
        final JPanel slot = new JPanel(new BorderLayout());
        slot.setOpaque(false);
        slot.add(AuthLayout.text(placeholder, Font.PLAIN, 13f, Theme.MUTED), BorderLayout.NORTH);
        return slot;
    }

    private static void fill(JPanel slot, JComponent content) {
        slot.removeAll();
        slot.add(content, BorderLayout.CENTER);
        slot.revalidate();
        slot.repaint();
    }

    public void setGroupsContent(JComponent content) {
        fill(groupsSlot, content);
    }

    public void setBalancesContent(JComponent content) {
        fill(balancesSlot, content);
    }

    public void setRecentExpensesContent(JComponent content) {
        fill(expensesSlot, content);
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        final LoggedInState state = loggedInViewModel.getState();
        greeting.setText(timeOfDayGreeting(LocalTime.now()) + ", " + firstName(state.getName(), state.getEmail()));
        nameLabel.setText(state.getName() == null || state.getName().isBlank() ? " " : state.getName());
        emailLabel.setText(state.getEmail());
        emailLabel.setToolTipText(state.getEmail());
        showDashboard();
    }

    /** Asks the View Members use case for the logged-in user's groups. */
    private void refreshGroups() {
        if (viewMembersController != null) {
            viewMembersController.execute(loggedInViewModel.getState().getEmail());
        }
        if (viewDashboardController != null) {
            viewDashboardController.execute(loggedInViewModel.getState().getEmail());
        }
    }

    public void setDashboard(ViewDashboardController controller, ViewDashboardViewModel viewModel) {
        this.viewDashboardController = controller;
        setBalancesContent(new BalanceSummaryPanel(viewModel));
        setRecentExpensesContent(new RecentExpensesPanel(viewModel));
    }

    private void showSidebarGroups(List<ViewMembersState.GroupRow> latest) {
        groups = new ArrayList<>(latest);
        sidebarGroups.removeAll();
        if (groups.isEmpty()) {
            sidebarGroups.add(AuthLayout.text("No groups yet.", Font.PLAIN, 13f, Theme.BRAND_TEXT));
        }
        final String openId = isGroupOpen() ? groupView.getOpenGroupId() : null;
        for (ViewMembersState.GroupRow group : groups) {
            final boolean open = group.getGroupId() != null && group.getGroupId().equals(openId);
            final JLabel name = AuthLayout.text(group.getName(), open ? Font.BOLD : Font.PLAIN, 13f,
                    open ? Theme.LIME : Color.WHITE);
            name.setToolTipText("Open " + group.getName());
            GroupListPanel.makeClickable(name, new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    openGroup(group);
                }
            });
            sidebarGroups.add(name);
            sidebarGroups.add(Box.createVerticalStrut(8));
        }
        sidebarGroups.revalidate();
        sidebarGroups.repaint();
    }

    static String timeOfDayGreeting(LocalTime time) {
        if (time.getHour() < NOON) {
            return "Good morning";
        }
        if (time.getHour() < EVENING) {
            return "Good afternoon";
        }
        return "Good evening";
    }

    static String firstName(String name, String email) {
        if (name == null || name.isBlank()) {
            return displayName(email);
        }
        return name.trim().split("\\s+")[0];
    }

    static String displayName(String email) {
        if (email == null || email.isBlank()) {
            return "there";
        }
        final String first = email.split("@")[0].split("[._\\-+]")[0];
        if (first.isEmpty()) {
            return "there";
        }
        return first.substring(0, 1).toUpperCase(Locale.ROOT) + first.substring(1);
    }

    public String getViewName() {
        return loggedInViewModel.getViewName();
    }

    private void openCreateGroup() {
        if (createGroupView == null) {
            return;
        }
        createGroupView.prepare(loggedInViewModel.getState().getEmail());
        final JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "New group",
                JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setContentPane(createGroupView);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
        refreshGroups();
    }

    private void openJoinGroup() {
        if (joinGroupView == null) {
            return;
        }
        joinGroupView.prepare(loggedInViewModel.getState().getEmail());
        final JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(this), "Join group",
                JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setContentPane(joinGroupView);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
        refreshGroups();
    }

    public void setJoinGroupView(JoinGroupView joinGroupView) {
        this.joinGroupView = joinGroupView;
    }

    /** Connects the "Your groups" card and the sidebar to the View Members use case. */
    public void setViewMembers(ViewMembersController controller, ViewMembersViewModel viewModel) {
        this.viewMembersController = controller;
        setGroupsContent(new GroupListPanel(viewModel, this::openGroup));
        viewModel.addPropertyChangeListener(evt -> showSidebarGroups(viewModel.getState().getGroups()));
    }

    public void setGroupView(GroupView groupView) {
        this.groupView = groupView;
        groupView.setOnBack(this::showDashboard);
        content.add(groupView, GROUP);
    }

    private void openGroup(ViewMembersState.GroupRow group) {
        if (groupView == null || group.getGroupId() == null) {
            return;
        }
        groupView.open(group, loggedInViewModel.getState().getEmail());
        contentLayout.show(content, GROUP);
        showSidebarGroups(groups);
    }

    private void showDashboard() {
        contentLayout.show(content, DASHBOARD);
        refreshGroups();
        showSidebarGroups(groups);
    }

    private boolean isGroupOpen() {
        return groupView != null && groupView.isVisible();
    }

    public void setCreateGroupView(CreateGroupView createGroupView) {
        this.createGroupView = createGroupView;
    }

    public void setLogoutController(LogoutController logoutController) {
        this.logoutController = logoutController;
    }
}
