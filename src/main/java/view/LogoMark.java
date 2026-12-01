package view;

import javax.swing.JComponent;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Arc2D;

class LogoMark extends JComponent {

    private static final double GAP_RATIO = 0.16;

    LogoMark(int size) {
        setPreferredSize(new Dimension(size, size));
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        final Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        final double size = Math.min(getWidth(), getHeight());
        final double gap = size * GAP_RATIO;
        final double diameter = size - gap;
        final double x = (getWidth() - size) / 2.0;
        final double y = (getHeight() - diameter) / 2.0;

        g.setColor(Theme.LIME);
        g.fill(new Arc2D.Double(x, y, diameter, diameter, 90, 180, Arc2D.CHORD));
        g.setColor(Color.WHITE);
        g.fill(new Arc2D.Double(x + gap, y, diameter, diameter, -90, 180, Arc2D.CHORD));
        g.dispose();
    }
}
