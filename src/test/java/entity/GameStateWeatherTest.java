package entity;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** How the week's weather changes the game (Story 9). */
class GameStateWeatherTest {

    private static final Location FOOD_TRUCKS = new Location("food_trucks", "Food Trucks", "Lunch.",
            Set.of(), true, List.of(), List.of());
    private static final Location EXAM_HALL = new Location("exam_hall", "Exam Hall", "Desks.",
            Set.of(3, 6), true, List.of(), List.of());

    /** A week where every day has the same weather. */
    private static List<Weather> week(WeatherCondition condition) {
        List<Weather> forecast = new ArrayList<Weather>();
        for (int i = 0; i < GameState.TOTAL_DAYS; i++) {
            forecast.add(Weather.of(condition, 0, 5));
        }
        return forecast;
    }

    private static GameState gameWith(List<Weather> forecast) {
        GameState game = GameState.startNew();
        game.setForecast(forecast);
        return game;
    }

    @Test
    void walkingCostScalesWithTheWeather() {
        assertEquals(5, gameWith(week(WeatherCondition.CLEAR)).travelEnergyCost());
        assertEquals(5, gameWith(week(WeatherCondition.CLOUDY)).travelEnergyCost());
        assertEquals(6, gameWith(week(WeatherCondition.RAIN)).travelEnergyCost());
        assertEquals(8, gameWith(week(WeatherCondition.SNOW)).travelEnergyCost());
        assertEquals(8, gameWith(week(WeatherCondition.EXTREME_TEMP)).travelEnergyCost());
    }

    @Test
    void aGameWithNoForecastPlaysLikeANormalDay() {
        GameState game = GameState.startNew();

        assertNull(game.getWeatherToday());
        assertEquals(GameState.BASE_TRAVEL_ENERGY, game.travelEnergyCost());
        assertNull(game.closedReason(FOOD_TRUCKS));
        assertEquals(1.0, game.effectiveDifficulty("race"));
    }

    @Test
    void snowClosesTheFoodTrucksWithAReason() {
        String reason = gameWith(week(WeatherCondition.SNOW)).closedReason(FOOD_TRUCKS);

        assertEquals("Food Trucks is closed today because of the weather (snow).", reason);
    }

    @Test
    void theFoodTrucksAreOpenInRain() {
        assertNull(gameWith(week(WeatherCondition.RAIN)).closedReason(FOOD_TRUCKS));
    }

    @Test
    void openDaysAreCheckedBeforeTheWeather() {
        String reason = gameWith(week(WeatherCondition.SNOW)).closedReason(EXAM_HALL);

        assertTrue(reason.contains("only open on Days 3 and 6"));
    }

    @Test
    void eachDayUsesItsOwnForecast() {
        List<Weather> forecast = week(WeatherCondition.CLEAR);
        forecast.set(1, Weather.of(WeatherCondition.SNOW, -8, -2));
        GameState game = gameWith(forecast);

        assertEquals(WeatherCondition.CLEAR, game.getWeatherToday().getCondition());
        game.startNextDay();
        assertEquals(2, game.getDay());
        assertEquals(WeatherCondition.SNOW, game.getWeatherToday().getCondition());
        assertEquals(8, game.travelEnergyCost());
    }

    @Test
    void difficultyComesFromTheWeather() {
        assertEquals(0.9, gameWith(week(WeatherCondition.CLEAR)).effectiveDifficulty("race"));
        assertEquals(1.3, gameWith(week(WeatherCondition.SNOW)).effectiveDifficulty("race"));
    }

    @Test
    void theTranscriptRemembersEachDaysWeather() {
        GameState game = gameWith(week(WeatherCondition.RAIN));
        game.startNextDay();
        assertEquals("Rain, 0 to 5 °C", game.getDaySummaries().get(0).weather());

        // A game from before Story 9 has no forecast, so the day gets a dash.
        GameState oldGame = GameState.startNew();
        oldGame.startNextDay();
        assertEquals(DaySummary.UNKNOWN_WEATHER, oldGame.getDaySummaries().get(0).weather());
    }
}
