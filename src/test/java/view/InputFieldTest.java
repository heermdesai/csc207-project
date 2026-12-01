package view;

import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import javax.swing.JPasswordField;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class InputFieldTest {

    @Test
    void toggleShowsThenHidesThePassword() {
        final JPasswordField password = new JPasswordField("password123");
        final char hidden = password.getEchoChar();
        final JButton toggle = InputField.revealToggle(password);

        toggle.doClick();
        assertEquals(0, password.getEchoChar());
        assertEquals(InputField.HIDE, toggle.getText());

        toggle.doClick();
        assertEquals(hidden, password.getEchoChar());
        assertNotEquals(0, password.getEchoChar());
        assertEquals(InputField.SHOW, toggle.getText());
    }
}
