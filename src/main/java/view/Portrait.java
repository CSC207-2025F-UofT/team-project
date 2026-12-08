package view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;

import javax.swing.JComponent;

import interface_adapter.hud.Mood;
import view.PortraitLook.HairStyle;

/**
 * A character's face in a round frame, drawn in code so the game needs
 * no picture files. What it looks like comes from a PortraitLook, and
 * the eyes, eyebrows and mouth change with the character's Mood.
 *
 * Everything is measured in hundredths of the portrait's size, so the
 * same drawing works small (next to the stats) and large (in the intro).
 */
public class Portrait extends JComponent {

    private static final Color EYE_COLOUR = new Color(40, 34, 34);
    private static final Color MOUTH_COLOUR = new Color(128, 44, 44);

    private final int size;
    private PortraitLook look;
    private Mood mood;

    /** Shared by the drawing methods while one face is being painted. */
    private Graphics2D g2;
    private double unit;

    /**
     * @param characterId whose face this is, e.g. Portraits.PLAYER_ID or an NPC's id
     * @param size        the width and height in pixels
     */
    public Portrait(String characterId, int size) {
        this.size = size;
        setCharacter(characterId);
    }

    /** Shows another character, with the expression they usually have. */
    public void setCharacter(String characterId) {
        look = Portraits.lookFor(characterId);
        mood = look.getUsualMood();
        repaint();
    }

    public void setMood(Mood mood) {
        this.mood = mood;
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(size, size);
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        unit = size / 100.0;

        // Nothing is drawn outside the round frame.
        g2.setClip(new Ellipse2D.Double(0, 0, size, size));
        g2.setColor(look.getBackground());
        g2.fillRect(0, 0, size, size);

        drawHairBehind();
        drawBody();
        drawHead();
        drawHairOnTop();
        drawEyes();
        drawEyebrows();
        drawMouth();
        if (look.hasGlasses()) {
            drawGlasses();
        }
        g2.dispose();
    }

    /** Long hair hangs down behind the shoulders, so it is drawn first. */
    private void drawHairBehind() {
        if (look.getHairStyle() == HairStyle.LONG) {
            g2.setColor(look.getHair());
            fillRoundRect(23, 30, 54, 62, 26);
        }
    }

    private void drawBody() {
        g2.setColor(look.getClothes());
        fillRoundRect(14, 76, 72, 50, 34);
        g2.setColor(shadow(look.getSkin()));
        fillRect(43, 64, 14, 16);
    }

    private void drawHead() {
        g2.setColor(look.getSkin());
        fillOval(28, 22, 44, 50);
    }

    private void drawHairOnTop() {
        g2.setColor(look.getHair());
        // The fringe: the top part of an oval a little bigger than the head.
        g2.fillArc(px(26), px(18), px(48), px(40), 0, 180);
        if (look.getHairStyle() == HairStyle.BUN) {
            fillOval(40, 8, 20, 18);
        }
        if (look.getHairStyle() == HairStyle.MESSY) {
            // Three tufts sticking up.
            int[] left = {30, 44, 58};
            for (int i = 0; i < left.length; i++) {
                int[] xs = {px(left[i]), px(left[i] + 7), px(left[i] + 14)};
                int[] ys = {px(24), px(9), px(24)};
                g2.fillPolygon(xs, ys, 3);
            }
        }
    }

    private void drawEyes() {
        if (mood == Mood.WORN_OUT) {
            // Half shut, with a shadow underneath.
            g2.setColor(EYE_COLOUR);
            g2.setStroke(stroke(2.2));
            drawLine(36, 46, 44, 46);
            drawLine(56, 46, 64, 46);
            g2.setColor(shadow(look.getSkin()));
            g2.setStroke(stroke(1.6));
            g2.drawArc(px(35), px(45), px(10), px(7), 200, 140);
            g2.drawArc(px(55), px(45), px(10), px(7), 200, 140);
            return;
        }
        if (mood == Mood.FRAZZLED) {
            // Wide open, with small pupils.
            g2.setColor(Color.WHITE);
            fillOval(34, 40, 12, 12);
            fillOval(54, 40, 12, 12);
            g2.setColor(EYE_COLOUR);
            fillOval(38, 44, 4, 4);
            fillOval(58, 44, 4, 4);
            return;
        }
        g2.setColor(EYE_COLOUR);
        fillOval(37, 42, 6, 8);
        fillOval(57, 42, 6, 8);
    }

    private void drawEyebrows() {
        g2.setColor(look.getHair().darker());
        g2.setStroke(stroke(2.2));
        if (mood == Mood.WORRIED || mood == Mood.FRAZZLED) {
            // The inner ends go up.
            drawLine(34, 38, 44, 34);
            drawLine(56, 34, 66, 38);
        } else if (mood == Mood.WORN_OUT) {
            drawLine(34, 39, 45, 39);
            drawLine(55, 39, 66, 39);
        } else {
            drawLine(34, 36, 45, 36);
            drawLine(55, 36, 66, 36);
        }
    }

    private void drawMouth() {
        g2.setColor(MOUTH_COLOUR);
        g2.setStroke(stroke(2.4));
        if (mood == Mood.CHEERFUL) {
            g2.drawArc(px(39), px(50), px(22), px(14), 200, 140);
        } else if (mood == Mood.OKAY) {
            g2.drawArc(px(42), px(54), px(16), px(8), 200, 140);
        } else if (mood == Mood.WORN_OUT) {
            drawLine(43, 61, 57, 61);
        } else if (mood == Mood.FRAZZLED) {
            // A wobbly line.
            drawLine(41, 61, 46, 58);
            drawLine(46, 58, 50, 62);
            drawLine(50, 62, 54, 58);
            drawLine(54, 58, 59, 61);
        } else {
            // Worried: the corners go down.
            g2.drawArc(px(42), px(58), px(16), px(10), 20, 140);
        }
    }

    private void drawGlasses() {
        g2.setColor(EYE_COLOUR);
        g2.setStroke(stroke(1.8));
        g2.drawOval(px(32), px(39), px(15), px(14));
        g2.drawOval(px(53), px(39), px(15), px(14));
        drawLine(47, 46, 53, 46);
    }

    /** The same colour a little darker, for the neck and the shadows under tired eyes. */
    private static Color shadow(Color colour) {
        return new Color(colour.getRed() * 85 / 100, colour.getGreen() * 82 / 100,
                colour.getBlue() * 80 / 100);
    }

    // The helpers below take hundredths of the portrait's size and turn them into pixels.

    private int px(double hundredths) {
        return (int) Math.round(hundredths * unit);
    }

    private BasicStroke stroke(double hundredths) {
        return new BasicStroke((float) (hundredths * unit), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
    }

    private void fillOval(double x, double y, double width, double height) {
        g2.fillOval(px(x), px(y), px(width), px(height));
    }

    private void fillRect(double x, double y, double width, double height) {
        g2.fillRect(px(x), px(y), px(width), px(height));
    }

    private void fillRoundRect(double x, double y, double width, double height, double corner) {
        g2.fillRoundRect(px(x), px(y), px(width), px(height), px(corner), px(corner));
    }

    private void drawLine(double x1, double y1, double x2, double y2) {
        g2.drawLine(px(x1), px(y1), px(x2), px(y2));
    }
}
