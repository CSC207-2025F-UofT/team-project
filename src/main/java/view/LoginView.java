package view;

import interface_adapter.create_shared_document.CreateSharedDocumentController;
import interface_adapter.join_shared_document.JoinSharedDocumentController;
import interface_adapter.login.LoginController;
import interface_adapter.login.LoginState;
import interface_adapter.login.LoginViewModel;
import interface_adapter.login.LoginViewModelListener;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;

/**
 * The View for when the user is logging into the program.
 */
public class LoginView extends JPanel implements LoginViewModelListener {

    private final LoginViewModel loginViewModel;

    private final JTextField usernameInputField = new JTextField(15);
    private final JLabel loginErrorField = new JLabel();

    private final JPasswordField passwordInputField = new JPasswordField(15);

    private final JButton logIn;
    private final JButton toSignup;
    private LoginController loginController = null;

    private final JButton createShared;
    private final JButton joinShared;
    private CreateSharedDocumentController createSharedDocumentController = null;
    private JoinSharedDocumentController joinSharedDocumentController = null;

    public LoginView(LoginViewModel loginViewModel) {

        this.loginViewModel = loginViewModel;
        this.loginViewModel.addListener(this);

        final JLabel title = new JLabel(LoginViewModel.TITLE_LABEL);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        final LabelTextPanel usernameInfo = new LabelTextPanel(
                new JLabel(LoginViewModel.USERNAME_LABEL), usernameInputField);
        final LabelTextPanel passwordInfo = new LabelTextPanel(
                new JLabel(LoginViewModel.PASSWORD_LABEL), passwordInputField);

        final JPanel buttons = new JPanel();
        toSignup = new JButton(LoginViewModel.TO_SIGNUP_BUTTON_LABEL);
        buttons.add(toSignup);
        logIn = new JButton(LoginViewModel.LOGIN_BUTTON_LABEL);
        buttons.add(logIn);
        createShared = new JButton(LoginViewModel.CREATE_SHARED_BUTTON_LABEL);
        buttons.add(createShared);
        joinShared = new JButton(LoginViewModel.JOIN_SHARED_BUTTON_LABEL);
        buttons.add(joinShared);

        logIn.addActionListener(evt -> {
            final LoginState currentState = loginViewModel.getState();

            loginController.execute(
                    currentState.getUsername(),
                    currentState.getPassword()
            );
        });

        toSignup.addActionListener(evt -> loginController.switchToSignupView());

        createShared.addActionListener(evt -> {
            final String[] document = askForDocument(LoginViewModel.CREATE_SHARED_BUTTON_LABEL);
            if (document != null) {
                final LoginState currentState = loginViewModel.getState();
                createSharedDocumentController.execute(currentState.getUsername(),
                        currentState.getPassword(), document[0], document[1]);
            }
        });

        joinShared.addActionListener(evt -> {
            final String[] document = askForDocument(LoginViewModel.JOIN_SHARED_BUTTON_LABEL);
            if (document != null) {
                final LoginState currentState = loginViewModel.getState();
                joinSharedDocumentController.execute(currentState.getUsername(),
                        currentState.getPassword(), document[0], document[1]);
            }
        });

        usernameInputField.getDocument().addDocumentListener(new DocumentListener() {

            private void documentListenerHelper() {
                final LoginState currentState = loginViewModel.getState();
                currentState.setUsername(usernameInputField.getText());
                loginViewModel.setState(currentState);
            }

            @Override
            public void insertUpdate(DocumentEvent e) {
                documentListenerHelper();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                documentListenerHelper();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                documentListenerHelper();
            }
        });

        passwordInputField.getDocument().addDocumentListener(new DocumentListener() {

            private void documentListenerHelper() {
                final LoginState currentState = loginViewModel.getState();
                currentState.setPassword(new String(passwordInputField.getPassword()));
                loginViewModel.setState(currentState);
            }

            @Override
            public void insertUpdate(DocumentEvent e) {
                documentListenerHelper();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                documentListenerHelper();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                documentListenerHelper();
            }
        });

        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        buttons.setMaximumSize(new Dimension(Integer.MAX_VALUE, buttons.getPreferredSize().height));

        // The glue above and below keeps the form together in the middle of the window.
        this.add(Box.createVerticalGlue());
        this.add(title);
        this.add(usernameInfo);
        this.add(loginErrorField);
        this.add(passwordInfo);
        this.add(buttons);
        this.add(Box.createVerticalGlue());
    }

    @Override
    public void stateChanged() {
        setFields(loginViewModel.getState());
        loginErrorField.setText(loginViewModel.getState().getLoginError());
    }

    private void setFields(LoginState state) {
        usernameInputField.setText(state.getUsername());
        passwordInputField.setText(state.getPassword());
    }

    public void setLoginController(LoginController loginController) {
        this.loginController = loginController;
    }

    public void setCreateSharedDocumentController(CreateSharedDocumentController controller) {
        this.createSharedDocumentController = controller;
    }

    public void setJoinSharedDocumentController(JoinSharedDocumentController controller) {
        this.joinSharedDocumentController = controller;
    }

    /**
     * Pops up a dialog asking for a document name and password.
     * @return the name and password, or null if the user cancelled
     */
    private String[] askForDocument(String title) {
        final JTextField nameField = new JTextField(15);
        final JPasswordField documentPasswordField = new JPasswordField(15);

        final JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.add(new LabelTextPanel(new JLabel(LoginViewModel.DOCUMENT_NAME_LABEL), nameField));
        panel.add(new LabelTextPanel(new JLabel(LoginViewModel.DOCUMENT_PASSWORD_LABEL),
                documentPasswordField));

        final int choice = JOptionPane.showConfirmDialog(this, panel, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) {
            return null;
        }
        return new String[] {nameField.getText(), new String(documentPasswordField.getPassword())};
    }
}
