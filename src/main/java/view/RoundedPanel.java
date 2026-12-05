package view;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;

/**
 * A panel with rounded corners and an optional border colour.
 */
class RoundedPanel extends JPanel {

    private final int arc;
    private Color fill;
    private Color border;

    RoundedPanel(LayoutManager layout, int arc, Color fill, Color border) {
        super(layout);
        this.arc = arc;
        this.fill = fill;
        this.border = border;
        setOpaque(false);
    }

    void setFill(Color fill) {
        this.fill = fill;
        repaint();
    }

    void setBorderColor(Color border) {
        this.border = border;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        final Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (this.fill != null) {
            g2.setColor(this.fill);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, this.arc, this.arc);
        }
        if (this.border != null) {
            g2.setColor(this.border);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, this.arc, this.arc);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
