package view;

import interface_adapter.signup.SignupController;
import interface_adapter.signup.SignupState;
import interface_adapter.signup.SignupViewModel;
import interface_adapter.signup.SignupViewModelListener;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.JTextComponent;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/** The View for the Signup Use Case. */
public class SignupView extends JPanel implements ActionListener, SignupViewModelListener {

  private final SignupViewModel signupViewModel;
  private final JTextField usernameInputField = new JTextField(15);
  private final JPasswordField passwordInputField = new JPasswordField(15);
  private final JPasswordField repeatPasswordInputField = new JPasswordField(15);
  private SignupController signupController = null;

  public SignupView(SignupViewModel signupViewModel) {
    this.signupViewModel = signupViewModel;
    signupViewModel.addListener(this);

    final JLabel title = new JLabel(SignupViewModel.TITLE_LABEL);
    title.setAlignmentX(Component.CENTER_ALIGNMENT);

    final LabelTextPanel usernameInfo =
        new LabelTextPanel(new JLabel(SignupViewModel.USERNAME_LABEL), usernameInputField);
    final LabelTextPanel passwordInfo =
        new LabelTextPanel(new JLabel(SignupViewModel.PASSWORD_LABEL), passwordInputField);
    final LabelTextPanel repeatPasswordInfo =
        new LabelTextPanel(
            new JLabel(SignupViewModel.REPEAT_PASSWORD_LABEL), repeatPasswordInputField);

    final JPanel buttons = new JPanel();
    final JButton toLogin = new JButton(SignupViewModel.TO_LOGIN_BUTTON_LABEL);
    buttons.add(toLogin);
    final JButton signUp = new JButton(SignupViewModel.SIGNUP_BUTTON_LABEL);
    buttons.add(signUp);

    signUp.addActionListener(
        evt -> {
          final SignupState currentState = signupViewModel.getState();
          signupController.execute(
              currentState.getUsername(),
              currentState.getPassword(),
              currentState.getRepeatPassword());
        });
    toLogin.addActionListener(evt -> signupController.switchToLoginView());

    addUsernameListener();
    addPasswordListener();
    addRepeatPasswordListener();

    this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

    this.add(title);
    this.add(usernameInfo);
    this.add(passwordInfo);
    this.add(repeatPasswordInfo);
    this.add(buttons);
  }

  private void addUsernameListener() {
    usernameInputField
        .getDocument()
        .addDocumentListener(
            new DocumentListener() {

              private void documentListenerHelper() {
                final SignupState currentState = signupViewModel.getState();
                currentState.setUsername(usernameInputField.getText());
                signupViewModel.setState(currentState);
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
  }

  private void addPasswordListener() {
    passwordInputField
        .getDocument()
        .addDocumentListener(
            new DocumentListener() {

              private void documentListenerHelper() {
                final SignupState currentState = signupViewModel.getState();
                currentState.setPassword(new String(passwordInputField.getPassword()));
                signupViewModel.setState(currentState);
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
  }

  private void addRepeatPasswordListener() {
    repeatPasswordInputField
        .getDocument()
        .addDocumentListener(
            new DocumentListener() {

              private void documentListenerHelper() {
                final SignupState currentState = signupViewModel.getState();
                currentState.setRepeatPassword(new String(repeatPasswordInputField.getPassword()));
                signupViewModel.setState(currentState);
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
  }

  @Override
  public void actionPerformed(ActionEvent evt) {
//    JOptionPane.showMessageDialog(this, "Cancel not implemented yet.");
  }

  @Override
  public void stateChanged() {
    if (signupViewModel.getState().getUsernameError() != null) {
      JOptionPane.showMessageDialog(this, signupViewModel.getState().getUsernameError());
    private static final Color TEXT_COLOR = new Color(35, 40, 45);

    private final SignupViewModel signupViewModel;
    private final JTextField usernameInputField = new JTextField(15);
    private final JPasswordField passwordInputField = new JPasswordField(15);
    private final JPasswordField repeatPasswordInputField = new JPasswordField(15);
    private SignupController signupController = null;

    public SignupView(SignupViewModel signupViewModel) {
        this.signupViewModel = signupViewModel;
        signupViewModel.addListener(this);

        final JLabel title = new JLabel(SignupViewModel.TITLE_LABEL);
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
        title.setForeground(TEXT_COLOR);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        final LabelTextPanel usernameInfo =
                new LabelTextPanel(new JLabel(SignupViewModel.USERNAME_LABEL), usernameInputField);
        final LabelTextPanel passwordInfo =
                new LabelTextPanel(new JLabel(SignupViewModel.PASSWORD_LABEL), passwordInputField);
        final LabelTextPanel repeatPasswordInfo =
                new LabelTextPanel(
                        new JLabel(SignupViewModel.REPEAT_PASSWORD_LABEL), repeatPasswordInputField);
        usernameInfo.setBackground(Color.WHITE);
        passwordInfo.setBackground(Color.WHITE);
        repeatPasswordInfo.setBackground(Color.WHITE);

        final JButton toLogin = new JButton(SignupViewModel.TO_LOGIN_BUTTON_LABEL);
        final JButton signUp = new JButton(SignupViewModel.SIGNUP_BUTTON_LABEL);
        final JPanel buttons = new JPanel();
        buttons.setBackground(Color.WHITE);
        buttons.add(toLogin);
        buttons.add(signUp);

        signUp.addActionListener(evt -> {
            final SignupState currentState = signupViewModel.getState();
            if (signupController != null) {
                signupController.execute(
                        currentState.getUsername(),
                        currentState.getPassword(),
                        currentState.getRepeatPassword());
            }
        });
        toLogin.addActionListener(evt -> {
            if (signupController != null) {
                signupController.switchToLoginView();
            }
        });

        onChange(usernameInputField, () -> {
            final SignupState currentState = signupViewModel.getState();
            currentState.setUsername(usernameInputField.getText());
            signupViewModel.setState(currentState);
        });
        onChange(passwordInputField, () -> {
            final SignupState currentState = signupViewModel.getState();
            currentState.setPassword(new String(passwordInputField.getPassword()));
            signupViewModel.setState(currentState);
        });
        onChange(repeatPasswordInputField, () -> {
            final SignupState currentState = signupViewModel.getState();
            currentState.setRepeatPassword(new String(repeatPasswordInputField.getPassword()));
            signupViewModel.setState(currentState);
        });

        final JPanel column = new JPanel();
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        column.setBackground(Color.WHITE);
        column.add(title);
        column.add(Box.createVerticalStrut(14));
        column.add(usernameInfo);
        column.add(passwordInfo);
        column.add(repeatPasswordInfo);
        column.add(buttons);

        setLayout(new GridBagLayout());
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        add(column);
    }

    /** Runs the action whenever the text of the field changes. */
    private static void onChange(JTextComponent field, Runnable action) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                action.run();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                action.run();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                action.run();
            }
        });
    }

    @Override
    public void actionPerformed(ActionEvent evt) {
        JOptionPane.showMessageDialog(this, "Action Performed");
    }
    @Override
    public void stateChanged() {
        if (signupViewModel.getState().getUsernameError() != null) {
            JOptionPane.showMessageDialog(this, signupViewModel.getState().getUsernameError());
        }
    }

    public void setSignupController(SignupController controller) {
        this.signupController = controller;
    }
}
