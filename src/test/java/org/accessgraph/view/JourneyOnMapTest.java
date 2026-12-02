package org.accessgraph.view;

import org.accessgraph.data_access.DemoAccount;
import org.accessgraph.interface_adapter.plan_route.PlanRouteState;
import org.accessgraph.interface_adapter.plan_route.PlanRouteViewModel;
import org.accessgraph.use_case.sign_in.SignIn;
import org.accessgraph.use_case.station_map.LocationGateway;
import org.accessgraph.use_case.station_map.MapSession;
import org.accessgraph.use_case.station_map.MapViewport;
import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** A journey found by the planner is drawn on the map, and the map moves to show all of it. */
class JourneyOnMapTest {
    private static final Instant NOW = Instant.parse("2026-11-28T15:00:00Z");
    private static final List<PlanRouteState.Point> JOURNEY = List.of(
            new PlanRouteState.Point(43.6661, -79.4113, "Bathurst"),
            new PlanRouteState.Point(43.6709, -79.3857, "Bloor-Yonge"),
            new PlanRouteState.Point(43.7064, -79.3983, "Eglinton"));

    @Test
    void framesTheJourneyInTheOpenMapAndDrawsItsLine() throws Exception {
        MapSession session = new MapSession(List.of());
        PlanRouteViewModel routes = new PlanRouteViewModel();
        AccessGraphPanel[] made = new AccessGraphPanel[1];
        SwingUtilities.invokeAndWait(() -> {
            BufferedImage blank = new BufferedImage(256, 256, BufferedImage.TYPE_INT_RGB);
            made[0] = new AccessGraphPanel(new SignIn(new DemoAccount()), DemoAccount.USERNAME, DemoAccount.PASSWORD,
                    session, (zoom, x, y) -> blank, new LocationGateway() {
                        @Override public void start(Listener listener) { }
                        @Override public void stop() { }
                    }, uri -> { }, Clock.fixed(NOW, ZoneOffset.UTC));
            made[0].followRoutes(routes);
            made[0].setSize(900, 600);
            layout(made[0]);
            find(made[0], JTextField.class).get(0).setText(DemoAccount.USERNAME);
            find(made[0], JPasswordField.class).get(0).setText(DemoAccount.PASSWORD);
            find(made[0], JButton.class).stream().filter(button -> "Sign in".equals(button.getText())).findFirst()
                    .orElseThrow().doClick();
            layout(made[0]);
        });
        try {
            SwingUtilities.invokeAndWait(() -> {
                assertEquals(14, session.getViewport().getZoom());
                routes.setState(new PlanRouteState("About 23 min", List.of(), "", JOURNEY));
                routes.firePropertyChanged();
            });
            SwingUtilities.invokeAndWait(() -> {
                MapViewport view = session.getViewport();
                // The map has zoomed out and moved until every stop is inside the view, clear of its edges.
                assertTrue(view.getZoom() < 14 && view.getZoom() > 11, "zoom " + view.getZoom());
                for (PlanRouteState.Point stop : JOURNEY) {
                    MapViewport.Pixel at = view.screenPoint(stop.getLatitude(), stop.getLongitude());
                    assertTrue(at.x > 40 && at.x < 860 && at.y > 80 && at.y < 520, stop.getName() + " at " + at.x + "," + at.y);
                }
                BufferedImage shot = new BufferedImage(900, 600, BufferedImage.TYPE_INT_RGB);
                Graphics2D g = shot.createGraphics();
                made[0].paint(g);
                g.dispose();
                // Halfway between two stops the line is there, in its blue. The long second leg is used, since
                // the name of the starting station may sit over the short first one.
                MapViewport.Pixel from = view.screenPoint(43.6709, -79.3857);
                MapViewport.Pixel to = view.screenPoint(43.7064, -79.3983);
                Color onLine = new Color(shot.getRGB((int) Math.round((from.x + to.x) / 2), (int) Math.round((from.y + to.y) / 2)));
                assertTrue(onLine.getBlue() > 200 && onLine.getRed() < 80, "line colour " + onLine);

                // A search that finds nothing takes the line away and leaves the map where it is.
                routes.setState(new PlanRouteState("", List.of(), "No route.", List.of()));
                routes.firePropertyChanged();
                assertEquals(view.getZoom(), session.getViewport().getZoom());
                Graphics2D again = shot.createGraphics();
                made[0].paint(again);
                again.dispose();
                Color cleared = new Color(shot.getRGB((int) Math.round((from.x + to.x) / 2), (int) Math.round((from.y + to.y) / 2)));
                assertFalse(cleared.getBlue() > 200 && cleared.getRed() < 80, "cleared colour " + cleared);
            });
        } finally {
            SwingUtilities.invokeAndWait(made[0]::close);
        }
    }

    @Test
    void framingKeepsABoxInsideItsMarginsAndNeverZoomsPastTheLimit() {
        MapViewport start = MapViewport.centered(43.652, -79.383, 14, 900, 600);

        MapViewport framed = start.framing(43.6661, -79.4113, 43.7064, -79.3857, 300, 50, 50, 50, 16);
        MapViewport.Pixel southWest = framed.screenPoint(43.6661, -79.4113);
        MapViewport.Pixel northEast = framed.screenPoint(43.7064, -79.3857);
        assertTrue(southWest.x >= 299.5 && northEast.x <= 850.5, southWest.x + " to " + northEast.x);
        assertTrue(northEast.y >= 49.5 && southWest.y <= 550.5, northEast.y + " to " + southWest.y);
        // The box is centered in the clear space, at the closest quarter zoom level that still shows all of it.
        assertEquals(300, (northEast.y + southWest.y) / 2, 0.5);
        assertEquals(575, (southWest.x + northEast.x) / 2, 0.5);
        assertEquals(0, framed.getZoom() % 0.25, 1e-9);
        assertTrue(southWest.y - northEast.y > 500 / Math.pow(2, 0.25), "the box nearly fills the space it has");

        // A single point would call for endless zoom; the limit holds.
        assertEquals(16, start.framing(43.65, -79.38, 43.65, -79.38, 0, 0, 0, 0, 16).getZoom());
        assertEquals(900, framed.getWidth());
        assertEquals(600, framed.getHeight());
    }

    @Test
    void aViewPartWayToAnotherMovesAndZoomsTogether() {
        MapViewport from = MapViewport.centered(43.652, -79.383, 14, 900, 600);
        MapViewport to = MapViewport.centered(43.7064, -79.3983, 12.0, 900, 600);

        assertSame(from, from.toward(to, 0));
        assertSame(to, from.toward(to, 1));
        MapViewport half = from.toward(to, 0.5);
        assertEquals(13, half.getZoom(), 1e-9);
        // Halfway, the place halfway between the two centers is in the middle of the view.
        MapViewport.Pixel start = half.screenPoint(43.652, -79.383);
        MapViewport.Pixel end = half.screenPoint(43.7064, -79.3983);
        assertEquals(450, (start.x + end.x) / 2, 0.01);
        assertEquals(300, (start.y + end.y) / 2, 0.01);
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
