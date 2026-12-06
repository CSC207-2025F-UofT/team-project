package use_case.navigate;

import entity.GameState;
import entity.Location;
import entity.Weather;
import entity.WeatherCondition;
import org.junit.jupiter.api.Test;
import use_case.GameStateDataAccessInterface;
import use_case.LocationDataAccessInterface;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Walking around campus when the weather is bad (Story 9). */
class NavigateInWeatherTest {

    private static final Location RESIDENCE = new Location("residence", "Residence", "Home.",
            Set.of(), false, List.of(), List.of());
    private static final Location FOOD_TRUCKS = new Location("food_trucks", "Food Trucks", "Lunch.",
            Set.of(), true, List.of(), List.of());

    private static class FakeGameState implements GameStateDataAccessInterface {
        private GameState game;

        @Override
        public void saveGameState(GameState gameState) {
            game = gameState;
        }

        @Override
        public GameState getGameState() {
            return game;
        }
    }

    private static class FakeLocations implements LocationDataAccessInterface {
        @Override
        public Location getLocation(String locationId) {
            for (Location location : getAllLocations()) {
                if (location.getId().equals(locationId)) {
                    return location;
                }
            }
            return null;
        }

        @Override
        public List<Location> getAllLocations() {
            return List.of(RESIDENCE, FOOD_TRUCKS);
        }
    }

    private static class FakePresenter implements NavigateOutputBoundary {
        private NavigateOutputData success;
        private MapOutputData map;
        private final List<String> errors = new ArrayList<String>();

        @Override
        public void prepareSuccessView(NavigateOutputData outputData) {
            success = outputData;
        }

        @Override
        public void prepareMapView(MapOutputData outputData) {
            map = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            errors.add(errorMessage);
        }
    }

    private final FakeGameState gameState = new FakeGameState();
    private final FakePresenter presenter = new FakePresenter();
    private final NavigateInteractor interactor =
            new NavigateInteractor(gameState, new FakeLocations(), presenter, null);

    private void startIn(WeatherCondition condition) {
        GameState game = GameState.startNew();
        game.setForecast(Collections.nCopies(GameState.TOTAL_DAYS, Weather.of(condition, -5, 2)));
        gameState.game = game;
    }

    @Test
    void walkingInTheRainCostsMoreEnergy() {
        startIn(WeatherCondition.RAIN);

        interactor.execute(new NavigateInputData("food_trucks"));

        assertEquals(6, presenter.success.energySpent());
        assertEquals(94, gameState.game.getPlayer().getEnergy());
    }

    @Test
    void theFoodTrucksAreClosedInSnowAndTheWalkIsFree() {
        startIn(WeatherCondition.SNOW);

        interactor.execute(new NavigateInputData("food_trucks"));

        assertNull(presenter.success);
        assertEquals(List.of("Food Trucks is closed today because of the weather (snow)."), presenter.errors);
        assertEquals(100, gameState.game.getPlayer().getEnergy());
        assertEquals("residence", gameState.game.getCurrentLocationId());
    }

    @Test
    void theMapShowsTheWeatherClosureAndTodaysWalkingCost() {
        startIn(WeatherCondition.SNOW);

        interactor.showMap();

        assertEquals(8, presenter.map.travelEnergyCost());
        assertTrue(presenter.map.buildings().get(0).isOpen());
        assertFalse(presenter.map.buildings().get(1).isOpen());
    }
}
