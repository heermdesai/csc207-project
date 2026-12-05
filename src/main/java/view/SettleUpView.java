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
    private final JList<String> paymentsList = new JList<>(this.paymentLines);
    private final JLabel statusLabel = AuthLayout.text(" ", Font.PLAIN, 13f, Theme.MUTED);
    private final JLabel errorLabel = AuthLayout.text(" ", Font.PLAIN, 13f, Theme.ERROR);
    private String groupId;
    private SettleUpController controller;

    /**
     * Creates a new settle up view.
     * @param viewModel the view model
     */
    public SettleUpView(SettleUpViewModel viewModel) {
        this.viewModel = viewModel;
        this.viewModel.addPropertyChangeListener(this);
        this.paymentsList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        setLayout(new BorderLayout(0, 12));
        setBackground(Theme.CANVAS);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        add(AuthLayout.heading("Settle up", "Choose a suggested payment after it has been made."),
                BorderLayout.NORTH);

        final JScrollPane paymentsScroll = new JScrollPane(this.paymentsList);
        paymentsScroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        add(paymentsScroll, BorderLayout.CENTER);

        final JButton markPaidButton = new PrimaryButton("Mark selected payment as paid");
        markPaidButton.addActionListener(event -> markSelectedPaymentAsPaid());
        final JPanel footer = AuthLayout.formColumn();
        footer.add(this.errorLabel);
        footer.add(this.statusLabel);
        footer.add(markPaidButton);
        add(footer, BorderLayout.SOUTH);
    }

    /**
     * Returns the view name.
     * @return the view name
     */
    public String getViewName() {
        return SettleUpViewModel.VIEW_NAME;
    }

    /**
     * Sets the group id.
     * @param groupId the new group id
     */
    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    /**
     * Sets the settle up controller.
     * @param controller the new controller
     */
    public void setSettleUpController(SettleUpController controller) {
        this.controller = controller;
    }

    private void markSelectedPaymentAsPaid() {
        final int selectedIndex = this.paymentsList.getSelectedIndex();
        final SettleUpState state = this.viewModel.getState();
        if (selectedIndex < 0 || selectedIndex >= state.getTransfers().size()) {
            this.statusLabel.setText("Select a suggested payment first.");
        }
        else {
            final PaymentRow transfer = state.getTransfers().get(selectedIndex);
            this.controller.recordSettlement(this.groupId, transfer.getFromEmail(), transfer.getToEmail(),
                    transfer.getAmount().toPlainString());
        }
    }

    @Override
    public void propertyChange(PropertyChangeEvent event) {
        final SettleUpState state = (SettleUpState) event.getNewValue();
        this.paymentsList.clearSelection();
        this.paymentLines.clear();
        String errorText = " ";
        if (state.getError() != null) {
            errorText = state.getError();
        }
        this.errorLabel.setText(errorText);

        if (state.getError() != null) {
            this.statusLabel.setText(" ");
        }
        else if (state.isNothingToSettle()) {
            this.statusLabel.setText("Nothing to settle.");
        }
        else {
            this.statusLabel.setText("Mark a payment as paid after you have sent it.");
            for (PaymentRow transfer : state.getTransfers()) {
                this.paymentLines.addElement(transfer.getFromEmail() + " pays "
                        + transfer.getToEmail() + ": " + transfer.getAmount().toPlainString()
                        + " " + state.getCurrencyCode());
            }
        }
    }
}
