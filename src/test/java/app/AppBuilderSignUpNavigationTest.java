package app;

import org.junit.jupiter.api.Test;
import view.SignUpView;
import view.WelcomeView;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

/** Exercises the real AppBuilder card registration without opening a frame. */
class AppBuilderSignUpNavigationTest {

    @Test
    void welcomeOpensSignUpAndLoginCards() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            JPanel cards = new AppBuilder().buildContent();
            Component welcome = visibleCard(cards);
            assertInstanceOf(WelcomeView.class, welcome);

            findButton((Container) welcome, "Login").doClick();
            Component loginCard = visibleCard(cards);
            assertNotSame(welcome, loginCard);
            assertFalse(loginCard instanceof SignUpView);
            findButton((Container) loginCard, "Back to Welcome").doClick();
            assertSame(welcome, visibleCard(cards));

            findButton((Container) welcome, "Sign Up").doClick();
            assertInstanceOf(SignUpView.class, visibleCard(cards));
        });
    }

    private static Component visibleCard(JPanel cards) {
        return Arrays.stream(cards.getComponents())
                .filter(Component::isVisible)
                .findFirst().orElseThrow();
    }

    private static JButton findButton(Container parent, String text) {
        JButton button = searchButton(parent, text);
        assertNotNull(button, "Expected button: " + text);
        return button;
    }

    private static JButton searchButton(Container parent, String text) {
        for (Component child : parent.getComponents()) {
            if (child instanceof JButton && text.equals(((JButton) child).getText())) {
                return (JButton) child;
            }
            if (child instanceof Container) {
                JButton nested = searchButton((Container) child, text);
                if (nested != null) {
                    return nested;
                }
            }
        }
        return null;
    }
}
