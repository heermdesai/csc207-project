package view;

import interface_adapter.settle_up.SettleUpController;
import interface_adapter.settle_up.SettleUpState;
import interface_adapter.settle_up.SettleUpState.PaymentRow;
import interface_adapter.settle_up.SettleUpViewModel;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import java.awt.BorderLayout;
import java.awt.Font;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/**
 * Displays suggested payments and lets a member record one after paying it.
 */
public class SettleUpView extends JPanel implements PropertyChangeListener {

    private final SettleUpViewModel viewModel;
    private final DefaultListModel<String> paymentLines = new DefaultListModel<>();
    private final JList<String> paymentsList = new JList<>(paymentLines);
    private final JLabel statusLabel = AuthLayout.text(" ", Font.PLAIN, 13f, Theme.MUTED);
    private final JLabel errorLabel = AuthLayout.text(" ", Font.PLAIN, 13f, Theme.ERROR);
    private String groupId;
    private SettleUpController controller;

    public SettleUpView(SettleUpViewModel viewModel) {
        this.viewModel = viewModel;
        this.viewModel.addPropertyChangeListener(this);
        paymentsList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.CANVAS);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        add(AuthLayout.heading("Settle up", "Choose a suggested payment after it has been made."),
                BorderLayout.NORTH);

        JScrollPane paymentsScroll = new JScrollPane(paymentsList);
        paymentsScroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        add(paymentsScroll, BorderLayout.CENTER);

        JButton markPaidButton = new PrimaryButton("Mark selected payment as paid");
        markPaidButton.addActionListener(event -> markSelectedPaymentAsPaid());
        JPanel footer = AuthLayout.formColumn();
        footer.add(errorLabel);
        footer.add(statusLabel);
        footer.add(markPaidButton);
        add(footer, BorderLayout.SOUTH);
    }

    public String getViewName() {
        return SettleUpViewModel.VIEW_NAME;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public void setSettleUpController(SettleUpController controller) {
        this.controller = controller;
    }

    private void markSelectedPaymentAsPaid() {
        int selectedIndex = paymentsList.getSelectedIndex();
        SettleUpState state = viewModel.getState();
        if (selectedIndex < 0 || selectedIndex >= state.getTransfers().size()) {
            statusLabel.setText("Select a suggested payment first.");
            return;
        }

        PaymentRow transfer = state.getTransfers().get(selectedIndex);
        controller.recordSettlement(groupId, transfer.getFromEmail(), transfer.getToEmail(),
                transfer.getAmount().toPlainString());
    }

    @Override
    public void propertyChange(PropertyChangeEvent event) {
        SettleUpState state = (SettleUpState) event.getNewValue();
        paymentsList.clearSelection();
        paymentLines.clear();
        errorLabel.setText(state.getError() == null ? " " : state.getError());

        if (state.getError() != null) {
            statusLabel.setText(" ");
            return;
        }
        if (state.isNothingToSettle()) {
            statusLabel.setText("Nothing to settle.");
            return;
        }

        statusLabel.setText("Mark a payment as paid after you have sent it.");
        for (PaymentRow transfer : state.getTransfers()) {
            paymentLines.addElement(transfer.getFromEmail() + " pays "
                    + transfer.getToEmail() + ": " + transfer.getAmount().toPlainString()
                    + " " + state.getCurrencyCode());
        }
    }
}
