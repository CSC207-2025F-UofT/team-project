package view;

import javax.swing.AbstractButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JViewport;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.text.JTextComponent;
import java.awt.AWTEvent;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.AWTEventListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;

/**
 * A bar that floats over scrolling content and can fade to slightly see-through, showing the
 * content behind it softly blurred, and back to solid. The bar's background and the backgrounds
 * of its fields, dropdowns and buttons fade together; their text stays solid. Clicking anywhere
 * on the bar, its controls included, makes it solid again. The mouse wheel over the bar scrolls
 * the content under it.
 */
final class FadingHeader extends JPanel {
    /** How opaque the backgrounds are when faded: the content shows through, but not clearly. */
    static final float FADED_ALPHA = 0.78f;
    private static final int FADE_MILLIS = 180;
    private static final int FRAME_MILLIS = 15;
    // The content behind is drawn at 1 / BLUR_FACTOR size and stretched back, which blurs it.
    private static final int BLUR_FACTOR = 4;
    // Remembers a control's own background, to fade from and return to.
    private static final String SOLID_BACKGROUND = "OnlyFashion.solidBackground";

    private final Color background;
    private final JScrollPane content;
    private final Timer timer = new Timer(FRAME_MILLIS, event -> step());
    // Clicks on the controls go to the controls, not to this bar, so they are watched for here.
    private final AWTEventListener clickWatcher = event -> {
        if (event.getID() == MouseEvent.MOUSE_PRESSED && event.getSource() instanceof Component
                && SwingUtilities.isDescendingFrom((Component) event.getSource(), this)) {
            makeSolid();
        }
    };
    private float alpha = 1f;
    private float targetAlpha = 1f;
    private float startAlpha = 1f;
    private long fadeStart;
    private BufferedImage blurSize;

    /**
     * @param layout how the bar lays out its controls
     * @param background the colour behind the controls when solid
     * @param content the scrolling content the bar floats over: it is blurred behind the bar,
     *                and the mouse wheel over the bar scrolls it
     */
    FadingHeader(LayoutManager layout, Color background, JScrollPane content) {
        super(layout);
        this.background = background;
        this.content = content;
        setOpaque(false);
        // Listening for clicks also stops them reaching the content under a see-through bar.
        addMouseListener(new MouseAdapter() { });
        addMouseWheelListener(event -> content.dispatchEvent(
                SwingUtilities.convertMouseEvent(this, event, content)));
    }

    /** Fades the backgrounds to slightly see-through, unless they already are. */
    void fade() {
        animateTo(FADED_ALPHA);
    }

    /** Fades the backgrounds back to solid, unless they already are. */
    void makeSolid() {
        animateTo(1f);
    }

    /** How opaque the backgrounds are now, from 0 (clear) to 1 (solid). */
    float backgroundAlpha() {
        return alpha;
    }

    private void animateTo(float target) {
        if (target == targetAlpha) {
            return;
        }
        startAlpha = alpha;
        targetAlpha = target;
        fadeStart = System.currentTimeMillis();
        timer.start();
    }

    private void step() {
        long elapsed = System.currentTimeMillis() - fadeStart;
        float progress = Math.min(1f, elapsed / (float) FADE_MILLIS);
        alpha = startAlpha + (targetAlpha - startAlpha) * progress;
        if (progress >= 1f) {
            alpha = targetAlpha;
            timer.stop();
        }
        fadeControls(this);
        repaint();
    }

    /** Gives every field, dropdown and button on the bar the bar's background opacity. */
    private void fadeControls(Container container) {
        for (Component child : container.getComponents()) {
            if (child instanceof AbstractButton
                    && ((AbstractButton) child).getUI() instanceof RoundedButtonUI) {
                ((AbstractButton) child).putClientProperty(RoundedButtonUI.FILL_ALPHA, alpha);
                child.repaint();
            } else if (child instanceof JTextComponent || child instanceof JComboBox) {
                fadeBackground((JComponent) child);
            } else if (child instanceof Container) {
                fadeControls((Container) child);
            }
        }
    }

    private void fadeBackground(JComponent control) {
        Object saved = control.getClientProperty(SOLID_BACKGROUND);
        Color solid = saved instanceof Color ? (Color) saved : control.getBackground();
        control.putClientProperty(SOLID_BACKGROUND, solid);
        control.setBackground(alpha >= 1f ? solid : new Color(solid.getRed(), solid.getGreen(),
                solid.getBlue(), Math.round(alpha * solid.getAlpha())));
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            if (alpha < 1f) {
                paintBlurredContent(g);
            }
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g.setColor(background);
            g.fillRect(0, 0, getWidth(), getHeight());
        } finally {
            g.dispose();
        }
        super.paintComponent(graphics);
    }

    /**
     * Paints the content behind the bar, blurred: drawn small, then stretched back to full
     * size, which smooths it out. Drawing it small also keeps this quick while scrolling.
     */
    private void paintBlurredContent(Graphics2D g) {
        int width = getWidth();
        int height = getHeight();
        int blurWidth = Math.max(1, width / BLUR_FACTOR);
        int blurHeight = Math.max(1, height / BLUR_FACTOR);
        blurSize = reuse(blurSize, blurWidth, blurHeight);

        JViewport viewport = content.getViewport();
        Point offset = SwingUtilities.convertPoint(this, 0, 0, viewport);
        Graphics2D small = blurSize.createGraphics();
        try {
            small.setColor(viewport.getBackground());
            small.fillRect(0, 0, blurWidth, blurHeight);
            small.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            small.scale(blurWidth / (double) width, blurHeight / (double) height);
            small.translate(-offset.x, -offset.y);
            // Without a clip Swing would draw all of the content, not just what is behind the bar.
            small.clipRect(offset.x, offset.y, width, height);
            // Printing, not painting, so Swing does not reuse the screen buffer it is painting
            // into right now.
            viewport.print(small);
        } finally {
            small.dispose();
        }

        Graphics2D stretched = (Graphics2D) g.create();
        try {
            stretched.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            stretched.drawImage(blurSize, 0, 0, width, height, null);
        } finally {
            stretched.dispose();
        }
    }

    private static BufferedImage reuse(BufferedImage image, int width, int height) {
        if (image != null && image.getWidth() == width && image.getHeight() == height) {
            return image;
        }
        return new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
    }

    @Override
    public void addNotify() {
        super.addNotify();
        Toolkit.getDefaultToolkit().addAWTEventListener(clickWatcher, AWTEvent.MOUSE_EVENT_MASK);
    }

    @Override
    public void removeNotify() {
        Toolkit.getDefaultToolkit().removeAWTEventListener(clickWatcher);
        timer.stop();
        super.removeNotify();
    }
}
