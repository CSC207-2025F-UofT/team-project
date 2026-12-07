package view;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.function.ToIntFunction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductCardTitleTest {
    // Every character is 1 unit wide, so widths are easy to count.
    private static final ToIntFunction<String> ONE_PER_CHAR = String::length;

    @Test
    void shortTitleStaysOnOneLine() {
        assertEquals(Collections.singletonList("Leather loafers"),
                ProductCardPanel.wrapTitle("Leather loafers", ONE_PER_CHAR, 20, 2));
    }

    @Test
    void longerTitleBreaksBetweenWords() {
        assertEquals(Arrays.asList("Relaxed linen", "shirt in sand"),
                ProductCardPanel.wrapTitle("Relaxed linen shirt in sand", ONE_PER_CHAR, 14, 2));
    }

    @Test
    void titleTooLongForTwoLinesEndsWithEllipsis() {
        assertEquals(Arrays.asList("Oversized wool", "blend coat..."),
                ProductCardPanel.wrapTitle("Oversized wool blend coat with notch lapels",
                        ONE_PER_CHAR, 14, 2));
    }

    @Test
    void everyLineFitsTheWidth() {
        for (String line : ProductCardPanel.wrapTitle(
                "An extremely long product title that keeps going and going", ONE_PER_CHAR, 12, 2)) {
            assertTrue(line.length() <= 12, line);
        }
    }

    @Test
    void singleOverlongWordIsBrokenMidWord() {
        assertEquals(Arrays.asList("Supercalifra", "gilistic"),
                ProductCardPanel.wrapTitle("Supercalifragilistic", ONE_PER_CHAR, 12, 2));
    }

    @Test
    void extraSpacesAreCollapsed() {
        assertEquals(Collections.singletonList("Linen shirt"),
                ProductCardPanel.wrapTitle("  Linen    shirt ", ONE_PER_CHAR, 20, 2));
    }

    @Test
    void blankTitleHasNoLines() {
        assertEquals(Collections.emptyList(),
                ProductCardPanel.wrapTitle("   ", ONE_PER_CHAR, 20, 2));
    }
}
