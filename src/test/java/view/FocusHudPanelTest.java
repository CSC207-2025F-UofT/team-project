package view;

import entity.FocusSession;
import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import use_case.focus.FocusSessionRepository;
import use_case.focus.FocusTimerService;
import use_case.focus.TimerState;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FocusHudPanelTest {
    @Test
    void controlsUseTimerServiceAndLayoutKeepsHudSeparate() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            FocusSessionRepository repo = new FocusSessionRepository() {
                public void saveSessions(List<FocusSession> sessions) { }
                public List<FocusSession> loadSessions() { return new ArrayList<>(); }
            };
            FocusTimerService service = new FocusTimerService(repo);
            FocusHudPanel hud = new FocusHudPanel(service, 60000);
            CompanionPanel scene = new CompanionPanel();
            scene.setFocusOverlay(hud, hud.getSessionsButton());
            scene.setSize(900, 640);
            scene.doLayout();

            assertFalse(scene.getComponent(0).getBounds().intersects(hud.getBounds()));
            assertFalse(hud.getBounds().intersects(hud.getSessionsButton().getBounds()));
            assertEquals("Sessions: 0", hud.getSessionsButton().getText());
            JButton start = button(hud, "Start");
            JButton pause = button(hud, "Pause");
            JButton resume = button(hud, "Resume");
            JButton reset = button(hud, "Reset");
            assertTrue(start.isEnabled());
            start.doClick();
            assertEquals(TimerState.RUNNING, service.getState());
            pause.doClick();
            assertEquals(TimerState.PAUSED, service.getState());
            resume.doClick();
            assertEquals(TimerState.RUNNING, service.getState());
            reset.doClick();
            assertEquals(TimerState.READY, service.getState());
            hud.stopTimer();
        });
    }

    private static JButton button(Container root, String label) {
        for (Component component : root.getComponents()) {
            if (component instanceof JButton && label.equals(((JButton) component).getText())) {
                return (JButton) component;
            }
            if (component instanceof Container) {
                JButton result = find((Container) component, label);
                if (result != null) {
                    return result;
                }
            }
        }
        throw new AssertionError("Missing button: " + label);
    }

    private static JButton find(Container root, String label) {
        for (Component component : root.getComponents()) {
            if (component instanceof JButton && label.equals(((JButton) component).getText())) {
                return (JButton) component;
            }
            if (component instanceof Container) {
                JButton result = find((Container) component, label);
                if (result != null) {
                    return result;
                }
            }
        }
        return null;
    }
}
