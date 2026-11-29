package view.setup;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import view.homepage.HomePageStyle;

/** Shared look for the Log In and Sign Up pages, matching the Canva design. */
final class SetUpStyle {
    static final Color LIME = new Color(0xc7efa1);
    static final Color FIELD_LINE = new Color(0x9aa39c);
    static final Color MUTED = HomePageStyle.PROFILE_MUTED;
    static final Color ERROR = new Color(0xc0392b);
    static final Color BUTTON = new Color(0xe9f7da);
    static final Color CARD = new Color(0xf7faf4);
    static final Color FIELD_FILL = new Color(0xe4e8e3);

    private SetUpStyle() {
    }

    /** A small grey label above a text box, like "username". */
    static JLabel caption(String text) {
        JLabel caption = HomePageStyle.label(text, HomePageStyle.UI_FONT.deriveFont(12f));
        caption.setHorizontalAlignment(SwingConstants.LEFT);
        caption.setForeground(MUTED);
        return caption;
    }

    /** A text box drawn as a single line underneath, like on the Log In page. */
    static void underline(JTextField field) {
        field.setOpaque(false);
        field.setFont(HomePageStyle.UI_FONT.deriveFont(15f));
        field.setForeground(HomePageStyle.INK);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, FIELD_LINE),
                BorderFactory.createEmptyBorder(2, 2, 4, 2)));
    }

    /** A grey rounded text box, like on the Sign Up page. */
    static void roundedBox(JTextField field) {
        field.setOpaque(false);
        field.setFont(HomePageStyle.UI_FONT.deriveFont(15f));
        field.setForeground(HomePageStyle.INK);
        field.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));
    }

    /** The red or green message line under the form. */
    static JLabel messageLabel() {
        JLabel message = HomePageStyle.label(" ", HomePageStyle.UI_FONT.deriveFont(12f));
        message.setForeground(ERROR);
        return message;
    }

    /** A text link such as "Don't have an account? Sign up". */
    static JButton link(String text, Runnable onClick) {
        JButton link = new JButton(text);
        link.setFont(HomePageStyle.UI_FONT.deriveFont(Font.PLAIN, 12f));
        link.setForeground(MUTED);
        link.setBorderPainted(false);
        link.setContentAreaFilled(false);
        link.setFocusPainted(false);
        link.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        link.addActionListener(event -> onClick.run());
        return link;
    }

    /** Draws the lime blobs and the dashed trail in the background. */
    static void paintBackground(Graphics graphics, int width, int height) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(HomePageStyle.PAPER);
        g.fillRect(0, 0, width, height);

        g.setColor(LIME);
        Path2D topBlob = new Path2D.Float();
        topBlob.moveTo(0, 0);
        topBlob.lineTo(width * 0.42, 0);
        topBlob.curveTo(width * 0.30, height * 0.07, width * 0.18, height * 0.10, 0, height * 0.14);
        topBlob.closePath();
        g.fill(topBlob);

        Path2D bottomBlob = new Path2D.Float();
        bottomBlob.moveTo(width, height * 0.48);
        bottomBlob.curveTo(width * 0.80, height * 0.55, width * 0.95, height * 0.68, width * 0.62, height * 0.76);
        bottomBlob.curveTo(width * 0.30, height * 0.84, width * 0.10, height * 0.86, 0, height * 0.88);
        bottomBlob.lineTo(0, height);
        bottomBlob.lineTo(width, height);
        bottomBlob.closePath();
        g.fill(bottomBlob);

        g.setColor(new Color(0x3b4a3f));
        g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f,
                new float[] {6f, 7f}, 0f));
        Path2D trail = new Path2D.Float();
        trail.moveTo(width * 0.80, height * 0.40);
        trail.curveTo(width * 0.98, height * 0.46, width * 0.86, height * 0.58, width * 0.97, height * 0.66);
        trail.moveTo(width * 0.98, height * 0.80);
        trail.curveTo(width * 0.80, height * 0.86, width * 0.92, height * 0.93, width * 0.70, height * 1.0);
        g.draw(trail);
        g.dispose();
    }
}