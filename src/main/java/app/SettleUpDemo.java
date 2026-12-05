package app;

import data_access.InMemoryExpenseDataAccessObject;
import entity.EqualSplitStrategy;
import entity.Expense;
import entity.Group;
import entity.Settlement;
import interface_adapter.settle_up.SettleUpController;
import interface_adapter.settle_up.SettleUpPresenter;
import interface_adapter.settle_up.SettleUpViewModel;
import use_case.settle_up.RecordSettlementInteractor;
import use_case.settle_up.SuggestTransfersInteractor;
import view.SettleUpView;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Temporary screen for trying the Settle Up use case before it is added to the group page.
 */
public class SettleUpDemo {

    private static final String ALICE = "alice@mail.com";
    private static final String BOB = "bob@mail.com";
    private static final String CHEN = "chen@mail.com";
    private static final String STRANGER = "stranger@mail.com";

    /**
     * Starts the program.
     * @param args the command-line arguments (not used)
     */
    public static void main(String[] args) {
        final Group group = new Group("g1", "Roommates", "ABC123", "CAD", ALICE);
        group.addMember(BOB);
        group.addMember(CHEN);

        final InMemoryExpenseDataAccessObject storage = new InMemoryExpenseDataAccessObject();
        storage.addGroup(group);
        storage.setCurrentEmail(ALICE);
        storage.saveExpense(new Expense("e1", "g1", "Groceries", ALICE,
                List.of(ALICE, BOB, CHEN), new BigDecimal("90.00"), "CAD",
                LocalDate.of(2026, 1, 5), new EqualSplitStrategy()));
        storage.saveExpense(new Expense("e2", "g1", "Internet", BOB,
                List.of(BOB, CHEN), new BigDecimal("30.00"), "CAD",
                LocalDate.of(2026, 1, 8), new EqualSplitStrategy()));
        storage.saveSettlement(new Settlement("s1", "g1", CHEN, ALICE,
                new BigDecimal("20.00"), LocalDate.of(2026, 1, 10)));

        final SettleUpViewModel viewModel = new SettleUpViewModel();
        final SettleUpPresenter presenter = new SettleUpPresenter(viewModel);
        final SettleUpController controller = new SettleUpController(
                new SuggestTransfersInteractor(storage, presenter),
                new RecordSettlementInteractor(storage, presenter));
        final SettleUpView settleUpView = new SettleUpView(viewModel);
        settleUpView.setGroupId(group.getId());
        settleUpView.setSettleUpController(controller);

        final JComboBox<String> viewAs = new JComboBox<>(new String[] {ALICE, BOB, CHEN, STRANGER});
        viewAs.addActionListener(event -> {
            storage.setCurrentEmail((String) viewAs.getSelectedItem());
            controller.suggestTransfers(group.getId());
        });

        final JPanel demoControls = new JPanel();
        demoControls.setLayout(new BoxLayout(demoControls, BoxLayout.Y_AXIS));
        demoControls.add(new JLabel("Demo user:"));
        demoControls.add(viewAs);
        demoControls.add(Box.createVerticalStrut(12));
        demoControls.add(settleUpView);

        final JFrame frame = new JFrame("Splitter: Settle Up");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(demoControls);
        frame.setSize(720, 560);
        frame.setVisible(true);

        controller.suggestTransfers(group.getId());
    }
}
