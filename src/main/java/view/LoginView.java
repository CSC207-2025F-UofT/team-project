package view;

import interface_adapter.login.LoginController;
import interface_adapter.login.LoginViewModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.beans.PropertyChangeListener;
import java.util.Optional;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import use_case.login.LoginOutputData;

public class LoginView extends JPanel {
    private final JTextField usernameField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JButton loginButton = new JButton("Log In");
    private final JButton cancelButton = new JButton("Cancel");
    private final PropertyChangeListener listener;

    private LoginOutputData loginResult;

    public LoginView(LoginController controller,
                     LoginViewModel viewModel,
                     Runnable onClose) {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addField(form, gbc, 0, "Username", usernameField);
        addField(form, gbc, 1, "Password", passwordField);
        add(form, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.TRAILING));
        actions.add(cancelButton);
        actions.add(loginButton);
        add(actions, BorderLayout.SOUTH);

        this.listener = evt -> {
            if (LoginViewModel.LOGIN_RESULT_PROPERTY.equals(evt.getPropertyName())) {
                LoginOutputData user = viewModel.getLoggedInUser();
                String msg = viewModel.getMessage();
                if (user != null) {
                    this.loginResult = user;
                    JOptionPane.showMessageDialog(this, msg, "Login Successful", JOptionPane.INFORMATION_MESSAGE);
                    if (onClose != null) {
                        onClose.run();
                    }
                } else if (msg != null) {
                    JOptionPane.showMessageDialog(this, msg, "Login Failed", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        viewModel.addListener(this.listener);

        loginButton.addActionListener(evt -> {
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());
            controller.login(username, password);
        });

        cancelButton.addActionListener(evt -> {
            this.loginResult = null;
            if (onClose != null) {
                onClose.run();
            }
        });
    }

    public static Optional<LoginOutputData> open(Component parent,
                                                 LoginController controller,
                                                 LoginViewModel viewModel) {
        Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        JDialog dialog = new JDialog(owner, "Log In", Dialog.ModalityType.APPLICATION_MODAL);
        final LoginOutputData[] result = new LoginOutputData[1];
        final LoginView[] viewRef = new LoginView[1];
        viewRef[0] = new LoginView(controller, viewModel, () -> {
            result[0] = viewRef[0].loginResult;
            viewModel.removeListener(viewRef[0].listener);
            dialog.dispose();
        });
        dialog.setContentPane(viewRef[0]);
        dialog.getRootPane().setDefaultButton(viewRef[0].loginButton);
        dialog.pack();
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
        return Optional.ofNullable(result[0]);
    }

    private void addField(JPanel form, GridBagConstraints gbc, int row, String label, Component input) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        form.add(new JLabel(label), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        form.add(input, gbc);
    }
}