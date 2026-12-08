package data_access;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import entity.Weather;
import entity.WeatherCondition;

/**
 * Turns a game's forecast into the text stored in game_saves.forecast_json
 * and back, so a loaded game has exactly the weather it was saved with.
 *
 * The text is a JSON array, today first:
 * [{"condition": "RAIN", "low": 3.1, "high": 11.0}, ...]
 */
final class ForecastJson {

    private static final Logger LOGGER = Logger.getLogger(ForecastJson.class.getName());

    private ForecastJson() {
    }

    static String write(List<Weather> forecast) {
        JSONArray days = new JSONArray();
        for (Weather weather : forecast) {
            JSONObject day = new JSONObject();
            day.put("condition", weather.getCondition().name());
            day.put("low", weather.getLowC());
            day.put("high", weather.getHighC());
            days.put(day);
        }
        return days.toString();
    }

    /**
     * @return the forecast, or an empty list if there is none (a game saved
     *         before Story 9) or it can't be read. A game with no weather
     *         still loads and plays like a normal cloudy week.
     */
    static List<Weather> read(String json) {
        List<Weather> forecast = new ArrayList<Weather>();
        if (json == null || json.isBlank()) {
            return forecast;
        }
        try {
            JSONArray days = new JSONArray(json);
            for (int i = 0; i < days.length(); i++) {
                JSONObject day = days.getJSONObject(i);
                forecast.add(Weather.of(WeatherCondition.valueOf(day.getString("condition")),
                        day.getDouble("low"), day.getDouble("high")));
            }
            return forecast;
        } catch (JSONException | IllegalArgumentException ex) {
            LOGGER.log(Level.WARNING, "Ignoring a saved forecast that can't be read", ex);
            return new ArrayList<Weather>();
        }
    }
}
