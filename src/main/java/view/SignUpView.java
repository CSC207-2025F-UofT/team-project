package view;

import entity.Country;
import interface_adapter.ViewManagerModel;
import interface_adapter.sign_up.SignUpController;
import interface_adapter.sign_up.SignUpViewModel;
import interface_adapter.welcome.WelcomeViewModel;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.beans.PropertyChangeListener;
import java.util.Arrays;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/** The registration form. Submitted values are processed by the Sign Up use case. */
public class SignUpView extends JPanel {
    private final SignUpController controller;
    private final SignUpViewModel viewModel;
    private final ViewManagerModel viewManagerModel;
    private final String loginViewName;

    private final JTextField usernameField = new JTextField(24);
    private final JPasswordField passwordField = new JPasswordField(24);
    private final JComboBox<Country> countrySelector = new JComboBox<>(Country.values());
    private final JButton signUpButton = new JButton("Sign Up");
    private final JButton cancelButton = new JButton("Cancel");
    private final PropertyChangeListener resultListener = event -> {
        if (SignUpViewModel.SIGN_UP_RESULT.equals(event.getPropertyName())) {
            showSignUpResult();
        }
    };

    public SignUpView(SignUpController controller, SignUpViewModel viewModel,
                      ViewManagerModel viewManagerModel, String loginViewName) {
        super(new BorderLayout(8, 12));
        this.controller = controller;
        this.viewModel = viewModel;
        this.viewManagerModel = viewManagerModel;
        this.loginViewName = Objects.requireNonNull(loginViewName);

        setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JLabel heading = new JLabel("Create Account", SwingConstants.CENTER);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 18.0f));
        add(heading, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        countrySelector.setSelectedItem(Country.CA);
        countrySelector.setMaximumRowCount(10);
        addRow(form, 0, "Username", usernameField);
        addRow(form, 1, "Password", passwordField);
        addRow(form, 2, "Country", countrySelector);
        add(form, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.TRAILING));
        actions.add(cancelButton);
        actions.add(signUpButton);
        add(actions, BorderLayout.SOUTH);

        signUpButton.addActionListener(event -> onSignUp());
        passwordField.addActionListener(event -> onSignUp());
        cancelButton.addActionListener(event -> onCancel());
    }

    /**
     * Registers the result listener while this panel is attached to a window.
     * CardLayout may reuse the same panel across visits.
     */
    @Override
    public void addNotify() {
        super.addNotify();
        viewModel.addListener(resultListener);
    }

    @Override
    public void removeNotify() {
        viewModel.removeListener(resultListener);
        super.removeNotify();
    }

    private void addRow(JPanel form, int row, String text, JComponent field) {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridy = row;
        constraints.gridx = 0;
        constraints.anchor = GridBagConstraints.LINE_START;
        constraints.insets = new Insets(5, 6, 5, 6);

        JLabel label = new JLabel(text);
        label.setLabelFor(field);
        form.add(label, constraints);

        constraints.gridx = 1;
        constraints.weightx = 1;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        form.add(field, constraints);
    }

    /** Submits the current form values to the controller. */
    private void onSignUp() {
        char[] password = passwordField.getPassword();
        try {
            controller.signUp(usernameField.getText(), new String(password),
                    (Country) countrySelector.getSelectedItem());
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    /** Displays the published registration result and navigates after success. */
    private void showSignUpResult() {
        boolean successful = viewModel.getCreatedUser() != null;
        showResultMessage(viewModel.getMessage(), successful);
        if (successful) {
            clearForm();
            navigateTo(loginViewName);
        }
    }

    /** Displays the result using the appropriate dialog type. */
    void showResultMessage(String message, boolean successful) {
        JOptionPane.showMessageDialog(this, message,
                successful ? "Sign Up" : "Sign Up Failed",
                successful ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
    }

    /** Confirms cancellation before discarding the form and returning to Welcome. */
    private void onCancel() {
        if (confirmDiscard()) {
            clearForm();
            navigateTo(WelcomeViewModel.VIEW_NAME);
        }
    }

    boolean confirmDiscard() {
        return JOptionPane.showConfirmDialog(this,
                "Discard your registration information?", "Cancel Sign Up",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    private void clearForm() {
        usernameField.setText("");
        passwordField.setText("");
        countrySelector.setSelectedItem(Country.CA);
    }

    private void navigateTo(String viewName) {
        viewManagerModel.setState(viewName);
        viewManagerModel.notifyViewChanged();
    }
}
