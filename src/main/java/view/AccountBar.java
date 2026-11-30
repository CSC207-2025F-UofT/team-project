package view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * The account sidebar at the top of the gallery's left column. A visitor who has not signed in sees a Log in
 * button; an adopter who has signed in sees an avatar, their user id and the personal pages: My profile, Marked,
 * My applications and Sign out.
 */
public class AccountBar extends JPanel {
    private static final int AVATAR_SIZE = 64;

    private final Avatar avatar = new Avatar();
    private final JLabel greeting = new JLabel();
    private final JButton logIn = new JButton("Log in");
    private final JButton profile = new JButton("My profile");
    private final JButton marked = new JButton("Marked");
    private final JButton applications = new JButton("My applications");
    private final JButton signOut = new JButton("Sign out");

    /**
     * Creates the sidebar. It starts in the signed-out state.
     *
     * @param onLogIn opens the login screen
     * @param onProfile opens My profile
     * @param onMarked opens the Marked page
     * @param onApplications opens My applications
     * @param onSignOut signs the adopter out
     */
    public AccountBar(Runnable onLogIn, Runnable onProfile, Runnable onMarked, Runnable onApplications,
                      Runnable onSignOut) {
        super();
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 8, 12));
        getAccessibleContext().setAccessibleName("Account");
        greeting.putClientProperty("html.disable", true);
        greeting.setFont(greeting.getFont().deriveFont(Font.BOLD));
        greeting.getAccessibleContext().setAccessibleName("Signed in user");
        setUp(logIn, "Log in", KeyEvent.VK_L, onLogIn);
        setUp(profile, "My profile", KeyEvent.VK_Y, onProfile);
        setUp(marked, "Marked", KeyEvent.VK_M, onMarked);
        setUp(applications, "My applications", KeyEvent.VK_A, onApplications);
        setUp(signOut, "Sign out", KeyEvent.VK_O, onSignOut);
        add(avatar);
        add(Box.createVerticalStrut(6));
        add(greeting);
        add(Box.createVerticalStrut(8));
        add(logIn);
        add(profile);
        add(marked);
        add(applications);
        add(signOut);
        for (Component component : getComponents()) {
            ((JComponent) component).setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        showGuest();
    }

    private void setUp(JButton button, String name, int mnemonic, Runnable action) {
        button.setMnemonic(mnemonic);
        button.getAccessibleContext().setAccessibleName(name);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, button.getPreferredSize().height));
        button.addActionListener(event -> action.run());
    }

    /**
     * Shows what a visitor who has not signed in sees.
     */
    public void showGuest() {
        greeting.setText("Browsing as a guest");
        avatar.setInitial("?");
        logIn.setVisible(true);
        profile.setVisible(false);
        marked.setVisible(false);
        applications.setVisible(false);
        signOut.setVisible(false);
    }

    /**
     * Shows what a signed-in adopter sees.
     *
     * @param name the adopter's user id as shown on screen
     */
    public void showSignedIn(String name) {
        greeting.setText("User id: " + name);
        avatar.setInitial(name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase());
        logIn.setVisible(false);
        profile.setVisible(true);
        marked.setVisible(true);
        applications.setVisible(true);
        signOut.setVisible(true);
    }

    /** A round avatar with the first letter of the user id. */
    private static final class Avatar extends JPanel {
        private String initial = "?";

        Avatar() {
            final Dimension size = new Dimension(AVATAR_SIZE, AVATAR_SIZE);
            setOpaque(false);
            setPreferredSize(size);
            setMinimumSize(size);
            setMaximumSize(size);
            getAccessibleContext().setAccessibleName("Avatar");
        }

        void setInitial(String initial) {
            this.initial = initial;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            final Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(new Color(0x7B8FA1));
            g2.fillOval(0, 0, AVATAR_SIZE - 1, AVATAR_SIZE - 1);
            g2.setColor(Color.WHITE);
            g2.setFont(getFont().deriveFont(Font.BOLD, 28f));
            final int width = g2.getFontMetrics().stringWidth(initial);
            g2.drawString(initial, (AVATAR_SIZE - width) / 2,
                    (AVATAR_SIZE + g2.getFontMetrics().getAscent() - g2.getFontMetrics().getDescent()) / 2);
            g2.dispose();
        }
    }
}
