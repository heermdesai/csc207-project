package view;

import javax.swing.Timer;
import java.awt.Dimension;
import java.awt.HeadlessException;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.util.function.Supplier;

/**
 * A button that copies text (like a join code) to the clipboard and briefly shows "Copied!".
 */
class CopyButton extends SecondaryButton {

    private static final int RESET_DELAY_MS = 1500;

    private final String label;
    private final Timer reset;

    CopyButton(String label, int width, int height, Supplier<String> textToCopy) {
        super(label, Theme.INK, Theme.INK, Theme.LIME);
        this.label = label;
        setPreferredSize(new Dimension(width, height));
        setMaximumSize(new Dimension(width, height));
        this.reset = new Timer(RESET_DELAY_MS, evt -> setText(this.label));
        this.reset.setRepeats(false);
        addActionListener(evt -> copy(textToCopy.get()));
    }

    private void copy(String text) {
        if (text != null && !text.isBlank()) {
            try {
                Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(text), null);
                setText("Copied!");
            }
            catch (HeadlessException | IllegalStateException ex) {
                setText("Couldn't copy");
            }
            this.reset.restart();
        }
    }
}
