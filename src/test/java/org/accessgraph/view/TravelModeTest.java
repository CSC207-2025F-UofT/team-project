package org.accessgraph.view;

import org.accessgraph.interface_adapter.plan_route.PlanRouteController;
import org.accessgraph.interface_adapter.plan_route.PlanRouteState;
import org.accessgraph.interface_adapter.plan_route.PlanRouteViewModel;
import org.accessgraph.interface_adapter.street_route.StreetRouteController;
import org.accessgraph.use_case.street_route.TravelMode;
import org.junit.jupiter.api.Test;

import javax.swing.AbstractButton;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

/** The planner's choice between travelling by transit, on foot and by car. */
class TravelModeTest {
    private final List<String> searched = new ArrayList<>();
    private final PlanRouteViewModel viewModel = new PlanRouteViewModel();
    private final AtomicReference<URI> opened = new AtomicReference<>();
    private PlanRoutePanel panel;

    private void build(boolean withStreets) {
        PlanRouteController transit = new PlanRouteController(
                input -> searched.add("transit " + input.getOriginId() + ">" + input.getDestinationId()));
        StreetRouteController streets = new StreetRouteController(input -> searched.add(
                (input.getMode() == TravelMode.WALK ? "walk " : "drive ") + input.getOriginId() + ">" + input.getDestinationId()),
                Runnable::run);
        List<PlanRoutePanel.StationChoice> stations = List.of(new PlanRoutePanel.StationChoice("1", "Union"),
                new PlanRoutePanel.StationChoice("2", "King"));
        panel = withStreets ? new PlanRoutePanel(stations, transit, viewModel, streets, opened::set)
                : new PlanRoutePanel(stations, transit, viewModel);
        panel.selectStations("1", "2");
    }

    @Test
    void findsTheRouteByWhicheverWayOfTravellingIsChosen() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            build(true);
            button("Find route").doClick();
            button("Walk").doClick();
            assertEquals(List.of("transit 1>2"), searched, "choosing a mode with no journey on show only chooses it");
            button("Find route").doClick();
            assertEquals(List.of("transit 1>2", "walk 1>2"), searched);

            // With a journey on show, changing the mode finds the new route straight away.
            viewModel.setState(new PlanRouteState("About 6 min · 490 m on foot", List.of("Walk from Union"), "",
                    List.of(), "Report a problem with the street map", URI.create("https://www.openstreetmap.org/fixthemap")));
            viewModel.firePropertyChanged();
            button("Drive").doClick();
            button("Transit").doClick();
            assertEquals(List.of("transit 1>2", "walk 1>2", "drive 1>2", "transit 1>2"), searched);
        });
    }

    @Test
    void aLinkThatComesWithAResultIsOfferedAndOpened() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            build(true);
            assertTrue(find(panel, AbstractButton.class).stream().noneMatch(button -> button.getText() != null
                    && button.getText().startsWith("Report")), "no link before there is a result with one");

            viewModel.setState(new PlanRouteState("About 6 min · 490 m on foot", List.of("Walk from Union"), "",
                    List.of(), "Report a problem with the street map", URI.create("https://www.openstreetmap.org/fixthemap")));
            viewModel.firePropertyChanged();
            AbstractButton link = button("Report a problem with the street map");
            assertTrue(link.isVisible());
            link.doClick();
            assertEquals(URI.create("https://www.openstreetmap.org/fixthemap"), opened.get());

            // A transit journey carries no link, so the link goes away again.
            viewModel.setState(new PlanRouteState("About 2 min · 0 transfers", List.of("Board Line 1 at Union"), ""));
            viewModel.firePropertyChanged();
            assertFalse(link.isVisible());
        });
    }

    @Test
    void withoutStreetRoutingThePlannerOffersTransitOnly() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            build(false);

            assertTrue(find(panel, AbstractButton.class).stream().noneMatch(button -> "Walk".equals(button.getText())));
            button("Find route").doClick();
            assertEquals(List.of("transit 1>2"), searched);
        });
    }

    private AbstractButton button(String text) {
        return find(panel, AbstractButton.class).stream().filter(button -> text.equals(button.getText())).findFirst()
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
}
