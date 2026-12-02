package org.accessgraph.interface_adapter.street_route;

import org.accessgraph.interface_adapter.plan_route.PlanRouteState;
import org.accessgraph.interface_adapter.plan_route.PlanRouteViewModel;
import org.accessgraph.use_case.street_route.StreetRouteInputData;
import org.accessgraph.use_case.street_route.StreetRouteOutputData;
import org.accessgraph.use_case.street_route.TravelMode;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StreetRoutePresenterTest {
    private final PlanRouteViewModel viewModel = new PlanRouteViewModel();
    private final List<Runnable> queued = new ArrayList<>();
    /** Stands in for the UI thread: changes wait here until the test lets them through. */
    private final StreetRoutePresenter presenter = new StreetRoutePresenter(viewModel, queued::add);

    private void deliver() {
        List<Runnable> waiting = new ArrayList<>(queued);
        queued.clear();
        waiting.forEach(Runnable::run);
    }

    @Test
    void aWalkIsSummedUpWithItsCaveatAndDrawnBetweenItsTwoEnds() {
        presenter.prepareSuccessView(new StreetRouteOutputData(TravelMode.WALK, "Bathurst", "Bloor-Yonge", 2275.7,
                1820.8, List.of(43.6661, 43.6680, 43.6709), List.of(-79.4113, -79.4000, -79.3857)));
        assertEquals("", viewModel.getState().getSummary(), "nothing changes until the UI thread takes it");
        deliver();

        PlanRouteState state = viewModel.getState();
        assertEquals("About 30 min · 2.3 km on foot", state.getSummary());
        assertEquals("Walk from Bathurst", state.getSteps().get(0));
        assertEquals("Arrive at Bloor-Yonge", state.getSteps().get(1));
        assertEquals("", state.getSteps().get(2));
        assertTrue(state.getSteps().get(3).contains("may not be step-free"), state.getSteps().get(3));
        assertTrue(state.getSteps().get(4).contains("OpenStreetMap"), state.getSteps().get(4));
        assertEquals("", state.getError());
        // The ends are named stops; the point between them only shapes the line.
        assertEquals(List.of("Bathurst", "", "Bloor-Yonge"),
                List.of(state.getPath().get(0).getName(), state.getPath().get(1).getName(), state.getPath().get(2).getName()));
        assertEquals(43.6680, state.getPath().get(1).getLatitude());
        assertEquals(-79.3857, state.getPath().get(2).getLongitude());
        assertEquals("Report a problem with the street map", state.getLinkText());
        assertEquals(URI.create("https://www.openstreetmap.org/fixthemap"), state.getLink());
    }

    @Test
    void aDriveSaysItsTimeIgnoresTrafficAndShortDistancesAreInMetres() {
        presenter.prepareSuccessView(new StreetRouteOutputData(TravelMode.DRIVE, "Union", "King", 486, 20,
                List.of(43.6453, 43.6490), List.of(-79.3806, -79.3778)));
        deliver();

        PlanRouteState state = viewModel.getState();
        // Less than a minute is still shown as one, and metres are rounded to the nearest ten.
        assertEquals("About 1 min · 490 m by car", state.getSummary());
        assertEquals("Drive from Union", state.getSteps().get(0));
        assertTrue(state.getSteps().get(3).contains("no account of traffic"), state.getSteps().get(3));
    }

    @Test
    void waitingAndFailingAreShownInTurn() {
        presenter.prepareWaitingView(TravelMode.WALK);
        deliver();
        assertEquals("Finding a walking route…", viewModel.getState().getSummary());
        assertTrue(viewModel.getState().getPath().isEmpty());
        assertNull(viewModel.getState().getLink());

        presenter.prepareWaitingView(TravelMode.DRIVE);
        deliver();
        assertEquals("Finding a driving route…", viewModel.getState().getSummary());

        presenter.prepareFailView("There is no street route between those stations.");
        deliver();
        assertEquals("", viewModel.getState().getSummary());
        assertEquals("There is no street route between those stations.", viewModel.getState().getError());
    }

    @Test
    void theControllerHandsTheSearchToABackgroundWorker() {
        List<StreetRouteInputData> searched = new ArrayList<>();
        List<Runnable> background = new ArrayList<>();
        StreetRouteController controller = new StreetRouteController(searched::add, background::add);

        controller.walk("1", "2");
        controller.drive("3", "4");
        assertTrue(searched.isEmpty(), "nothing is searched on the caller's thread");

        background.forEach(Runnable::run);
        assertEquals(TravelMode.WALK, searched.get(0).getMode());
        assertEquals("1", searched.get(0).getOriginId());
        assertEquals("2", searched.get(0).getDestinationId());
        assertEquals(TravelMode.DRIVE, searched.get(1).getMode());
        assertEquals("4", searched.get(1).getDestinationId());
    }
}
