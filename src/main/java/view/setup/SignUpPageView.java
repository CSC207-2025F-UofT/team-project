package view.setup;

import interface_adapter.sign_up.SignUpController;
import interface_adapter.sign_up.SignUpViewModel;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import view.homepage.HomePageStyle;

/** The "Create new Account" page: a card with a username box, a password box and a button. */
public class SignUpPageView extends JPanel implements PropertyChangeListener {
    private static final int CARD_X = 45;
    private static final int CARD_Y = 260;
    private static final int CARD_WIDTH = HomePageStyle.WIDTH - 2 * CARD_X;
    private static final int CARD_HEIGHT = 300;
    private static final int FIELD_X = 25;
    private static final int FIELD_WIDTH = CARD_WIDTH - 2 * FIELD_X;

    private final SignUpViewModel viewModel;
    private final SignUpController controller;
    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JLabel messageLabel = SetUpStyle.messageLabel();
    private Runnable onGoToLogIn = () -> { };

    public SignUpPageView(SignUpViewModel viewModel, SignUpController controller) {
        super(null);
        this.viewModel = viewModel;
        this.controller = controller;
        viewModel.addPropertyChangeListener(this);

        JLabel title = HomePageStyle.label("Create new", HomePageStyle.UI_FONT.deriveFont(Font.BOLD, 28f));
        title.setBounds(0, 170, HomePageStyle.WIDTH, 36);
        add(title);
        JLabel titleSecondLine = HomePageStyle.label("Account", HomePageStyle.UI_FONT.deriveFont(Font.BOLD, 28f));
        titleSecondLine.setBounds(0, 204, HomePageStyle.WIDTH, 36);
        add(titleSecondLine);

        JPanel card = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics graphics) {
                HomePageStyle.paintRounded(graphics, SetUpStyle.CARD, getWidth(), getHeight(), 28);
            }
        };
        card.setOpaque(false);
        card.setBounds(CARD_X, CARD_Y, CARD_WIDTH, CARD_HEIGHT);
        add(card);

        JLabel usernameCaption = SetUpStyle.caption("username");
        usernameCaption.setBounds(FIELD_X + 4, 28, FIELD_WIDTH, 18);
        card.add(usernameCaption);
        card.add(roundedField(usernameField, 48));

        JLabel passwordCaption = SetUpStyle.caption("password");
        passwordCaption.setBounds(FIELD_X + 4, 108, FIELD_WIDTH, 18);
        card.add(passwordCaption);
        card.add(roundedField(passwordField, 128));

        messageLabel.setBounds(0, 186, CARD_WIDTH, 20);
        card.add(messageLabel);

        JButton createButton = HomePageStyle.roundedButton("Create account", SetUpStyle.LIME, this::signUp);
        createButton.setFont(HomePageStyle.UI_FONT.deriveFont(14f));
        createButton.setBounds((CARD_WIDTH - 180) / 2, 222, 180, 40);
        card.add(createButton);

        JButton logInLink = SetUpStyle.link("Already have an account? Log in", () -> onGoToLogIn.run());
        logInLink.setBounds(0, CARD_Y + CARD_HEIGHT + 14, HomePageStyle.WIDTH, 24);
        add(logInLink);

        usernameField.addActionListener(event -> signUp());
        passwordField.addActionListener(event -> signUp());
    }

    /** Sets what happens when the user clicks "Log in" (AppBuilder switches the page). */
    public void setOnGoToLogIn(Runnable onGoToLogIn) {
        this.onGoToLogIn = onGoToLogIn;
    }

    private JPanel roundedField(JTextField field, int y) {
        JPanel box = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics graphics) {
                HomePageStyle.paintRounded(graphics, SetUpStyle.FIELD_FILL, getWidth(), getHeight(), getHeight());
            }
        };
        box.setOpaque(false);
        SetUpStyle.roundedBox(field);
        box.add(field);
        box.setBounds(FIELD_X, y, FIELD_WIDTH, 40);
        return box;
    }

    private void signUp() {
        controller.execute(usernameField.getText(), new String(passwordField.getPassword()));
    }

    /** Shows the error, or clears the boxes after a successful sign up. */
    @Override
    public void propertyChange(PropertyChangeEvent event) {
        String error = viewModel.getState().getErrorMessage();
        passwordField.setText("");
        if (error == null) {
            usernameField.setText("");
            messageLabel.setText(" ");
        } else {
            messageLabel.setText(error);
        }
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        SetUpStyle.paintBackground(graphics, getWidth(), getHeight());
    }
}