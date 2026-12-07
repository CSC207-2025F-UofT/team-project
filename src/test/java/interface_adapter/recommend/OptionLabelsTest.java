package interface_adapter.recommend;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OptionLabelsTest {

    @Test
    void timeCodesGetReadableLabels() {
        assertEquals("Under 10 min", OptionLabels.label("under_10_minutes"));
        assertEquals("Under 30 min", OptionLabels.label("under_30_minutes"));
        assertEquals("Under 1 hour", OptionLabels.label("under_60_minutes"));
        assertEquals("Over 1 hour", OptionLabels.label("over_60_minutes"));
    }

    @Test
    void budgetCodesGetReadableLabels() {
        assertEquals("Free", OptionLabels.label("free"));
        assertEquals("Under $20", OptionLabels.label("less_than_twenty"));
        assertEquals("Under $50", OptionLabels.label("less_than_fifty"));
        assertEquals("Over $50", OptionLabels.label("over_fifty"));
    }

    @Test
    void unknownCodeIsReturnedUnchanged() {
        assertEquals("indoor", OptionLabels.label("indoor"));
        assertEquals("mystery_budget", OptionLabels.label("mystery_budget"));
    }
}