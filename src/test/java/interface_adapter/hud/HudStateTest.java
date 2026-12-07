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

    private static HudState withStats(int energy, int sanity, int academicSurvival) {
        HudState state = new HudState();
        state.setEnergy(energy);
        state.setSanity(sanity);
        state.setAcademicSurvival(academicSurvival);
        return state;
    }

    @Test
    void thePlayerIsCheerfulWhenEverythingIsGoingWell() {
        assertEquals(Mood.CHEERFUL, withStats(90, 80, 60).getMood());
        assertEquals("I've got this.", withStats(90, 80, 60).getThought());
    }

    @Test
    void thePlayerIsOkayAtTheStartOfTheWeek() {
        // A new game starts with Academic Survival at 50, which is not a pass yet.
        assertEquals(Mood.OKAY, withStats(100, 100, 50).getMood());
        assertEquals("One thing at a time.", withStats(100, 100, 50).getThought());
    }

    @Test
    void aStatThatIsNearlyGoneDecidesTheMood() {
        assertEquals(Mood.WORN_OUT, withStats(30, 80, 70).getMood());
        assertEquals(Mood.FRAZZLED, withStats(80, 30, 70).getMood());
        assertEquals(Mood.WORRIED, withStats(80, 80, 30).getMood());
        // One point above the line is not low yet.
        assertEquals(Mood.CHEERFUL, withStats(80, 80, 60).getMood());
        assertEquals(Mood.OKAY, withStats(31, 80, 70).getMood());
    }

    @Test
    void whenSeveralStatsAreLowTheLowestOneWins() {
        assertEquals(Mood.FRAZZLED, withStats(25, 10, 20).getMood());
        assertEquals(Mood.WORRIED, withStats(25, 20, 5).getMood());
        assertEquals("I really have to study.", withStats(25, 20, 5).getThought());
    }
}
