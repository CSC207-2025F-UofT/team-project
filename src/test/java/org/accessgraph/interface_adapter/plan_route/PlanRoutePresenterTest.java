package org.accessgraph.interface_adapter.plan_route;

import org.accessgraph.use_case.plan_route.PlanRouteOutputData;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PlanRoutePresenterTest {
    private final PlanRouteViewModel viewModel = new PlanRouteViewModel();
    private final PlanRoutePresenter presenter = new PlanRoutePresenter(viewModel);

    @Test
    void aFoundJourneyIsDescribedAndItsCourseKeptForTheMap() {
        List<Object> notified = new ArrayList<>();
        viewModel.addPropertyChangeListener(event -> notified.add(event.getNewValue()));

        presenter.prepareSuccessView(new PlanRouteOutputData(List.of("Bathurst", "Spadina", "St George"),
                List.of("Line 2", "Line 1"), 7, 1, true, List.of(43.6661, 43.6672, 43.6682),
                List.of(-79.4113, -79.4038, -79.3997)));

        PlanRouteState state = viewModel.getState();
        assertEquals(List.of(state), notified);
        assertEquals("About 7 min · 1 transfer · step-free profile", state.getSummary());
        assertEquals("Board Line 2 at Bathurst", state.getSteps().get(0));
        assertEquals("Change to Line 1 at Spadina", state.getSteps().get(1));
        assertEquals("", state.getError());
        // The course runs through every station in order, each one a named stop.
        assertEquals(3, state.getPath().size());
        assertEquals("Bathurst", state.getPath().get(0).getName());
        assertEquals(43.6661, state.getPath().get(0).getLatitude());
        assertEquals(-79.4113, state.getPath().get(0).getLongitude());
        assertEquals("St George", state.getPath().get(2).getName());
        assertEquals(-79.3997, state.getPath().get(2).getLongitude());
    }

    @Test
    void aJourneyWithoutPositionsHasNoCourse() {
        presenter.prepareSuccessView(new PlanRouteOutputData(List.of("Union", "King"), List.of("Line 1"), 2, 0, false));

        assertEquals("About 2 min · 0 transfers", viewModel.getState().getSummary());
        assertTrue(viewModel.getState().getPath().isEmpty());
    }

    @Test
    void aFailedSearchClearsTheCourse() {
        presenter.prepareSuccessView(new PlanRouteOutputData(List.of("Union", "King"), List.of("Line 1"), 2, 0, false,
                List.of(43.6453, 43.6490), List.of(-79.3806, -79.3778)));
        presenter.prepareFailView("No route meets your accessibility profile.");

        assertEquals("No route meets your accessibility profile.", viewModel.getState().getError());
        assertTrue(viewModel.getState().getPath().isEmpty());
        assertTrue(PlanRouteState.empty().getPath().isEmpty());
    }
}
