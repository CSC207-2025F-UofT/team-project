package interface_adapter;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TimeFormatterTest {

    @Test
    void format_underOneMinute() {
        assertEquals("14.23", TimeFormatter.format(14230));
        assertEquals("0.05", TimeFormatter.format(59));   // truncates, does not round
    }

    @Test
    void format_overOneMinute() {
        assertEquals("1:23.45", TimeFormatter.format(83456));
        assertEquals("5:02.07", TimeFormatter.format(302070));
    }
}
