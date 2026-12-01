package app;

import data_access.FileUserDataAccessObject;
import data_access.Pbkdf2PasswordService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import javax.swing.*;
import java.awt.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;
import static org.junit.jupiter.api.Assertions.*;

/** Exercises the real buttons, presenters, storage, and password service together. */
class AccountFlowTest {
    @TempDir Path directory;
    private JPanel root;

    @Test
    void signupLoginLogoutAndRestartWorkThroughTheActualScreens() throws Exception {
        Path file = directory.resolve("accounts.properties");
        FileUserDataAccessObject users = new FileUserDataAccessObject(file);
        onUi(() -> root = new AccountAppBuilder(users, new Pbkdf2PasswordService()).buildPanel());
        assertScreen("screen.login");
        click("login.signup");
        assertScreen("screen.signup");
        fill("signup.username", "William");
        fill("signup.password", "example-password");
        fill("signup.repeat", "example-password");
        click("signup.submit");
        await(() -> find("screen.login").isVisible());
        onUi(() -> {
            assertEquals("William", ((JTextField) find("login.username")).getText());
            assertEquals("", ((JTextField) find("signup.password")).getText());
            assertEquals("", ((JTextField) find("signup.repeat")).getText());
        });
        assertNull(users.getCurrentUsername());
        assertFalse(Files.readString(file).contains("example-password"));

        fill("login.password", "wrong-password");
        click("login.submit");
        await(() -> ((JButton) find("login.submit")).isEnabled()
                && ((JTextField) find("login.password")).getText().isEmpty());
        assertNull(users.getCurrentUsername());
        assertScreen("screen.login");
        onUi(() -> assertTrue(errorIn(find("screen.login")).contains("incorrect")));

        fill("login.password", "example-password");
        click("login.submit");
        await(() -> find("screen.session").isVisible());
        assertEquals("William", users.getCurrentUsername());
        onUi(() -> {
            assertEquals("", ((JTextField) find("login.password")).getText());
            assertEquals("Signed in as William", ((JLabel) find("session.username")).getText());
        });
        click("session.logout");
        assertScreen("screen.login");
        assertNull(users.getCurrentUsername());
        onUi(() -> {
            assertEquals("William", ((JTextField) find("login.username")).getText());
            assertEquals("", ((JTextField) find("login.password")).getText());
            assertFalse(((JLabel) find("session.username")).getText().contains("William"));
        });

        FileUserDataAccessObject restarted = new FileUserDataAccessObject(file);
        onUi(() -> root = new AccountAppBuilder(restarted, new Pbkdf2PasswordService()).buildPanel());
        fill("login.username", "William");
        fill("login.password", "example-password");
        click("login.submit");
        await(() -> find("screen.session").isVisible());
        assertEquals("William", restarted.getCurrentUsername());
        click("session.logout");
        assertNull(restarted.getCurrentUsername());
    }

    @Test
    void signupErrorsKeepTheFormOpenAndClearPasswords() throws Exception {
        onUi(() -> root = new AccountAppBuilder(
                new FileUserDataAccessObject(directory.resolve("accounts.properties")),
                new Pbkdf2PasswordService()).buildPanel());
        click("login.signup");
        fill("signup.username", "William");
        fill("signup.password", "example-password");
        fill("signup.repeat", "different-password");
        click("signup.submit");
        await(() -> ((JButton) find("signup.submit")).isEnabled()
                && ((JTextField) find("signup.password")).getText().isEmpty());
        assertScreen("screen.signup");
        onUi(() -> assertTrue(errorIn(find("screen.signup")).contains("do not match")));
        click("signup.login");
        assertScreen("screen.login");
    }

    @Test
    void loginAndSignupLockTheirFieldsUntilValidationFinishes() throws Exception {
        onUi(() -> root = new AccountAppBuilder(
                new FileUserDataAccessObject(directory.resolve("accounts.properties")),
                new Pbkdf2PasswordService()).buildPanel());

        submitEmptyForm("login.submit", "login.username", "login.password", "login.signup");
        click("login.signup");
        submitEmptyForm("signup.submit", "signup.username", "signup.password", "signup.repeat", "signup.login");
    }

    private void submitEmptyForm(String submit, String... controls) throws Exception {
        onUi(() -> {
            ((JButton) find(submit)).doClick(0);
            // The worker's completion callback can only run after this Swing event returns.
            for (String name : controls) {
                assertFalse(find(name).isEnabled(), name);
            }
        });
        await(() -> find(submit).isEnabled());
        onUi(() -> {
            for (String name : controls) {
                assertTrue(find(name).isEnabled(), name);
            }
        });
    }

    private void fill(String name, String value) throws Exception {
        onUi(() -> ((JTextField) find(name)).setText(value));
    }

    private void click(String name) throws Exception {
        await(() -> ((JButton) find(name)).isEnabled());
        onUi(() -> ((JButton) find(name)).doClick());
    }

    private void assertScreen(String name) throws Exception {
        onUi(() -> assertTrue(find(name).isVisible()));
    }

    private Component find(String name) {
        Component component = find(root, name);
        assertNotNull(component, "Missing component: " + name);
        return component;
    }

    private Component find(Component component, String name) {
        if (name.equals(component.getName())) { return component; }
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                Component result = find(child, name);
                if (result != null) { return result; }
            }
        }
        return null;
    }

    private String errorIn(Component screen) {
        return ((JLabel) find(screen, "error")).getText();
    }

    private void await(BooleanSupplier condition) throws Exception {
        long end = System.nanoTime() + 20_000_000_000L;
        while (System.nanoTime() < end) {
            AtomicReference<Boolean> result = new AtomicReference<>();
            onUi(() -> result.set(condition.getAsBoolean()));
            if (result.get()) { return; }
            Thread.sleep(20);
        }
        fail("The screen did not reach the expected state.");
    }

    private void onUi(Runnable action) throws Exception { SwingUtilities.invokeAndWait(action); }

}
