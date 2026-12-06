package interface_adapter.hud;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HudStateTest {

    @Test
    void showsTheWeatherForTheCurrentDay() {
        HudState state = new HudState();
        state.setForecast(List.of("Clear, 1 to 6 °C", "Snow, -8 to -2 °C"));

        state.setDay(1);
        assertEquals("Clear, 1 to 6 °C", state.getTodayWeather());
        state.setDay(2);
        assertEquals("Snow, -8 to -2 °C", state.getTodayWeather());
    }

    @Test
    void showsADashWhenThereIsNoWeatherForTheDay() {
        HudState state = new HudState();
        state.setDay(1);
        assertEquals(HudState.NO_WEATHER, state.getTodayWeather());

        state.setForecast(List.of("Clear, 1 to 6 °C"));
        state.setDay(3);
        assertEquals(HudState.NO_WEATHER, state.getTodayWeather());
    }

    @Test
    void aCopyKeepsTheForecastAndNotice() {
        HudState state = new HudState();
        state.setForecast(List.of("Rain, 3 to 11 °C"));
        state.setWeatherNotice("made up");

        HudState copy = new HudState(state);

        assertEquals(List.of("Rain, 3 to 11 °C"), copy.getForecast());
        assertEquals("made up", copy.getWeatherNotice());
    }
}
