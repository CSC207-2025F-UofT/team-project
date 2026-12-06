package app;

import data_access.FileCommentDataAccessObject;
import data_access.FileUserDataAccessObject;
import data_access.Pbkdf2PasswordService;
import entity.CommentVisibility;
import entity.User;
import interface_adapter.search_paper.SearchPaperState.PaperEntry;
import interface_adapter.search_paper.SearchPaperViewModel;
import java.awt.AWTEvent;
import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.awt.HeadlessException;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.AWTEventListener;
import java.awt.event.ContainerEvent;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BooleanSupplier;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import view.CommentsView;
import view.SearchPaperView;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Exercises the real buttons, presenters, storage, and password service together.
 */
class AccountFlowTest {
    @TempDir
    Path directory;
    private JPanel root;

    @Test
    void searchCommentsFollowTheRealLoginAndSurviveAnAccountSwitch() throws Exception {
        String password = "test-password";
        String hash = new Pbkdf2PasswordService().hash(password);
        FileUserDataAccessObject users = new FileUserDataAccessObject(directory.resolve("accounts.properties"));
        for (String username : List.of("Alice", "Bob")) {
            users.save(new User(username, hash));
        }
        String link = "https://example.org/one-paper";
        onUi(() -> {
            root = TeamIntegrationMain.createWorkspace(directory).buildPanel();
            assertNull(find(root, "search.comments"));
        });

        loginToWorkspace("Alice", password);
        AtomicReference<JButton> firstButton = new AtomicReference<>();
        onUi(() -> {
            JButton button = selectSearchResult(link);
            firstButton.set(button);
            CommentsView comments = openComments(button);
            assertEquals("Test publication", ((JTextArea) find(comments, "comments.paper")).getText());
            ((JTextArea) find(comments, "comments.text")).setText("Alice's private note");
            ((JButton) find(comments, "comments.add")).doClick(0);
            ((JComboBox<?>) find(comments, "comments.visibility")).setSelectedItem(CommentVisibility.SHARED);
            ((JTextArea) find(comments, "comments.text")).setText("A shared observation");
            ((JButton) find(comments, "comments.add")).doClick(0);
        });
        click("session.logout");
        onUi(() -> assertNull(openComments(firstButton.get())));

        loginToWorkspace("Bob", password);
        onUi(() -> {
            assertNull(openComments(firstButton.get()));
            CommentsView comments = openComments(selectSearchResult(link));
            JList<?> list = (JList<?>) find(comments, "comments.list");
            assertEquals(0, list.getModel().getSize());
            ((JComboBox<?>) find(comments, "comments.visibility")).setSelectedItem(CommentVisibility.SHARED);
            assertEquals(1, list.getModel().getSize());
            list.setSelectedIndex(0);
            assertEquals("A shared observation", ((JTextArea) find(comments, "comments.text")).getText());
            assertFalse(find(comments, "comments.edit").isEnabled());
            assertFalse(find(comments, "comments.delete").isEnabled());
        });
        FileCommentDataAccessObject saved = new FileCommentDataAccessObject(directory.resolve("comments.json"));
        assertEquals(2, saved.findByPaper(link).size());
        assertTrue(saved.findByPaper(link).stream().allMatch(comment -> "Alice".equals(comment.getAuthor())));
    }

    private void loginToWorkspace(String username, String password) throws Exception {
        fill("login.username", username);
        fill("login.password", password);
        click("login.submit");
        await(() -> find("screen.session").isVisible());
    }

    private JButton selectSearchResult(String link) {
        SearchPaperView search = SwingTestComponents.find(root, SearchPaperView.class, view -> true);
        JButton button = (JButton) find("search.comments");
        assertTrue(button.isVisible());
        assertFalse(button.isEnabled());
        // Publish a deterministic result through the installed model, without making an external search.
        try {
            Field field = SearchPaperView.class.getDeclaredField("viewModel");
            field.setAccessible(true);
            SearchPaperViewModel model = (SearchPaperViewModel) field.get(search);
            model.getState().setResults(List.of(new PaperEntry("", "Test publication", "", "",
                    List.of(), link, "Test source")));
            model.firePropertyChanged();
        } catch (ReflectiveOperationException error) {
            throw new AssertionError(error);
        }
        assertTrue(button.isEnabled());
        return button;
    }

    // Capture the actual option pane's content. Swing builds it before creating its native window,
    // so the same test can exercise the real comment controls on a desktop and in headless CI.
    private static CommentsView openComments(JButton button) {
        AtomicReference<CommentsView> shown = new AtomicReference<>();
        AWTEventListener observer = event -> {
            ContainerEvent added = (ContainerEvent) event;
            if (added.getID() == ContainerEvent.COMPONENT_ADDED && added.getChild() instanceof CommentsView) {
                CommentsView panel = (CommentsView) added.getChild();
                shown.set(panel);
                SwingUtilities.invokeLater(() -> {
                    Window window = SwingUtilities.getWindowAncestor(panel);
                    if (window instanceof JDialog) {
                        window.dispose();
                    }
                });
            }
        };
        Toolkit toolkit = Toolkit.getDefaultToolkit();
        toolkit.addAWTEventListener(observer, AWTEvent.CONTAINER_EVENT_MASK);
        try {
            button.doClick(0);
        } catch (HeadlessException noWindow) {
            assertTrue(GraphicsEnvironment.isHeadless());
        } finally {
            toolkit.removeAWTEventListener(observer);
        }
        return shown.get();
    }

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
        if (name.equals(component.getName())) {
            return component;
        }
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                Component result = find(child, name);
                if (result != null) {
                    return result;
                }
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
            if (result.get()) {
                return;
            }
            Thread.sleep(20);
        }
        fail("The screen did not reach the expected state.");
    }

    private void onUi(Runnable action) throws Exception {
        SwingUtilities.invokeAndWait(action);
    }

}
