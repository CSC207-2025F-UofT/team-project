package view;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BrowseViewScrollTest {
    @Test
    void loadsWhenContentDoesNotFillTheScreen() {
        assertTrue(BrowseView.isNearEnd(0, 800, 800));
    }

    @Test
    void waitsWhileMoreThanOneAndAHalfScreensRemain() {
        assertFalse(BrowseView.isNearEnd(0, 800, 2001));
        assertTrue(BrowseView.isNearEnd(0, 800, 2000));
    }

    @Test
    void thresholdDoesNotGrowWithContentHeight() {
        assertFalse(BrowseView.isNearEnd(27000, 800, 36000));
        assertTrue(BrowseView.isNearEnd(34000, 800, 36000));
    }
}
