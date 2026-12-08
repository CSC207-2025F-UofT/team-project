package view;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JLabel;

/**
 * A short piece of text on a rounded, tinted background, like a tag.
 * The stats panel uses chips for the weather, the money and the time
 * left, and the inventory uses one for an item that has no button.
 */
public class Chip extends JLabel {

    private final Color fill;

    public Chip(String text, Color fill, Color textColor) {
        super(text);
        this.fill = fill;
        setFont(Theme.BOLD_FONT);
        setForeground(textColor);
        setBorder(BorderFactory.createEmptyBorder(4, 12, 4, 12));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(fill);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
        g2.dispose();

        // The label draws the text on top.
        super.paintComponent(g);
    }
}
