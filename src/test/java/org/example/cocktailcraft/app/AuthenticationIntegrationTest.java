package org.example.cocktailcraft.app;

import javax.swing.JList;
import org.example.cocktailcraft.view.favourite.FavouriteView;
import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.JPasswordField;
import javax.swing.SwingUtilities;

import org.example.cocktailcraft.view.browse.MainPageView;
import org.example.cocktailcraft.view.login.LoginView;
import org.example.cocktailcraft.view.signup.SignupView;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.nio.file.Path;
import java.nio.file.Files;

import javax.swing.JTable;
import javax.swing.JTextArea;

import com.google.gson.Gson;

import org.example.cocktailcraft.data_access.FileCustomRecipeDataAccessObject;
import org.example.cocktailcraft.entity.CustomRecipe;
import org.example.cocktailcraft.view.customize.CustomizeView;
import org.example.cocktailcraft.view.language.I18n;
import org.example.cocktailcraft.view.language.Language;
import org.junit.jupiter.api.io.TempDir;

class AuthenticationIntegrationTest {
    @TempDir
    Path tempDir;

    @Test
    void applicationStartsOnLoginPage() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(),
                "Requires a graphical environment");

        SwingUtilities.invokeAndWait(() -> {
            JFrame frame = createApplication();

            try {
                LoginView login = find(
                        frame.getContentPane(), LoginView.class, null);
                SignupView signup = find(
                        frame.getContentPane(), SignupView.class, null);
                MainPageView home = find(
                        frame.getContentPane(), MainPageView.class, null);

                assertTrue(login.isVisible());
                assertFalse(signup.isVisible());
                assertFalse(home.isVisible());
            } finally {
                frame.dispose();
            }
        });
    }

    @Test
    void signupNavigationAndSuccessfulRegistration() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(),
                "Requires a graphical environment");

        SwingUtilities.invokeAndWait(() -> {
            JFrame frame = createApplication();

            try {
                LoginView login = find(
                        frame.getContentPane(), LoginView.class, null);
                SignupView signup = find(
                        frame.getContentPane(), SignupView.class, null);

                find(login, JButton.class, "Create an account").doClick(0);

                assertTrue(signup.isVisible());
                assertFalse(login.isVisible());

                find(signup, JButton.class, "Back to Login").doClick(0);

                assertTrue(login.isVisible());
                assertFalse(signup.isVisible());

                registerUser(login, signup);

                assertTrue(login.isVisible());
                assertFalse(signup.isVisible());
            } finally {
                frame.dispose();
            }
        });
    }

    @Test
    void successfulLoginOpensHome() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(),
                "Requires a graphical environment");

        SwingUtilities.invokeAndWait(() -> {
            JFrame frame = createApplication();

            try {
                LoginView login = find(
                        frame.getContentPane(), LoginView.class, null);
                SignupView signup = find(
                        frame.getContentPane(), SignupView.class, null);
                MainPageView home = find(
                        frame.getContentPane(), MainPageView.class, null);

                registerUser(login, signup);

                find(login, JTextField.class, null).setText("Alice");

                find(login, JPasswordField.class, null)
                        .setText("wrong-password");

                find(login, JButton.class, "Log In").doClick(0);

                assertTrue(login.isVisible());
                assertFalse(home.isVisible());

                assertNotNull(find(login, JLabel.class,
                        "Invalid username or password."));

                find(login, JPasswordField.class, null)
                        .setText("test-password");

                find(login, JButton.class, "Log In").doClick(0);

                assertTrue(home.isVisible());
                assertFalse(login.isVisible());
                assertFalse(signup.isVisible());
            } finally {
                frame.dispose();
            }
        });
    }

    @Test
    void favouriteUsesAuthenticatedUser() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(),
                "Requires a graphical environment");

        SwingUtilities.invokeAndWait(() -> {
            JFrame frame = createApplication();

            try {
                LoginView login = find(
                        frame.getContentPane(), LoginView.class, null);

                SignupView signup = find(
                        frame.getContentPane(), SignupView.class, null);

                MainPageView home = find(
                        frame.getContentPane(), MainPageView.class, null);

                registerUser(login, signup);

                find(login, JTextField.class, null)
                        .setText("Alice");

                find(login, JPasswordField.class, null)
                        .setText("test-password");

                find(login, JButton.class, "Log In").doClick(0);

                assertTrue(home.isVisible());

                FavouriteView favourite = find(
                        home, FavouriteView.class, null);

                JButton favouriteButton = find(
                        favourite, JButton.class, null);

                assertFalse(favouriteButton.isEnabled());

                JList<?> cocktailList = find(
                        home, JList.class, null);

                assertTrue(cocktailList.getModel().getSize() >= 2);

                cocktailList.setSelectedIndex(0);

                assertTrue(favouriteButton.isEnabled());
                assertEquals("♡", favouriteButton.getText());

                favouriteButton.doClick(0);

                assertEquals("♥", favouriteButton.getText());

                cocktailList.setSelectedIndex(1);

                assertEquals("♡", favouriteButton.getText());

                cocktailList.setSelectedIndex(0);

                assertEquals("♥", favouriteButton.getText());

                favouriteButton.doClick(0);

                assertEquals("♡", favouriteButton.getText());

            } finally {
                frame.dispose();
            }
        });
    }


    @Test
    void customizeUsesAuthenticatedUser() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(),
                "Requires a graphical environment");

        final Path recipeFile = tempDir.resolve("custom-recipes.json");

        SwingUtilities.invokeAndWait(() -> {
            JFrame frame = new AppBuilder()
                    .addSearchView()
                    .addSearchUseCase()
                    .addClickUseCase()
                    .addFavouriteUseCase()
                    .addSignupUseCase()
                    .addLoginUseCase()
                    .addCustomizeUseCase(
                            new FileCustomRecipeDataAccessObject(recipeFile))
                    .addMainPageView()
                    .build();

            try {
                LoginView login = find(
                        frame.getContentPane(), LoginView.class, null);

                SignupView signup = find(
                        frame.getContentPane(), SignupView.class, null);

                MainPageView home = find(
                        frame.getContentPane(), MainPageView.class, null);

                CustomizeView customize = find(
                        frame.getContentPane(), CustomizeView.class, null);

                registerUser(login, signup);

                find(login, JTextField.class, null)
                        .setText("Alice");

                find(login, JPasswordField.class, null)
                        .setText("test-password");

                find(login, JButton.class, "Log In").doClick(0);

                assertTrue(home.isVisible());

                find(home, JList.class, null).setSelectedIndex(0);

                find(home, JButton.class, "Customize").doClick(0);

                assertTrue(customize.isVisible());

                find(customize, JTextField.class, null)
                        .setText("Integration Test Recipe");

                JTable table = find(customize, JTable.class, null);

                assertTrue(table.getRowCount() > 0);

                find(customize, JTextArea.class, null)
                        .setText("Test instructions.");

                find(customize, JButton.class, "Save").doClick(0);

                I18n i18n = new I18n(Language.ENGLISH);

                assertNotNull(findOrNull(
                        customize, JLabel.class, i18n.text("recipe.saved")));

            } finally {
                frame.dispose();
            }
        });

        assertTrue(Files.exists(recipeFile));

        CustomRecipe[] recipes = new Gson().fromJson(
                Files.readString(recipeFile),
                CustomRecipe[].class);

        assertNotNull(recipes);
        assertEquals(1, recipes.length);

        CustomRecipe savedRecipe = recipes[0];

        assertEquals("Integration Test Recipe", savedRecipe.getName());
        assertNotNull(savedRecipe.getOwnerId());
        assertFalse(savedRecipe.getOwnerId().isBlank());
    }


    private static JFrame createApplication() {
        return new AppBuilder()
                .addSearchView()
                .addSearchUseCase()
                .addClickUseCase()
                .addFavouriteUseCase()
                .addSignupUseCase()
                .addLoginUseCase()
                .addCustomizeUseCase()
                .addMainPageView()
                .build();
    }

    private static void registerUser(
            LoginView login, SignupView signup) {

        find(login, JButton.class, "Create an account").doClick(0);

        find(signup, JTextField.class, null).setText("Alice");

        List<JPasswordField> passwordFields = new ArrayList<>();

        collectComponents(
                signup, JPasswordField.class, passwordFields);

        assertEquals(2, passwordFields.size());

        passwordFields.get(0).setText("test-password");
        passwordFields.get(1).setText("test-password");

        find(signup, JButton.class, "Sign Up").doClick(0);

        assertTrue(login.isVisible());
        assertFalse(signup.isVisible());
    }

    private static <T extends Component> T find(
            Container parent, Class<T> type, String text) {

        T result = findOrNull(parent, type, text);

        assertNotNull(result,
                "Missing " + type.getSimpleName() + " " + text);

        return result;
    }

    private static <T extends Component> T findOrNull(
            Container parent, Class<T> type, String text) {

        for (Component child : parent.getComponents()) {
            if (type.isInstance(child)
                    && (text == null
                    || child instanceof JButton
                    && text.equals(((JButton) child).getText())
                    || child instanceof JLabel
                    && text.equals(((JLabel) child).getText()))) {

                return type.cast(child);
            }

            if (child instanceof Container) {
                T result = findOrNull(
                        (Container) child, type, text);

                if (result != null) {
                    return result;
                }
            }
        }

        return null;
    }

    private static <T extends Component> void collectComponents(
            Container parent, Class<T> type, List<T> results) {

        for (Component child : parent.getComponents()) {
            if (type.isInstance(child)) {
                results.add(type.cast(child));
            }

            if (child instanceof Container) {
                collectComponents(
                        (Container) child, type, results);
            }
        }
    }
}
