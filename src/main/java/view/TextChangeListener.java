package view;

import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Runs the same action whenever the text in a field changes (typed, deleted or replaced).
 */
class TextChangeListener implements DocumentListener {

    private final Runnable onChange;

    TextChangeListener(Runnable onChange) {
        this.onChange = onChange;
    }

    @Override
    public void insertUpdate(DocumentEvent e) {
        this.onChange.run();
    }

    @Override
    public void removeUpdate(DocumentEvent e) {
        this.onChange.run();
    }

    @Override
    public void changedUpdate(DocumentEvent e) {
        this.onChange.run();
    }
}
