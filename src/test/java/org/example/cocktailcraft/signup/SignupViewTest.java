package org.example.cocktailcraft.signup;

import java.awt.Component;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import org.example.cocktailcraft.interface_adapter.signup.SignupController;
import org.example.cocktailcraft.interface_adapter.signup.SignupPresenter;
import org.example.cocktailcraft.interface_adapter.signup.SignupViewModel;
import org.example.cocktailcraft.use_case.signup.SignupInputData;
import org.example.cocktailcraft.use_case.signup.SignupOutputData;
import org.example.cocktailcraft.view.signup.SignupView;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class SignupViewTest {

    @Test
    void initialButtonDisabledTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            SignupView view = new SignupView(new SignupViewModel());

            JButton signupButton = findButton(view, "Sign Up");

            assertFalse(signupButton.isEnabled());
        });
    }

    @Test
    void controllerEnablesButtonTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            SignupView view = new SignupView(new SignupViewModel());

            AtomicReference<SignupInputData> receivedData =
                    new AtomicReference<>();

            view.setSignupController(
                    new SignupController(receivedData::set));

            assertTrue(findButton(view, "Sign Up").isEnabled());
        });
    }

    @Test
    void signupPassesInputTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            SignupView view = new SignupView(new SignupViewModel());

            AtomicReference<SignupInputData> receivedData =
                    new AtomicReference<>();

            view.setSignupController(
                    new SignupController(receivedData::set));

            fillForm(view);

            findButton(view, "Sign Up").doClick();

            SignupInputData data = receivedData.get();

            assertNotNull(data);
            assertEquals("alice", data.getUsername());
            assertEquals("password123", data.getPassword());
            assertEquals("password123", data.getConfirmation());
        });
    }

    @Test
    void signupFailureDisplaysErrorTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            SignupViewModel viewModel = new SignupViewModel();
            SignupView view = new SignupView(viewModel);
            SignupPresenter presenter = new SignupPresenter(viewModel);

            presenter.prepareFailView("Passwords do not match.");

            assertTrue(containsLabel(view, "Passwords do not match."));
        });
    }

    @Test
    void signupSuccessNavigatesTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            SignupViewModel viewModel = new SignupViewModel();
            SignupView view = new SignupView(viewModel);
            SignupPresenter presenter = new SignupPresenter(viewModel);

            AtomicInteger navigations = new AtomicInteger(0);

            view.setSignupSuccessAction(navigations::incrementAndGet);

            fillForm(view);

            presenter.prepareSuccessView(
                    new SignupOutputData("alice"));

            assertEquals(1, navigations.get());
            assertFormCleared(view);
        });
    }

    @Test
    void backToLoginTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            SignupView view = new SignupView(new SignupViewModel());

            AtomicInteger navigations = new AtomicInteger(0);

            view.setLoginAction(navigations::incrementAndGet);

            fillForm(view);

            findButton(view, "Back to Login").doClick();

            assertEquals(1, navigations.get());
            assertFormCleared(view);
        });
    }

    private JButton findButton(SignupView view, String text) {
        for (Component component : view.getComponents()) {
            if (component instanceof JButton) {
                JButton button = (JButton) component;

                if (text.equals(button.getText())) {
                    return button;
                }
            }
        }

        throw new AssertionError("Button not found: " + text);
    }

    private boolean containsLabel(SignupView view, String text) {
        for (Component component : view.getComponents()) {
            if (component instanceof JLabel) {
                JLabel label = (JLabel) component;

                if (text.equals(label.getText())) {
                    return true;
                }
            }
        }

        return false;
    }

    private void fillForm(SignupView view) {
        for (Component component : view.getComponents()) {
            if (component instanceof JPasswordField) {
                ((JPasswordField) component).setText("password123");
            } else if (component instanceof JTextField) {
                ((JTextField) component).setText("alice");
            }
        }
    }

    private void assertFormCleared(SignupView view) {
        for (Component component : view.getComponents()) {
            if (component instanceof JPasswordField) {
                JPasswordField field = (JPasswordField) component;
                assertEquals(0, field.getPassword().length);
            } else if (component instanceof JTextField) {
                JTextField field = (JTextField) component;
                assertEquals("", field.getText());
            }
        }
    }
}
