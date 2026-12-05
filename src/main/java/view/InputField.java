package view;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

/**
 * A rounded text field; password fields also get a Show/Hide button.
 */
class InputField extends RoundedPanel {

    private static final int HEIGHT = 44;
    static final String SHOW = "Show";
    static final String HIDE = "Hide";

    private final JTextField field;

    InputField(JTextField field) {
        super(new BorderLayout(), 20, Theme.SURFACE, Theme.BORDER);
        this.field = field;
        field.setBorder(BorderFactory.createEmptyBorder());
        field.setOpaque(false);
        field.setFont(Theme.font(Font.PLAIN, 14f));
        field.setForeground(Theme.INK);
        field.setCaretColor(Theme.INK);
        setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
        add(field, BorderLayout.CENTER);
        if (field instanceof JPasswordField) {
            add(revealToggle((JPasswordField) field), BorderLayout.EAST);
        }
        setAlignmentX(LEFT_ALIGNMENT);
        setPreferredSize(new Dimension(400, HEIGHT));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, HEIGHT));
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                setBorderColor(Theme.INK);
            }

            @Override
            public void focusLost(FocusEvent e) {
                setBorderColor(Theme.BORDER);
            }
        });
    }

    static JButton revealToggle(JPasswordField passwordField) {
        final char hiddenChar = passwordField.getEchoChar();
        final JButton toggle = new JButton(SHOW);
        toggle.setFont(Theme.font(Font.BOLD, 12f));
        toggle.setForeground(Theme.MUTED);
        toggle.setContentAreaFilled(false);
        toggle.setBorderPainted(false);
        toggle.setFocusPainted(false);
        toggle.setFocusable(false);
        toggle.setMargin(new Insets(0, 8, 0, 0));
        toggle.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        toggle.setToolTipText("Show or hide the password");
        toggle.addActionListener(evt -> {
            if (passwordField.getEchoChar() != 0) {
                passwordField.setEchoChar((char) 0);
                toggle.setText(HIDE);
            }
            else {
                passwordField.setEchoChar(hiddenChar);
                toggle.setText(SHOW);
            }
        });
        return toggle;
    }

    JTextField getField() {
        return this.field;
    }
}
