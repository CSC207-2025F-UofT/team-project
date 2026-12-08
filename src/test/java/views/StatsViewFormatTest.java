package views;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class StatsViewFormatTest {

    @Test
    void distanceIsShownInKilometres() {
        assertEquals("1.8 km", StatsView.formatDistance(1845).replace(',', '.'));
        assertEquals("0.0 km", StatsView.formatDistance(0).replace(',', '.'));
    }

    @Test
    void timeIsShownInMinutesThenHours() {
        assertEquals("20 min", StatsView.formatTime(20 * 60));
        assertEquals("1 h 5 min", StatsView.formatTime(65 * 60));
    }

    @Test
    void streakSaysDayOrDays() {
        assertEquals("1 day", StatsView.formatStreak(1));
        assertEquals("3 days", StatsView.formatStreak(3));
    }
}
