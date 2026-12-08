package use_case.new_game;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import entity.GameState;
import entity.Player;
import entity.Weather;
import use_case.GameStateDataAccessInterface;
import use_case.WeatherDataAccessInterface;
import use_case.WeatherUnavailableException;

/**
 * Starts a new game: creates it, gives it the week's weather, stores it as
 * the current game, and hands its starting stats to the presenter.
 *
 * The weather comes from the real forecast (Story 9). If that fails, the
 * fallback weather is used instead and the player is told, so a new game
 * always starts.
 */
public class NewGameInteractor implements NewGameInputBoundary {

    /** What the player is told when the real forecast could not be fetched. */
    public static final String FALLBACK_NOTICE =
            "Couldn't get the real Toronto weather, so this week's weather is made up.";

    private static final Logger LOGGER = Logger.getLogger(NewGameInteractor.class.getName());

    private final GameStateDataAccessInterface gameStateDataAccess;
    private final NewGameOutputBoundary presenter;
    private final WeatherDataAccessInterface weather;
    private final WeatherDataAccessInterface fallbackWeather;

    /** A new game with no weather (every day behaves like a normal cloudy day). */
    public NewGameInteractor(GameStateDataAccessInterface gameStateDataAccess,
                             NewGameOutputBoundary presenter) {
        this(gameStateDataAccess, presenter, null, null);
    }

    /**
     * @param weather         the real forecast (Open-Meteo in the game)
     * @param fallbackWeather used when the real one fails; it should never fail itself
     */
    public NewGameInteractor(GameStateDataAccessInterface gameStateDataAccess,
                             NewGameOutputBoundary presenter,
                             WeatherDataAccessInterface weather,
                             WeatherDataAccessInterface fallbackWeather) {
        this.gameStateDataAccess = gameStateDataAccess;
        this.presenter = presenter;
        this.weather = weather;
        this.fallbackWeather = fallbackWeather;
    }

    @Override
    public void execute(NewGameInputData inputData) {
        GameState gameState = GameState.startNew();

        String weatherNotice = null;
        List<Weather> forecast = fetch(weather);
        if (forecast == null && weather != null) {
            forecast = fetch(fallbackWeather);
            weatherNotice = FALLBACK_NOTICE;
        }
        gameState.setForecast(forecast);
        gameStateDataAccess.saveGameState(gameState);

        Player player = gameState.getPlayer();
        NewGameOutputData outputData = new NewGameOutputData(
                gameState.getDay(),
                GameState.TOTAL_DAYS,
                player.getEnergy(),
                player.getSanity(),
                player.getAcademicSurvival(),
                player.getMoney(),
                gameState.getRemainingTimeBlocks(),
                describe(gameState.getForecast()),
                weatherNotice);
        presenter.prepareSuccessView(outputData);
    }

    /**
     * @return a full week from this source, or null if there is no source,
     *         it failed, or it did not cover every day
     */
    private List<Weather> fetch(WeatherDataAccessInterface source) {
        if (source == null) {
            return null;
        }
        try {
            List<Weather> forecast = source.getForecast(GameState.TOTAL_DAYS);
            if (forecast == null || forecast.size() < GameState.TOTAL_DAYS) {
                LOGGER.log(Level.INFO, "The forecast did not cover the whole week.");
                return null;
            }
            return forecast.subList(0, GameState.TOTAL_DAYS);
        } catch (WeatherUnavailableException ex) {
            LOGGER.log(Level.INFO, "Using fallback weather: {0}", ex.getMessage());
            return null;
        }
    }

    private static List<String> describe(List<Weather> forecast) {
        List<String> descriptions = new ArrayList<String>();
        for (Weather day : forecast) {
            descriptions.add(day.describe());
        }
        return descriptions;
    }
}
