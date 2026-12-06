package use_case.new_game;

import entity.GameState;
import entity.Weather;
import entity.WeatherCondition;
import org.junit.jupiter.api.Test;
import use_case.GameStateDataAccessInterface;
import use_case.WeatherDataAccessInterface;
import use_case.WeatherUnavailableException;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NewGameInteractorTest {

    /** Fake DAO: records what the interactor saved. */
    private static class FakeGameStateDataAccess implements GameStateDataAccessInterface {
        private GameState saved;

        @Override
        public void saveGameState(GameState gameState) {
            saved = gameState;
        }

        @Override
        public GameState getGameState() {
            return saved;
        }
    }

    /** Fake presenter: records the output data it was given. */
    private static class FakePresenter implements NewGameOutputBoundary {
        private NewGameOutputData received;

        @Override
        public void prepareSuccessView(NewGameOutputData outputData) {
            received = outputData;
        }
    }

    @Test
    void executeSavesNewGameAndPresentsStartingStats() {
        FakeGameStateDataAccess dataAccess = new FakeGameStateDataAccess();
        FakePresenter presenter = new FakePresenter();
        NewGameInteractor interactor = new NewGameInteractor(dataAccess, presenter);

        interactor.execute(new NewGameInputData());

        GameState saved = dataAccess.getGameState();
        assertNotNull(saved);
        assertEquals(1, saved.getDay());
        assertEquals(GameState.START_LOCATION_ID, saved.getCurrentLocationId());

        NewGameOutputData output = presenter.received;
        assertNotNull(output);
        assertEquals(1, output.getDay());
        assertEquals(GameState.TOTAL_DAYS, output.getTotalDays());
        assertEquals(100, output.getEnergy());
        assertEquals(100, output.getSanity());
        assertEquals(50, output.getAcademicSurvival());
        assertEquals(50, output.getMoney());
    }

    @Test
    void executeReplacesAnExistingGame() {
        FakeGameStateDataAccess dataAccess = new FakeGameStateDataAccess();
        NewGameInteractor interactor = new NewGameInteractor(dataAccess, new FakePresenter());

        interactor.execute(new NewGameInputData());
        GameState first = dataAccess.getGameState();
        interactor.execute(new NewGameInputData());

        assertNotSame(first, dataAccess.getGameState());
    }

    /** Fake weather: a week of one condition, or a failure. */
    private static class FakeWeather implements WeatherDataAccessInterface {
        private final WeatherCondition condition;
        private final int days;
        private final boolean fail;
        private int calls;

        FakeWeather(WeatherCondition condition, int days, boolean fail) {
            this.condition = condition;
            this.days = days;
            this.fail = fail;
        }

        static FakeWeather week(WeatherCondition condition) {
            return new FakeWeather(condition, GameState.TOTAL_DAYS, false);
        }

        static FakeWeather failing() {
            return new FakeWeather(null, 0, true);
        }

        @Override
        public List<Weather> getForecast(int requestedDays) throws WeatherUnavailableException {
            calls++;
            if (fail) {
                throw new WeatherUnavailableException("no internet");
            }
            List<Weather> forecast = new ArrayList<Weather>();
            for (int i = 0; i < days; i++) {
                forecast.add(Weather.of(condition, 1, 6));
            }
            return forecast;
        }
    }

    @Test
    void aNewGameGetsTheRealForecast() {
        FakeGameStateDataAccess dataAccess = new FakeGameStateDataAccess();
        FakePresenter presenter = new FakePresenter();
        FakeWeather fallback = FakeWeather.week(WeatherCondition.CLEAR);
        NewGameInteractor interactor = new NewGameInteractor(dataAccess, presenter,
                FakeWeather.week(WeatherCondition.RAIN), fallback);

        interactor.execute(new NewGameInputData());

        GameState saved = dataAccess.getGameState();
        assertEquals(GameState.TOTAL_DAYS, saved.getForecast().size());
        assertEquals(WeatherCondition.RAIN, saved.getWeatherToday().getCondition());
        assertEquals(0, fallback.calls);
        assertEquals(GameState.TOTAL_DAYS, presenter.received.getForecast().size());
        assertEquals("Rain, 1 to 6 °C", presenter.received.getForecast().get(0));
        assertNull(presenter.received.getWeatherNotice());
    }

    @Test
    void whenTheForecastFailsTheFallbackIsUsedAndThePlayerIsTold() {
        FakeGameStateDataAccess dataAccess = new FakeGameStateDataAccess();
        FakePresenter presenter = new FakePresenter();
        NewGameInteractor interactor = new NewGameInteractor(dataAccess, presenter,
                FakeWeather.failing(), FakeWeather.week(WeatherCondition.SNOW));

        interactor.execute(new NewGameInputData());

        assertEquals(WeatherCondition.SNOW, dataAccess.getGameState().getWeatherToday().getCondition());
        assertEquals(NewGameInteractor.FALLBACK_NOTICE, presenter.received.getWeatherNotice());
    }

    @Test
    void aForecastThatIsTooShortIsNotUsed() {
        FakeGameStateDataAccess dataAccess = new FakeGameStateDataAccess();
        FakePresenter presenter = new FakePresenter();
        NewGameInteractor interactor = new NewGameInteractor(dataAccess, presenter,
                new FakeWeather(WeatherCondition.RAIN, 3, false), FakeWeather.week(WeatherCondition.CLEAR));

        interactor.execute(new NewGameInputData());

        assertEquals(WeatherCondition.CLEAR, dataAccess.getGameState().getWeatherToday().getCondition());
        assertEquals(NewGameInteractor.FALLBACK_NOTICE, presenter.received.getWeatherNotice());
    }

    @Test
    void withoutAWeatherSourceTheGameHasNoWeatherAndNoNotice() {
        FakeGameStateDataAccess dataAccess = new FakeGameStateDataAccess();
        FakePresenter presenter = new FakePresenter();

        new NewGameInteractor(dataAccess, presenter).execute(new NewGameInputData());

        assertTrue(dataAccess.getGameState().getForecast().isEmpty());
        assertTrue(presenter.received.getForecast().isEmpty());
        assertNull(presenter.received.getWeatherNotice());
    }
}
