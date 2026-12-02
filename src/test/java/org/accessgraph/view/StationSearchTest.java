package org.accessgraph.view;

import org.accessgraph.data_access.DemoAccount;
import org.accessgraph.entity.Station;
import org.accessgraph.interface_adapter.find_station.FindStationController;
import org.accessgraph.interface_adapter.find_station.FindStationPresenter;
import org.accessgraph.interface_adapter.find_station.FindStationViewModel;
import org.accessgraph.use_case.find_station.FindStationInteractor;
import org.accessgraph.use_case.sign_in.SignIn;
import org.accessgraph.use_case.station_map.LocationGateway;
import org.accessgraph.use_case.station_map.MapSession;
import org.accessgraph.use_case.station_map.MapViewport;
import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.awt.event.ActionEvent;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.net.URI;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

/** The station search over the map: typing, picking a match, the station card, and picking on the map. */
class StationSearchTest {
    private static final Station UNION = station("union", "Union", 43.6453, -79.3806, Station.Accessibility.CONFIRMED);
    private static final Station ROSEDALE = station("rosedale", "Rosedale", 43.6768, -79.3889, Station.Accessibility.LIMITED);
    private static final List<Station> STATIONS = List.of(UNION,
            station("st-andrew", "St Andrew", 43.6476, -79.3848, Station.Accessibility.CONFIRMED), ROSEDALE);
    private final FindStationViewModel viewModel = new FindStationViewModel();
    private final AtomicReference<URI> opened = new AtomicReference<>();
    private final List<String> routed = new ArrayList<>();
    private StationSearch search;

    private static Station station(String id, String name, double latitude, double longitude,
                                   Station.Accessibility accessibility) {
        return new Station(id, name, latitude, longitude, accessibility,
                URI.create("https://www.ttc.ca/subway-stations/" + id), LocalDate.of(2026, 11, 9));
    }

    private void build() {
        FindStationController controller = new FindStationController(
                new FindStationInteractor(() -> STATIONS, new FindStationPresenter(viewModel)));
        search = new StationSearch(controller, viewModel, opened::set, new StationSearch.Ends() {
            // The planner in this test knows every station but Rosedale.
            @Override public boolean reaches(String stationId) { return !stationId.equals("rosedale"); }
            @Override public void startAt(String stationId) { routed.add("from " + stationId); }
            @Override public void endAt(String stationId) { routed.add("to " + stationId); }
        });
        search.setSize(StationSearch.WIDTH + 20, 600);
        layout(search);
    }

    @Test
    void typingListsMatchesAndEnterOpensTheHighlightedStation() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            build();
            JTextField field = find(search, JTextField.class).get(0);
            assertFalse(button("×").isVisible());

            field.setText("n");
            layout(search);
            // Both names only contain the letter, so they come in alphabetical order.
            assertEquals(2, viewModel.getState().getMatches().size());
            assertEquals("St Andrew", viewModel.getState().getMatches().get(0).getName());
            assertEquals("Union", viewModel.getState().getMatches().get(1).getName());
            assertTrue(button("×").isVisible());

            // Down moves to the second match, and Enter opens it.
            press(field, "DOWN");
            press(field, "ENTER");
            layout(search);
            assertEquals("Union", viewModel.getState().getCard().getName());
            assertEquals("Union", field.getText());
            assertTrue(labels().contains("Union"));
            assertTrue(labels().contains("Listed as accessible"));
            assertTrue(find(search, JTextArea.class).get(0).getText().contains("checked November 9, 2026"));
            // Putting the station's name in the field is not the passenger typing: the card stays open.
            assertNotNull(viewModel.getState().getCard());

            button("Route from here").doClick();
            button("Route to here").doClick();
            assertEquals(List.of("from union", "to union"), routed);
            button("TTC station page").doClick();
            assertEquals(URI.create("https://www.ttc.ca/subway-stations/union"), opened.get());

