package view;

import javax.swing.JFrame;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.Taskbar;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.List;

/**
 * Draws the app icon from the logo and sets it as the window (and Mac Dock) icon.
 */
public final class AppIcon {

    private static final Color TILE = new Color(20, 20, 20);
    private static final double MARGIN_RATIO = 0.09;
    private static final double CORNER_RATIO = 0.22;
    private static final double COIN_RATIO = 0.5;

    private AppIcon() {
    }

    /**
     * Applies.
     * @param frame the frame
     */
    public static void apply(JFrame frame) {
        final List<Image> sizes = List.of(create(16), create(32), create(64), create(128), create(512));
        frame.setIconImages(sizes);
        try {
            if (Taskbar.isTaskbarSupported() && Taskbar.getTaskbar().isSupported(Taskbar.Feature.ICON_IMAGE)) {
                Taskbar.getTaskbar().setIconImage(create(512));
            }
        }
        catch (UnsupportedOperationException | SecurityException ex) {
            frame.setIconImages(sizes);
        }
    }

    static BufferedImage create(int size) {
        final BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        final Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        final double margin = size * MARGIN_RATIO;
        final double tile = size - 2 * margin;
        final double corner = tile * CORNER_RATIO;
        g.setColor(TILE);
        g.fill(new RoundRectangle2D.Double(margin, margin, tile, tile, corner * 2, corner * 2));
        final double coin = tile * COIN_RATIO;
        LogoMark.paint(g, (size - coin) / 2.0, (size - coin) / 2.0, coin);
        g.dispose();
        return image;
    }
}
