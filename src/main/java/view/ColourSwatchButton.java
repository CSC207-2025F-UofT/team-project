package view;

import javax.swing.*;
import java.awt.*;

/**
 * A square button that is filled with one colour.
 * An empty swatch (no colour) is drawn white.
 */
public class ColourSwatchButton extends JButton {
    private static final Color BORDER_COLOUR = Color.GRAY;
    private static final Color SELECTED_COLOUR = Color.BLACK;

    private Color colour;
    private boolean chosen;

    /**
     * @param size the width and height of the square, in pixels
     */
    public ColourSwatchButton(int size) {
        final Dimension dimension = new Dimension(size, size);
        setPreferredSize(dimension);
        setMinimumSize(dimension);
        setMaximumSize(dimension);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    /**
     * Sets the colour shown, or null for an empty swatch.
     */
    public void setColour(Color colour) {
        this.colour = colour;
        repaint();
    }

    public Color getColour() {
        return colour;
    }

    /**
     * Shows a thick black outline, e.g. for the palette colour that is being drawn with.
     */
    public void setChosen(boolean chosen) {
        this.chosen = chosen;
        repaint();
    }

    public boolean isChosen() {
        return chosen;
    }

    @Override
    protected void paintComponent(Graphics g) {
        final int w = getWidth();
        final int h = getHeight();
        g.setColor(colour != null ? colour : Color.WHITE);
        g.fillRect(0, 0, w, h);

        if (chosen) {
            g.setColor(SELECTED_COLOUR);
            for (int i = 0; i < 3; i++) {
                g.drawRect(i, i, w - 1 - 2 * i, h - 1 - 2 * i);
            }
            g.setColor(Color.WHITE);
            g.drawRect(3, 3, w - 7, h - 7);
        }
        else {
            g.setColor(getModel().isRollover() && isEnabled() ? Color.DARK_GRAY : BORDER_COLOUR);
            g.drawRect(0, 0, w - 1, h - 1);
        }
    }
}
