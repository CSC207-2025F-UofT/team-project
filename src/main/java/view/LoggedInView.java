package view;

import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.logged_in.LoggedInViewModelListener;
import interface_adapter.logout.LogoutController;
import java.awt.BorderLayout;
import java.awt.Component;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Displays the signed-in user and their workspace.
 */
public class LoggedInView extends JPanel implements LoggedInViewModelListener {
    private final LoggedInViewModel model;
    private final Runnable onSessionChanged;
    private final JLabel username = new JLabel();
    private final JButton logout = new JButton("Log out");
    private LogoutController controller;

    public LoggedInView(LoggedInViewModel model, JComponent workspace, Runnable onSessionChanged) {
        super(new BorderLayout());
        this.model = model;
        this.onSessionChanged = onSessionChanged;
        model.addListener(this);
        username.setName("session.username");
        logout.setName("session.logout");
        logout.addActionListener(event -> controller.execute());

        if (workspace == null) {
            JPanel form = AccountViewSupport.form("Research workspace", "You are signed in.");
            username.setAlignmentX(Component.LEFT_ALIGNMENT);
            logout.setAlignmentX(Component.LEFT_ALIGNMENT);
            form.add(username);
            form.add(Box.createVerticalStrut(28));
            form.add(logout);
            form.add(Box.createVerticalGlue());
            add(form);
        } else {
            JPanel header = new JPanel(new BorderLayout());
            header.setBorder(BorderFactory.createEmptyBorder(12, 16, 8, 16));
            header.add(username, BorderLayout.CENTER);
            header.add(logout, BorderLayout.EAST);
            add(header, BorderLayout.NORTH);
            add(workspace, BorderLayout.CENTER);
        }
    }

    public void setLogoutController(LogoutController controller) {
        this.controller = controller;
    }

    @Override
    public void stateChanged() {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(this::stateChanged);
            return;
        }
        username.setText("Signed in as " + model.getState().getUsername());
        onSessionChanged.run();
    }
}