            button("×").doClick();
            assertEquals("", field.getText());
            assertNull(viewModel.getState().getCard());
            assertTrue(viewModel.getState().getMatches().isEmpty());
        });
    }

    @Test
    void aStationThePlannerDoesNotKnowCannotBeRoutedTo() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            build();
            JTextField field = find(search, JTextField.class).get(0);
            field.setText("rose");
            press(field, "ENTER");
            layout(search);

            assertTrue(labels().contains("Listed with limited accessibility"));
            assertFalse(button("Route from here").isVisible());
            assertFalse(button("Route to here").isVisible());

            field.setText("qq");
            assertTrue(labels().contains("No station has a name like that."));
            press(field, "ESCAPE");
            assertEquals("", field.getText());
        });
    }

    @Test
    void clickingAStationOnTheMapOpensItsCardAndBringsTheMapToIt() throws Exception {
        MapSession session = new MapSession(List.of(UNION));
        AccessGraphPanel[] made = new AccessGraphPanel[1];
        SwingUtilities.invokeAndWait(() -> {
            build();
            BufferedImage blank = new BufferedImage(256, 256, BufferedImage.TYPE_INT_RGB);
            made[0] = new AccessGraphPanel(new SignIn(new DemoAccount()), DemoAccount.USERNAME, DemoAccount.PASSWORD,
                    session, (zoom, x, y) -> blank, new LocationGateway() {
                        @Override public void start(Listener listener) { }
                        @Override public void stop() { }
                    }, uri -> { }, Clock.fixed(Instant.parse("2026-11-28T15:00:00Z"), ZoneOffset.UTC));
            made[0].setStationSearch(search);
            made[0].setSize(900, 600);
            layout(made[0]);
            find(made[0], JTextField.class).stream().filter(field -> !(field instanceof JPasswordField)
                    && !SwingUtilities.isDescendingFrom(field, search)).findFirst().orElseThrow().setText(DemoAccount.USERNAME);
            find(made[0], JPasswordField.class).get(0).setText(DemoAccount.PASSWORD);
            find(made[0], JButton.class).stream().filter(button -> "Sign in".equals(button.getText())).findFirst()
                    .orElseThrow().doClick();
            layout(made[0]);
        });
        try {
            SwingUtilities.invokeAndWait(() -> {
                MapCanvas canvas = find(made[0], MapCanvas.class).get(0);
                MapViewport.Pixel at = session.getViewport().screenPoint(UNION.getLatitude(), UNION.getLongitude());
                // A click on open map picks nothing.
                click(canvas, (int) at.x + 90, (int) at.y + 90);
                assertNull(viewModel.getState().getCard());

                click(canvas, (int) at.x + 3, (int) at.y - 2);
                assertEquals("union", viewModel.getState().getCard().getId());
                // The map has come in close and brought the station into the lower part of the view.
                MapViewport view = session.getViewport();
                assertEquals(15.5, view.getZoom(), 1e-9);
                MapViewport.Pixel now = view.screenPoint(UNION.getLatitude(), UNION.getLongitude());
                assertTrue(now.y > 300 && now.y < 540, "station at y " + now.y);
                assertTrue(now.x > 0 && now.x < 900, "station at x " + now.x);
            });
        } finally {
            SwingUtilities.invokeAndWait(made[0]::close);
        }
    }

    private static void click(Component target, int x, int y) {
        target.dispatchEvent(new MouseEvent(target, MouseEvent.MOUSE_CLICKED, System.currentTimeMillis(), 0, x, y, 1,
                false, MouseEvent.BUTTON1));
    }

    private static void press(JTextField field, String key) {
        field.getActionMap().get(key).actionPerformed(new ActionEvent(field, ActionEvent.ACTION_PERFORMED, key));
    }

    private JButton button(String text) {
        return find(search, JButton.class).stream().filter(button -> text.equals(button.getText())).findFirst()
                .orElseThrow();
    }

    private List<String> labels() {
        List<String> shown = new ArrayList<>();
        for (JLabel label : find(search, JLabel.class)) {
            if (label.isShowing() || visible(label)) { shown.add(label.getText()); }
        }
        return shown;
    }

    /** Whether a component and everything it sits in is set visible; nothing is on screen in a test. */
    private boolean visible(Component component) {
        for (Component at = component; at != null && at != search.getParent(); at = at.getParent()) {
            if (!at.isVisible()) { return false; }
        }
        return true;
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
