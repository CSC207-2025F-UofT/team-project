package view;

import data_access.InMemoryUserDataAccess;
import entity.Country;
import entity.StudentUserFactory;
import interface_adapter.ViewManagerModel;
import interface_adapter.sign_up.SignUpController;
import interface_adapter.sign_up.SignUpPresenter;
import interface_adapter.sign_up.SignUpViewModel;
import interface_adapter.welcome.WelcomeViewModel;
import org.junit.jupiter.api.Test;
import use_case.sign_up.SignUpInteractor;

import javax.swing.*;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Container;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.*;

/** Exercises real form actions and navigation with modal dialogs replaced in tests. */
class SignUpViewTest {
    private static final String LOGIN = "login";

    @Test
    void successfulRegistrationClearsFormAndNavigatesToLogin() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Fixture fixture = new Fixture();
            try {
                fixture.username.setText("newStudent");
                fixture.password.setText("test-password");
                fixture.country.setSelectedItem(Country.US);
                fixture.signUp.doClick();

                assertTrue(fixture.form.successful);
                assertEquals("Account created successfully.", fixture.form.message);
                assertEquals(LOGIN, fixture.navigation.getCurrentViewName());
                assertTrue(fixture.login.isVisible());
                assertEquals(Country.US, fixture.dao.findByUsername("newStudent")
                        .orElseThrow().getCountryCode());
                assertEquals("", fixture.username.getText());
                assertEquals(0, fixture.password.getPassword().length);
                assertEquals(Country.CA, fixture.country.getSelectedItem());
            } finally {
                fixture.cards.removeNotify();
            }
        });
    }

    @Test
    void invalidInputAndDeclinedCancelKeepDraftAndConfirmedCancelDiscardsIt() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Fixture fixture = new Fixture();
            try {
                fixture.username.setText("student");
                fixture.country.setSelectedItem(Country.US);
                fixture.signUp.doClick();

                assertFalse(fixture.form.successful);
                assertEquals("Password is required.", fixture.form.message);
                assertTrue(fixture.form.isVisible());
                assertEquals("student", fixture.username.getText());
                assertFalse(fixture.dao.existsByUsername("student"));

                fixture.password.setText("unfinished-password");
                fixture.form.discardConfirmed = false;
                fixture.cancel.doClick();
                assertTrue(fixture.form.isVisible());
                assertEquals("student", fixture.username.getText());

                fixture.form.discardConfirmed = true;
                fixture.cancel.doClick();
                assertEquals(WelcomeViewModel.VIEW_NAME, fixture.navigation.getCurrentViewName());
                assertTrue(fixture.welcome.isVisible());
                assertEquals("", fixture.username.getText());
                assertEquals(0, fixture.password.getPassword().length);
                assertEquals(Country.CA, fixture.country.getSelectedItem());
                assertFalse(fixture.dao.existsByUsername("student"));
            } finally {
                fixture.cards.removeNotify();
            }
        });
    }

    private static final class Fixture {
        final InMemoryUserDataAccess dao = new InMemoryUserDataAccess();
        final ViewManagerModel navigation = new ViewManagerModel();
        final CardLayout layout = new CardLayout();
        final JPanel cards = new JPanel(layout);
        final JPanel welcome = new JPanel();
        final JPanel login = new JPanel();
        final TestSignUpView form;
        final JTextField username;
        final JPasswordField password;
        final JComboBox<?> country;
        final JButton signUp;
        final JButton cancel;

        Fixture() {
            SignUpViewModel viewModel = new SignUpViewModel();
            SignUpController controller = new SignUpController(new SignUpInteractor(
                    dao, new SignUpPresenter(viewModel), new StudentUserFactory(dao.getNextUniqueId())));
            form = new TestSignUpView(controller, viewModel, navigation);
            new ViewManager(cards, layout, navigation);
            cards.add(welcome, WelcomeViewModel.VIEW_NAME);
            cards.add(form, SignUpViewModel.VIEW_NAME);
            cards.add(login, LOGIN);
            cards.addNotify();
            navigation.setState(SignUpViewModel.VIEW_NAME);
            navigation.notifyViewChanged();

            username = find(form, JTextField.class, field -> !(field instanceof JPasswordField));
            password = find(form, JPasswordField.class, field -> true);
            country = find(form, JComboBox.class, box -> true);
            signUp = find(form, JButton.class, button -> "Sign Up".equals(button.getText()));
            cancel = find(form, JButton.class, button -> "Cancel".equals(button.getText()));
        }
    }

    private static final class TestSignUpView extends SignUpView {
        boolean successful;
        String message;
        boolean discardConfirmed;

        TestSignUpView(SignUpController controller, SignUpViewModel model, ViewManagerModel navigation) {
            super(controller, model, navigation, LOGIN);
        }

        @Override
        void showResultMessage(String message, boolean successful) {
            this.message = message;
            this.successful = successful;
        }

        @Override
        boolean confirmDiscard() {
            return discardConfirmed;
        }
    }

    private static <T extends Component> T find(Container parent, Class<T> type, Predicate<T> predicate) {
        for (Component child : parent.getComponents()) {
            if (type.isInstance(child) && predicate.test(type.cast(child))) {
                return type.cast(child);
            }
            if (child instanceof Container) {
                T nested = find((Container) child, type, predicate);
                if (nested != null) {
                    return nested;
                }
            }
        }
        return null;
    }
}
