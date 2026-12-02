package org.accessgraph.view;

import org.accessgraph.data_access.DemoAccount;
import org.accessgraph.interface_adapter.reroute.RerouteViewModel;
import org.accessgraph.use_case.sign_in.SignIn;
import org.accessgraph.use_case.station_map.LocationGateway;
import org.accessgraph.use_case.station_map.MapSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import javax.swing.AbstractButton;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The controls floating over the map: the scale shown while zooming, the journey panel being put away, the
 * compass, and the map-mode menu.
 */
class MapControlsTest {
    private final Locale before = Locale.getDefault();
    private final MapSession session = new MapSession(List.of());
    private AccessGraphPanel panel;

    @AfterEach
    void restore() throws Exception {
        Locale.setDefault(before);
        SwingUtilities.invokeAndWait(() -> Ui.setDark(false));
        if (panel != null) { SwingUtilities.invokeAndWait(panel::close); }
    }

    /** Builds the window's panel with an optional journey panel, signs in, and lays everything out. */
    private void open(JComponent journeys) {
        BufferedImage blank = new BufferedImage(256, 256, BufferedImage.TYPE_INT_RGB);
        panel = new AccessGraphPanel(new SignIn(new DemoAccount()), DemoAccount.USERNAME, DemoAccount.PASSWORD,
                session, (zoom, x, y) -> blank, new LocationGateway() {
                    @Override public void start(Listener listener) { }
                    @Override public void stop() { }
                }, uri -> { }, Clock.systemUTC(), journeys);
        panel.setSize(1000, 640);
        layout(panel);
        find(panel, JTextField.class).get(0).setText(DemoAccount.USERNAME);
        find(panel, JPasswordField.class).get(0).setText(DemoAccount.PASSWORD);
        button("Sign in").doClick();
        layout(panel);
    }

    @Test
    void theScaleShowsTheDistanceWhileTheZoomChanges() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Locale.setDefault(Locale.CANADA);
            open(null);
            ScaleBar scale = find(panel, ScaleBar.class).get(0);
            // Before any zooming the scale stays out of the way.
            assertFalse(scale.showing());
            assertEquals("500 m", scale.label(), "the map opens at zoom 14 over Toronto");

