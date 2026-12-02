package org.accessgraph.view;

import org.accessgraph.data_access.DemoAccount;
import org.accessgraph.interface_adapter.VectorTile;
import org.accessgraph.use_case.sign_in.SignIn;
import org.accessgraph.use_case.station_map.LocationGateway;
import org.accessgraph.use_case.station_map.MapSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** The light and dark appearances: the shared colours, components already built, and the drawn map. */
class AppearanceTest {
    @AfterEach
    void backToLight() throws Exception { SwingUtilities.invokeAndWait(() -> Ui.setDark(false)); }

    @Test
    void switchingChangesTheSharedColoursAndBringsBuiltComponentsOver() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Color lightInk = Ui.INK;
            Color lightPaper = Ui.PAPER;
            JPanel panel = new JPanel();
            JLabel text = Ui.label("Station", 13, false);
            JLabel quiet = Ui.caption("Checked today");
            JLabel custom = new JLabel("Mine");
            custom.setForeground(new Color(0x123456));
            JTextField field = Fields.text(10);
            panel.setBackground(Ui.PAPER);
            panel.add(text);
            panel.add(quiet);
            panel.add(custom);
            panel.add(field);
            int before = Ui.look();

            assertFalse(Ui.setDark(false), "already light");
            assertTrue(Ui.setDark(true));
            assertTrue(Ui.dark());
            assertEquals(before + 1, Ui.look());
            // Dark turns the colours over: text becomes light and the page behind it dark.
            assertTrue(Ui.INK.getRed() > 200 && lightInk.getRed() < 60);
            assertTrue(Ui.PAPER.getRed() < 60 && lightPaper.getRed() > 200);
            assertSame(lightInk, text.getForeground(), "built components keep their colours until asked");

            Ui.retheme(panel);
            assertSame(Ui.INK, text.getForeground());
            assertSame(Ui.MUTED, quiet.getForeground());
            assertSame(Ui.PAPER, panel.getBackground());
            assertSame(Ui.INK, field.getForeground());
            assertSame(Ui.ACCENT, field.getCaretColor());
            assertEquals(new Color(0x123456), custom.getForeground(), "a colour that is not a shared one is left alone");

            // Glass is milky in the light and smoky in the dark; what rests on it is lightened either way.
            assertTrue(Glass.milk(0.7f).getRed() < 80);
            assertTrue(Glass.raised(0.7f).getRed() == 255 && Glass.raised(0.7f).getAlpha() < 60);
            assertTrue(Ui.setDark(false));
            assertEquals(255, Glass.milk(0.7f).getRed());
            Ui.retheme(panel);
            assertSame(lightInk, text.getForeground());
        });
    }

    @Test
    void theDrawnMapIsRedrawnInTheNewAppearance() throws Exception {
        MapSession session = new MapSession(List.of());
        AccessGraphPanel[] made = new AccessGraphPanel[1];
        // Map data with nothing in it draws as bare land, in whichever colours are in force.
        VectorTile bare = new VectorTile(Map.of());
        SwingUtilities.invokeAndWait(() -> {
            made[0] = new AccessGraphPanel(new SignIn(new DemoAccount()), DemoAccount.USERNAME, DemoAccount.PASSWORD,
                    session, MapTiles.drawn((zoom, x, y) -> bare), new LocationGateway() {
                        @Override public void start(Listener listener) { }
                        @Override public void stop() { }
                    }, uri -> { }, Clock.systemUTC(), null);
            made[0].setSize(800, 560);
            layout(made[0]);
            find(made[0], JTextField.class).get(0).setText(DemoAccount.USERNAME);
            find(made[0], JPasswordField.class).get(0).setText(DemoAccount.PASSWORD);
            find(made[0], JButton.class).stream().filter(button -> "Sign in".equals(button.getText())).findFirst()
                    .orElseThrow().doClick();
            layout(made[0]);
        });
        try {
            await(made[0], MapStyle.LIGHT.land);
            SwingUtilities.invokeAndWait(() -> {
                assertTrue(Ui.setDark(true));
                made[0].appearanceChanged();
            });
            await(made[0], MapStyle.DARK.land);
            SwingUtilities.invokeAndWait(() -> {
                assertTrue(Ui.setDark(false));
                made[0].appearanceChanged();
            });
            await(made[0], MapStyle.LIGHT.land);
        } finally {
            SwingUtilities.invokeAndWait(made[0]::close);
        }
    }

    /** Waits until the middle of the map, clear of the controls around its edges, shows the wanted colour. */
    private static void await(AccessGraphPanel panel, Color wanted) throws Exception {
        Color[] seen = new Color[1];
        for (int attempt = 0; attempt < 100; attempt++) {
            SwingUtilities.invokeAndWait(() -> {
                BufferedImage shot = new BufferedImage(800, 560, BufferedImage.TYPE_INT_RGB);
                Graphics2D g = shot.createGraphics();
                panel.paint(g);
                g.dispose();
                seen[0] = new Color(shot.getRGB(400, 300));
            });
            if (wanted.equals(seen[0])) { return; }
            Thread.sleep(50);
        }
        fail("The map shows " + seen[0] + " and not " + wanted);
    }

    private static <T> List<T> find(Container root, Class<T> type) {
        List<T> found = new ArrayList<>();
        for (Component child : root.getComponents()) {
            if (type.isInstance(child)) { found.add(type.cast(child)); }
            if (child instanceof Container) { found.addAll(find((Container) child, type)); }
        }
        return found;
    }

    private static void layout(Container container) {
        container.doLayout();
        for (Component child : container.getComponents()) {
            if (child instanceof Container) { layout((Container) child); }
        }
    }
}
