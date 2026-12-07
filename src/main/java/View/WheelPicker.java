package View;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.function.IntFunction;

/** Three-row, mouse-wheel/drag/keyboard picker with no backing list of numbers. */
public final class WheelPicker extends JPanel {
    private static final int ROW_HEIGHT = 24;
    private final int maximum;
    private final boolean wraps;
    private final IntFunction<String> formatter;
    private final Dimension preferredSize;
    private int value;
    private double wheelRemainder;
    private int lastDragY;
    private boolean dragged;

    public WheelPicker(String name, int maximum, boolean wraps, int width,
                       IntFunction<String> formatter) {
        if (maximum < 0) throw new IllegalArgumentException("Negative maximum");
        this.maximum = maximum;
        this.wraps = wraps;
        this.formatter = formatter;
        this.preferredSize = new Dimension(width, ROW_HEIGHT * 3 + 4);
        setOpaque(false);
        setFocusable(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        getAccessibleContext().setAccessibleName(name);
        setToolTipText("Scroll, drag, click a row, or use the arrow keys");

        addMouseWheelListener(event -> {
            requestFocusInWindow();
            wheelRemainder += event.getPreciseWheelRotation();
            int steps = (int) wheelRemainder;
            wheelRemainder -= steps;
            step(steps);
            event.consume();
        });
        MouseAdapter mouse = new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                lastDragY = e.getY();
                dragged = false;
            }
            @Override public void mouseDragged(MouseEvent e) {
                int steps = (lastDragY - e.getY()) / ROW_HEIGHT;
                if (steps != 0) {
                    step(steps);
                    lastDragY -= steps * ROW_HEIGHT;
                    dragged = true;
                }
            }
            @Override public void mouseReleased(MouseEvent e) {
                if (!dragged && contains(e.getPoint())) {
                    int offset = e.getY() - getHeight() / 2;
                    if (offset < -ROW_HEIGHT / 2) step(-1);
                    else if (offset >= ROW_HEIGHT / 2) step(1);
                }
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
        bindKey(KeyEvent.VK_UP, "previous", -1);
        bindKey(KeyEvent.VK_DOWN, "next", 1);
        bindKey(KeyEvent.VK_PAGE_UP, "previousPage", -10);
        bindKey(KeyEvent.VK_PAGE_DOWN, "nextPage", 10);
        addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { repaint(); }
            @Override public void focusLost(FocusEvent e) { repaint(); }
        });
    }

    public int getValue() { return value; }

    /** Setting a value clamps it; only user scrolling wraps cyclic columns. */
    public void setValue(int value) {
        int previous = this.value;
        this.value = Math.max(0, Math.min(maximum, value));
        wheelRemainder = 0;
        if (previous != this.value) {
            firePropertyChange("value", previous, this.value);
            repaint();
        }
    }

    private long normalize(long candidate) {
        return wraps ? Math.floorMod(candidate, (long) maximum + 1)
                : Math.max(0L, Math.min((long) maximum, candidate));
    }

    private void step(int amount) {
        if (amount == 0) return;
        int previous = value;
        value = (int) normalize((long) value + amount);
        if (previous != value) {
            firePropertyChange("value", previous, value);
            repaint();
        }
    }

    private void bindKey(int key, String name, int amount) {
        getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke(key, 0), name);
        getActionMap().put(name, new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { step(amount); }
        });
    }

    @Override public Dimension getPreferredSize() { return new Dimension(preferredSize); }
    @Override public Dimension getMinimumSize() { return getPreferredSize(); }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D copy = (Graphics2D) g.create();
        try {
            copy.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int width = getWidth(), center = getHeight() / 2;
            copy.setColor(new Color(249, 249, 249));
            copy.fillRoundRect(0, 0, width, getHeight(), 14, 14);
            copy.setColor(new Color(255, 237, 226));
            copy.fillRoundRect(2, center - ROW_HEIGHT / 2, width - 4, ROW_HEIGHT, 10, 10);
            if (hasFocus()) {
                copy.setColor(new Color(252, 82, 0));
                copy.drawRoundRect(1, 1, width - 3, getHeight() - 3, 14, 14);
            }
            for (int offset = -1; offset <= 1; offset++) {
                long candidate = (long) value + offset;
                if (!wraps && (candidate < 0 || candidate > maximum)) continue;
                String text = formatter.apply((int) normalize(candidate));
                Font font = getFont().deriveFont(offset == 0 ? Font.BOLD : Font.PLAIN,
                        offset == 0 ? 16f : 13f);
                copy.setFont(font);
                while (copy.getFontMetrics().stringWidth(text) > width - 6 && font.getSize2D() > 8f) {
                    font = font.deriveFont(font.getSize2D() - 1f);
                    copy.setFont(font);
                }
                FontMetrics fm = copy.getFontMetrics();
                copy.setColor(offset == 0 ? new Color(35, 35, 35) : new Color(135, 135, 135));
                copy.drawString(text, (width - fm.stringWidth(text)) / 2,
                        center + offset * ROW_HEIGHT + (fm.getAscent() - fm.getDescent()) / 2);
            }
        } finally { copy.dispose(); }
    }
}
