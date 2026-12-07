package app;

import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.net.URI;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;

import static org.junit.jupiter.api.Assertions.*;

/** Drives the same Swing menus and sockets used by ClientMain and ServerMain. */
class ClientMenuIntegrationTest {
    @Test void hostAndGuestStartHandOffTheTurnAndSeeWhenTheHostLeaves() throws Exception {
        var server = new ServerAppBuilder().build(0);
        server.start();
        assertTrue(server.awaitStarted(5, TimeUnit.SECONDS));
        URI address = URI.create("ws://localhost:" + server.getPort());
        var host = onEdt(() -> new ClientMenus(address, () -> { }));
        var guest = onEdt(() -> new ClientMenus(address, () -> { }));
        try {
            onEdt(() -> {
                enterName(host, "Ada");
                enterName(guest, "Grace");
                button(host, "Host Game").doClick(0);
                button(guest, "Join Game").doClick(0);
                return null;
            });
            await(() -> !field(host, "Hosted lobby code").getText().isEmpty());
            onEdt(() -> {
                field(guest, "Lobby code").setText(field(host, "Hosted lobby code").getText());
                button(guest, "Enter").doClick(0);
                return null;
            });
            await(() -> button(host, "Start") != null && button(guest, "Start") != null);
            onEdt(() -> {
                assertFalse(button(guest, "Start").isEnabled());
                button(host, "Start").doClick(0);
                return null;
            });
            await(() -> button(host, "cast-pass") != null && button(guest, "cast-pass") != null
                    && button(host, "cast-pass").isEnabled());
            await(() -> {
                String clock = ((JLabel) visible(host.views, "turn-clock")).getText();
                return clock.startsWith("01:");
            });
            onEdt(() -> {
                assertEquals("End Turn", button(host, "cast-pass").getText());
                assertFalse(button(guest, "cast-pass").isEnabled());
                assertTrue(button(host, "save-game").isEnabled());
                assertNull(button(host, "end-game"));
                assertNull(button(host, "load-game"));
                button(host, "cast-pass").doClick(0);
                return null;
            });
            await(() -> button(guest, "cast-pass").isEnabled() && !button(host, "cast-pass").isEnabled());
            onEdt(() -> {
                assertTrue(((JLabel) visible(guest.views, "game-status")).getText().contains("Grace · Your turn"));
                button(host, "return-menu").doClick(0);
                return null;
            });
            await(() -> ((JLabel) visible(guest.views, "game-status")).getText().contains("Ada left the match.")
                    && !button(guest, "cast-pass").isEnabled());
        } finally {
            onEdt(() -> {
                host.leaveLobby();
                guest.leaveLobby();
                return null;
            });
            server.stop(1000);
        }
    }

    private void enterName(ClientMenus menus, String name) {
        button(menus, "Start").doClick(0);
        field(menus, "Nickname").setText(name);
        button(menus, "Play").doClick(0);
    }

    private JButton button(ClientMenus menus, String name) {
        return (JButton) visible(menus.views, name);
    }

    private JTextField field(ClientMenus menus, String name) {
        return (JTextField) visible(menus.views, name);
    }

    private Component visible(Component parent, String name) {
        if (!parent.isVisible()) return null;
        if (name.equals(parent.getName())) return parent;
        if (parent instanceof Container container) {
            for (var child : container.getComponents()) {
                var found = visible(child, name);
                if (found != null) return found;
            }
        }
        return null;
    }

    private void await(BooleanSupplier condition) throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        while (!onEdt(condition::getAsBoolean)) {
            assertTrue(System.nanoTime() < deadline, "Expected the next menu or match state");
            Thread.sleep(20);
        }
    }

    private <T> T onEdt(Callable<T> action) throws Exception {
        var result = new FutureTask<>(action);
        SwingUtilities.invokeAndWait(result);
        return result.get();
    }
}