            button("+").doClick();
        });
        awaitZoom(15);
        SwingUtilities.invokeAndWait(() -> {
            ScaleBar scale = find(panel, ScaleBar.class).get(0);
            assertTrue(scale.showing());
            assertEquals("200 m", scale.label());
            // The bar is as long as that distance is on the map, and the scale lets clicks through.
            assertFalse(scale.contains(20, 20));

            button("−").doClick();
        });
        awaitZoom(14);
        SwingUtilities.invokeAndWait(() -> {
            button("−").doClick();
        });
        awaitZoom(13);
        SwingUtilities.invokeAndWait(() -> assertEquals("1 km", find(panel, ScaleBar.class).get(0).label()));
    }

    @Test
    void theScaleUsesMilesWhereTheyAreUsed() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            Locale.setDefault(Locale.US);
            open(null);
            button("+").doClick();
        });
        awaitZoom(15);
        SwingUtilities.invokeAndWait(() -> assertEquals("0.25 mi", find(panel, ScaleBar.class).get(0).label()));
    }

    @Test
    void theJourneyPanelCollapsesToAStripOfSymbolsAndComesBack() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            JourneyTabs tabs = new JourneyTabs(new JPanel(), new JPanel(), new JPanel(), new RerouteViewModel());
            open(tabs);
            ScaleBar scale = find(panel, ScaleBar.class).get(0);
            SideRail rail = find(panel, SideRail.class).get(0);
            assertTrue(tabs.isVisible());
            assertFalse(rail.isVisible());
            // The open map, where the scale sits, begins to the right of the panel.
            assertEquals(12 + JourneyTabs.GLASS_WIDTH + 12, scale.getX());

            button(tabs, "Collapse").doClick();
            layout(panel);
            assertFalse(tabs.isVisible());
            assertTrue(rail.isVisible());
            assertTrue(scale.getX() < 100, "the map gains the room the panel gave up: " + scale.getX());
            assertTrue(rail.getWidth() < 90 && rail.getHeight() < 400, rail.getSize().toString());
            // The strip has a symbol for bringing the panel back and one for each of its sections, each
            // with its name as a tool tip. Search is offered only when there is a station search to go to.
            List<String> names = new ArrayList<>();
            for (AbstractButton symbol : find(rail, AbstractButton.class)) {
                assertEquals(symbol.getText(), symbol.getToolTipText());
                if (symbol.isVisible()) { names.add(symbol.getText()); }
            }
            assertEquals(List.of("Expand", "Plan route", "Disruptions", "Saved trips"), names);

            // A section's symbol brings the panel back open at that section.
            button(rail, "Saved trips").doClick();
            layout(panel);
            assertTrue(tabs.isVisible());
            assertFalse(rail.isVisible());
            assertEquals(2, tabs.getSelectedIndex());
            assertEquals(12 + JourneyTabs.GLASS_WIDTH + 12, scale.getX());

            button(tabs, "Collapse").doClick();
            button(rail, "Expand").doClick();
            layout(panel);
            assertTrue(tabs.isVisible());
            assertEquals(2, tabs.getSelectedIndex(), "bringing the panel back keeps the section it was on");
        });
    }

    @Test
    void aPanelThatIsNotTheJourneyPanelHasNothingToCollapseInto() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            open(new JPanel());

            assertTrue(find(panel, SideRail.class).isEmpty());
        });
    }

    @Test
    void draggingWithTheSecondaryButtonTurnsTheMapAndTheTurnedMapStillFillsTheView() throws Exception {
        SwingUtilities.invokeAndWait(() -> open(null));
        // The stand-in map is one flat colour, so anywhere the map is drawn shows that colour.
        Color ground = awaitGround(500, 320);
        SwingUtilities.invokeAndWait(() -> {
            MapCanvas canvas = find(panel, MapCanvas.class).get(0);
            assertEquals(0, session.getViewport().getBearing());
            drag(canvas, MouseEvent.MOUSE_PRESSED, 500, 320);
            drag(canvas, MouseEvent.MOUSE_DRAGGED, 550, 320);
            drag(canvas, MouseEvent.MOUSE_DRAGGED, 612, 300);
            drag(canvas, MouseEvent.MOUSE_RELEASED, 612, 300);
            // 112 pixels sideways, at four tenths of a degree to the pixel; the drag upwards does not count.
            assertEquals(44.8, session.getViewport().getBearing(), 1e-9);
            assertEquals(14, session.getViewport().getZoom(), "turning leaves the zoom alone");
        });
        // A view turned on the slant has corners that an upright view of the same map would not reach.
        for (int[] corner : new int[][]{{4, 120}, {4, 520}, {990, 300}, {500, 636}}) {
            assertEquals(ground, awaitGround(corner[0], corner[1]), "at " + corner[0] + ", " + corner[1]);
        }
    }

    @Test
    void theCompassFollowsTheMapAndTurnsItBackToNorth() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            open(null);
            Compass compass = find(panel, Compass.class).get(0);
            MapCanvas canvas = find(panel, MapCanvas.class).get(0);
            assertEquals("Compass. North is at the top of the map.", compass.getAccessibleContext().getAccessibleName());

            // Turning the map turns the compass with it.
            drag(canvas, MouseEvent.MOUSE_PRESSED, 500, 320);
            drag(canvas, MouseEvent.MOUSE_DRAGGED, 725, 320);
            drag(canvas, MouseEvent.MOUSE_RELEASED, 725, 320);
            assertEquals(90, session.getViewport().getBearing(), 1e-9);
            assertEquals(90, compass.bearing(), 1e-9);
            assertEquals("Compass. East is at the top of the map. Press Enter to put north at the top.",
                    compass.getAccessibleContext().getAccessibleName());

            // A click on the compass puts north back at the top.
            press(compass, MouseEvent.MOUSE_PRESSED, 30, 30);
            press(compass, MouseEvent.MOUSE_RELEASED, 31, 30);
            assertEquals(0, session.getViewport().getBearing());
            assertEquals(0, compass.bearing());

            // Dragging across the compass turns the map, and that is not taken for a click.
            press(compass, MouseEvent.MOUSE_PRESSED, 20, 30);
            press(compass, MouseEvent.MOUSE_DRAGGED, 40, 30);
            press(compass, MouseEvent.MOUSE_RELEASED, 40, 30);
            assertEquals(30, session.getViewport().getBearing(), 1e-9);

            // From the keyboard: the arrow keys turn a step at a time, and Enter goes back to north.
            act(compass, "right");
            assertEquals(45, session.getViewport().getBearing(), 1e-9);
            act(compass, "left");
            act(compass, "left");
            assertEquals(15, session.getViewport().getBearing(), 1e-9);
            act(compass, "north");
            assertEquals(0, session.getViewport().getBearing());
            assertTrue(compass.isFocusable());
            // Only the disc takes clicks; the room around it for its shadow does not.
            assertTrue(compass.contains(32, 32));
            assertFalse(compass.contains(2, 2));
        });
    }

    @Test
    void theMapModeMenuShowsTheTransitLinesAndPutsItselfAway() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            open(null);
            // One stretch of Line 1 running across the middle of the view.
            panel.setTransitLines(List.of(new TransitLine("Line 1", 43.650, -79.392, 43.654, -79.374)));
            MapModeMenu menu = find(panel, MapModeMenu.class).get(0);
            MapCanvas canvas = find(panel, MapCanvas.class).get(0);
            assertFalse(menu.isVisible());
            // The location button shares a capsule with the map-mode button and keeps its name.
            assertSame(button("Map mode").getParent(), button("My location").getParent());
            assertEquals("My location", button("My location").getToolTipText());

            button("Map mode").doClick();
            layout(panel);
            assertTrue(menu.isVisible());
            assertTrue(menu.getX() + menu.getWidth() <= button("Map mode").getParent().getX() + 30, "beside the button");
            assertFalse(canvas.showsTransit());
            assertNotEquals(MapCanvas.lineColour("Line 1"), middleOfTheLine());

            button(menu, "Transit").doClick();
            assertTrue(canvas.showsTransit());
            assertEquals(MapCanvas.lineColour("Line 1"), middleOfTheLine());

            button(menu, "Standard").doClick();
            assertFalse(canvas.showsTransit());
            assertNotEquals(MapCanvas.lineColour("Line 1"), middleOfTheLine());

            // A press on the map puts the menu away; so does the button that opened it.
            press(canvas, MouseEvent.MOUSE_PRESSED, 300, 400);
            assertFalse(menu.isVisible());
            button("Map mode").doClick();
            button("Map mode").doClick();
            assertFalse(menu.isVisible());
        });
    }

    @Test
    void theAppearanceCanBeChosenOrLeftToTheSystem() throws Exception {
        boolean[] systemIsDark = {true};
        SwingUtilities.invokeAndWait(() -> {
            open(null);
            panel.followSystemAppearance(() -> systemIsDark[0]);
            MapModeMenu menu = find(panel, MapModeMenu.class).get(0);
            assertFalse(Ui.dark());

            button(menu, "Dark").doClick();
            assertTrue(Ui.dark());
            // A choice made by hand holds whatever the system says.
            panel.systemAppearanceMayHaveChanged();
            button(menu, "Light").doClick();
            assertFalse(Ui.dark());

            button(menu, "Automatic").doClick();
        });
        awaitDark(true);
        systemIsDark[0] = false;
        SwingUtilities.invokeAndWait(panel::systemAppearanceMayHaveChanged);
        awaitDark(false);
    }

    private void awaitDark(boolean wanted) throws Exception {
        for (int attempt = 0; attempt < 150; attempt++) {
            boolean[] dark = new boolean[1];
            SwingUtilities.invokeAndWait(() -> dark[0] = Ui.dark());
            if (dark[0] == wanted) { return; }
            Thread.sleep(20);
        }
        fail("The appearance did not become " + (wanted ? "dark" : "light"));
    }

    /** The colour drawn halfway along the stretch of line set up in the test above. */
    private Color middleOfTheLine() {
        BufferedImage shot = new BufferedImage(1000, 640, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = shot.createGraphics();
        panel.paint(g);
        g.dispose();
        org.accessgraph.use_case.station_map.MapViewport.Pixel from = session.getViewport().screenPoint(43.650, -79.392);
        org.accessgraph.use_case.station_map.MapViewport.Pixel to = session.getViewport().screenPoint(43.654, -79.374);
        return new Color(shot.getRGB((int) Math.round((from.x + to.x) / 2), (int) Math.round((from.y + to.y) / 2)));
    }

    private static void press(Component target, int kind, int x, int y) {
        target.dispatchEvent(new MouseEvent(target, kind, System.currentTimeMillis(), MouseEvent.BUTTON1_DOWN_MASK, x, y,
                1, false, kind == MouseEvent.MOUSE_DRAGGED ? MouseEvent.NOBUTTON : MouseEvent.BUTTON1));
    }

    private static void act(JComponent target, String action) {
        target.getActionMap().get(action).actionPerformed(new java.awt.event.ActionEvent(target, 0, action));
    }

    private static void drag(Component target, int kind, int x, int y) {
        target.dispatchEvent(new MouseEvent(target, kind, System.currentTimeMillis(), MouseEvent.BUTTON3_DOWN_MASK, x, y,
                0, false, kind == MouseEvent.MOUSE_DRAGGED ? MouseEvent.NOBUTTON : MouseEvent.BUTTON3));
    }

    /** Waits for the map to be drawn at a point, and says what colour it is there. */
    private Color awaitGround(int x, int y) throws Exception {
        Color[] seen = new Color[1];
        Color empty = new Color(0xECEAE5);
        for (int attempt = 0; attempt < 150; attempt++) {
            SwingUtilities.invokeAndWait(() -> {
                BufferedImage shot = new BufferedImage(1000, 640, BufferedImage.TYPE_INT_RGB);
                Graphics2D g = shot.createGraphics();
                panel.paint(g);
                g.dispose();
                seen[0] = new Color(shot.getRGB(x, y));
            });
            if (!empty.equals(seen[0])) { return seen[0]; }
            Thread.sleep(40);
        }
        fail("No map was drawn at " + x + ", " + y);
        return null;
    }

    private void awaitZoom(double wanted) throws Exception {
        for (int attempt = 0; attempt < 200; attempt++) {
            double[] zoom = new double[1];
            SwingUtilities.invokeAndWait(() -> zoom[0] = session.getViewport().getZoom());
            if (Math.abs(zoom[0] - wanted) < 1e-9) { return; }
            Thread.sleep(20);
        }
        fail("The map did not reach zoom " + wanted + "; it is at " + session.getViewport().getZoom());
    }

    private AbstractButton button(String text) { return button(panel, text); }

    private static AbstractButton button(Container root, String text) {
        return find(root, AbstractButton.class).stream().filter(button -> text.equals(button.getText())).findFirst()
                .orElseThrow(() -> new AssertionError("No button " + text));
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
