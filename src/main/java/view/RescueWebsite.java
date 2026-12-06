package view;

import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.font.TextAttribute;
import java.io.IOException;
import java.net.URI;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;

/** Shows who listed a cat and opens that rescue's website when one is supplied. */
final class RescueWebsite {
    private RescueWebsite() {
    }

    static JComponent label(String organization, String website) {
        if (website.isEmpty()) {
            final JLabel name = new JLabel();
            name.putClientProperty("html.disable", true);
            name.setText(organization);
            name.setToolTipText(organization);
            return name;
        }
        final JButton link = new JButton();
        link.putClientProperty("html.disable", true);
        link.setText(organization);
        link.setBorder(BorderFactory.createEmptyBorder(2, 0, 2, 0));
        link.setContentAreaFilled(false);
        link.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        link.setFont(link.getFont().deriveFont(Map.of(TextAttribute.UNDERLINE, TextAttribute.UNDERLINE_ON)));
        link.setToolTipText("Visit " + organization);
        link.getAccessibleContext().setAccessibleName("Visit " + organization);
        link.addActionListener(event -> open(link, website));
        return link;
    }

    private static void open(JComponent parent, String website) {
        try {
            Desktop.getDesktop().browse(URI.create(website));
        } catch (IOException | IllegalArgumentException | UnsupportedOperationException exception) {
            JOptionPane.showMessageDialog(parent, "Open this website in your browser:\n" + website,
                    "Rescue website", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
