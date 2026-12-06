package interface_adapter.navigate;

import entity.GameStatus;
import interface_adapter.ViewManagerModel;
import interface_adapter.hud.HudState;
import interface_adapter.hud.HudViewModel;
import interface_adapter.result.ResultState;
import interface_adapter.result.ResultViewModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.navigate.MapOutputData;
import use_case.navigate.NavigateOutputData;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NavigatePresenterTest {

    private HudViewModel hud;
    private MapViewModel map;
    private LocationViewModel location;
    private ResultViewModel result;
    private ViewManagerModel views;
    private NavigatePresenter presenter;
    private final List<String> mapEvents = new ArrayList<String>();

    @BeforeEach
    void setUp() {
        hud = new HudViewModel();
        HudState day3 = new HudState();
        day3.setDay(3);
        day3.setRemainingTimeBlocks(2);
        hud.setState(day3);
        map = new MapViewModel();
        map.addPropertyChangeListener(evt -> mapEvents.add(evt.getPropertyName()));
        location = new LocationViewModel();
        result = new ResultViewModel();
        views = new ViewManagerModel();
        presenter = new NavigatePresenter(hud, map, location, result, views);
    }

    @Test
    void aWalkUpdatesTheStatsKeepsTheDayAndOpensTheLocation() {
        presenter.prepareSuccessView(new NavigateOutputData("bahen", "Bahen Centre", "Labs.",
                5, 95, 100, 50, 50, GameStatus.IN_PROGRESS));

        assertEquals(95, hud.getState().getEnergy());
        assertEquals(3, hud.getState().getDay());
        assertEquals(2, hud.getState().getRemainingTimeBlocks());
        assertEquals("Bahen Centre", location.getState().name());
        assertEquals("Labs.", location.getState().description());
        assertEquals("You walked here (-5 Energy).", location.getState().arrivalMessage());
        assertEquals(LocationViewModel.VIEW_NAME, views.getState());
    }

    @Test
    void openingTheBuildingYouAreInDoesNotMentionAWalk() {
        presenter.prepareSuccessView(new NavigateOutputData("bahen", "Bahen Centre", "Labs.",
                0, 95, 100, 50, 50, GameStatus.IN_PROGRESS));

        assertEquals("You are already here.", location.getState().arrivalMessage());
        assertEquals(LocationViewModel.VIEW_NAME, views.getState());
    }

    @Test
    void collapsingOnTheWayShowsTheLoseScreen() {
        presenter.prepareSuccessView(new NavigateOutputData("bahen", "Bahen Centre", "Labs.",
                5, 0, 100, 50, 50, GameStatus.LOST));

        assertFalse(result.getState().isWon());
        assertEquals(ResultState.STAT_ZERO_TEXT, result.getState().getMessage());
        assertTrue(result.getState().getLastEvent().contains("Bahen Centre"));
        assertEquals(result.getViewName(), views.getState());
    }

    @Test
    void theMapStateCopiesEveryBuilding() {
        presenter.prepareMapView(new MapOutputData("residence", 5, List.of(
                new MapOutputData.Building("residence", "Residence", null),
                new MapOutputData.Building("exam_hall", "Exam Hall", "Closed today."))));

        MapState state = map.getState();
        assertEquals("residence", state.currentLocationId());
        assertEquals(5, state.travelEnergyCost());
        assertTrue(state.buildings().get(0).isOpen());
        assertEquals("Closed today.", state.buildings().get(1).closedReason());
        assertEquals(List.of("state"), mapEvents);
    }

    @Test
    void aRefusedWalkFiresAnErrorAndKeepsTheMap() {
        presenter.prepareMapView(new MapOutputData("residence", 5, List.of(
                new MapOutputData.Building("residence", "Residence", null))));

        presenter.prepareFailView("You're too tired.");

        assertEquals("You're too tired.", map.getState().errorMessage());
        assertEquals(1, map.getState().buildings().size());
        assertEquals(List.of("state", "error"), mapEvents);
    }
}
