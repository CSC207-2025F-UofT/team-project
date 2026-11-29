package org.example.cocktailcraft.login;

import java.awt.Component;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import org.example.cocktailcraft.interface_adapter.login.LoginController;
import org.example.cocktailcraft.interface_adapter.login.LoginPresenter;
import org.example.cocktailcraft.interface_adapter.login.LoginViewModel;
import org.example.cocktailcraft.use_case.login.LoginInputData;
import org.example.cocktailcraft.use_case.login.LoginOutputData;
import org.example.cocktailcraft.view.language.I18n;
import org.example.cocktailcraft.view.language.Language;
import org.example.cocktailcraft.view.login.LoginView;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LoginViewTest {

    @Test
    void initialButtonDisabledTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            LoginView view = new LoginView(new LoginViewModel());

            assertFalse(findButton(view, "Log In").isEnabled());
        });
    }

    @Test
    void controllerEnablesButtonTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            LoginView view = new LoginView(new LoginViewModel());

            AtomicReference<LoginInputData> receivedData =
                    new AtomicReference<>();

            view.setLoginController(
                    new LoginController(receivedData::set));

            assertTrue(findButton(view, "Log In").isEnabled());
        });
    }

    @Test
    void loginPassesInputTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            LoginView view = new LoginView(new LoginViewModel());

            AtomicReference<LoginInputData> receivedData =
                    new AtomicReference<>();

            view.setLoginController(
                    new LoginController(receivedData::set));

            fillForm(view);

            findButton(view, "Log In").doClick();

            LoginInputData data = receivedData.get();

            assertNotNull(data);
            assertEquals("alice", data.getUsername());
            assertEquals("password123", data.getPassword());
        });
    }

    @Test
    void loginFailureDisplaysErrorTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            LoginViewModel viewModel = new LoginViewModel();
            LoginView view = new LoginView(viewModel);
            LoginPresenter presenter = new LoginPresenter(viewModel);

            presenter.prepareFailView(
                    "Invalid username or password.");

            assertTrue(containsLabel(
                    view, "Invalid username or password."));
        });
    }

    @Test
    void loginSuccessNavigatesTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            LoginViewModel viewModel = new LoginViewModel();
            LoginView view = new LoginView(viewModel);
            LoginPresenter presenter = new LoginPresenter(viewModel);

            AtomicInteger navigations = new AtomicInteger(0);

            view.setLoginSuccessAction(navigations::incrementAndGet);

            fillForm(view);

            presenter.prepareSuccessView(
                    new LoginOutputData("alice"));

            assertEquals(1, navigations.get());
            assertFormCleared(view);
        });
    }

    @Test
    void createAccountNavigatesTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            LoginView view = new LoginView(new LoginViewModel());

            AtomicInteger navigations = new AtomicInteger(0);

            view.setSignupAction(navigations::incrementAndGet);

            fillForm(view);

            findButton(view, "Create an account").doClick();

            assertEquals(1, navigations.get());
            assertFormCleared(view);
        });
    }

    @Test
    void passwordClearedAfterFailureTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            LoginViewModel viewModel = new LoginViewModel();
            LoginView view = new LoginView(viewModel);
            LoginPresenter presenter = new LoginPresenter(viewModel);

            view.setLoginController(new LoginController(
                    inputData -> presenter.prepareFailView(
                            "Invalid username or password.")));

            fillForm(view);

            findButton(view, "Log In").doClick();

            for (Component component : view.getComponents()) {
                if (component instanceof JPasswordField) {
                    JPasswordField field = (JPasswordField) component;
                    assertEquals(0, field.getPassword().length);
                } else if (component instanceof JTextField) {
                    JTextField field = (JTextField) component;
                    assertEquals("alice", field.getText());
                }
            }

            assertTrue(containsLabel(
                    view, "Invalid username or password."));
        });
    }

    @Test
    void translatedErrorMessageTest() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            LoginViewModel viewModel = new LoginViewModel();
            I18n i18n = new I18n(Language.ENGLISH);

            LoginView view = new LoginView(viewModel, i18n);
            LoginPresenter presenter = new LoginPresenter(viewModel);

            presenter.prepareFailView(
                    "Invalid username or password.");

            assertTrue(containsLabel(
                    view, i18n.text("message.account.credentials")));
        });
    }

    private JButton findButton(LoginView view, String text) {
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

    private boolean containsLabel(LoginView view, String text) {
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

    private void fillForm(LoginView view) {
        for (Component component : view.getComponents()) {
            if (component instanceof JPasswordField) {
                ((JPasswordField) component).setText("password123");
            } else if (component instanceof JTextField) {
                ((JTextField) component).setText("alice");
            }
        }
    }

    private void assertFormCleared(LoginView view) {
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
