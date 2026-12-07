package interface_adapter.hud;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** The shortcuts presenters use to refresh the stats panel. */
class HudViewModelTest {

    private HudViewModel hud;
    private final List<PropertyChangeEvent> events = new ArrayList<PropertyChangeEvent>();

    @BeforeEach
    void setUp() {
        hud = new HudViewModel();
        HudState day3 = new HudState();
        day3.setDay(3);
        day3.setTotalDays(7);
        day3.setRemainingTimeBlocks(2);
        day3.setForecast(List.of("Clear", "Rain", "Snow"));
        hud.setState(day3);
        hud.addPropertyChangeListener(new PropertyChangeListener() {
            @Override
            public void propertyChange(PropertyChangeEvent evt) {
                events.add(evt);
            }
        });
    }

    @Test
    void showingTheStatsKeepsTheDayAndTheWeather() {
        hud.showStats(90, 80, 70, 60);

        HudState state = hud.getState();
        assertEquals(90, state.getEnergy());
        assertEquals(80, state.getSanity());
        assertEquals(70, state.getAcademicSurvival());
        assertEquals(60, state.getMoney());
        assertEquals(3, state.getDay());
        assertEquals(2, state.getRemainingTimeBlocks());
        assertEquals("Snow", state.getTodayWeather());
        assertEquals(1, events.size());
    }

    @Test
    void showingTheStatsCanMoveTheDayOn() {
        hud.showStats(4, 3, 90, 80, 70, 60);

        HudState state = hud.getState();
        assertEquals(4, state.getDay());
        assertEquals(3, state.getRemainingTimeBlocks());
        assertEquals(7, state.getTotalDays());
        assertEquals(90, state.getEnergy());
        assertEquals(1, events.size());
    }

    @Test
    void anErrorIsFiredWithItsMessage() {
        hud.showError("Your inventory is full.");

        assertEquals(1, events.size());
        assertEquals(HudViewModel.ERROR_PROPERTY, events.get(0).getPropertyName());
        assertEquals("Your inventory is full.", events.get(0).getNewValue());
    }
}
