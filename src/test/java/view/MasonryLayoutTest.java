package view;

import org.junit.jupiter.api.Test;

import java.awt.Point;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MasonryLayoutTest {
    private static final int CELL = 244;
    private static final int MIN_GAP = 12;
    private static final int GAP = 16;

    @Test
    void firstCellsStartARowAlongTheTop() {
        Point[] places = MasonryLayout.arrange(new int[] {300, 200, 400}, 3, GAP);

        assertArrayEquals(new Point[] {new Point(0, 0), new Point(1, 0), new Point(2, 0)},
                places);
    }

    @Test
    void laterCellGoesUnderTheShortestColumn() {
        // Column 1 ends first (at 200 + 16), so the fourth cell goes there.
        Point[] places = MasonryLayout.arrange(new int[] {300, 200, 400, 250}, 3, GAP);

        assertEquals(new Point(1, 216), places[3]);
    }

    @Test
    void cellsStackJustBelowTheCellAbove() {
        Point[] places = MasonryLayout.arrange(new int[] {300, 200, 400, 250, 100}, 3, GAP);

        // Fifth cell: column 0 ends at 316, column 1 at 216 + 250 + 16 = 482, column 2 at 416.
        assertEquals(new Point(0, 316), places[4]);
    }

    @Test
    void tieGoesToTheLeftmostColumn() {
        Point[] places = MasonryLayout.arrange(new int[] {200, 200, 100}, 2, GAP);

        assertEquals(new Point(0, 216), places[2]);
    }

    @Test
    void oneColumnStacksEveryCell() {
        Point[] places = MasonryLayout.arrange(new int[] {100, 100, 100}, 1, GAP);

        assertArrayEquals(new Point[] {new Point(0, 0), new Point(0, 116), new Point(0, 232)},
                places);
    }

    @Test
    void contentHeightIsTheTallestColumnWithoutATrailingGap() {
        int[] heights = {300, 200, 400, 250};
        Point[] places = MasonryLayout.arrange(heights, 3, GAP);

        // Column 1: 200 + 16 + 250 = 466; column 2: 400.
        assertEquals(466, MasonryLayout.contentHeight(heights, places));
    }

    @Test
    void noCellsNeedNoHeight() {
        assertEquals(0, MasonryLayout.contentHeight(new int[0], MasonryLayout.arrange(
                new int[0], 3, GAP)));
    }

    @Test
    void fitsAsManyColumnsAsLeaveTheMinimumGap() {
        // 4 columns need 4 * 244 + 5 * 12 = 1036.
        assertEquals(4, MasonryLayout.columnsFor(1036, CELL, MIN_GAP));
        assertEquals(3, MasonryLayout.columnsFor(1035, CELL, MIN_GAP));
    }

    @Test
    void alwaysAtLeastOneColumn() {
        assertEquals(1, MasonryLayout.columnsFor(100, CELL, MIN_GAP));
        assertEquals(1, MasonryLayout.columnsFor(0, CELL, MIN_GAP));
    }

    @Test
    void spareWidthIsSharedEquallyBetweenGapsAndEdges() {
        // 1200 - 4 * 244 = 224 spare, over 5 gaps.
        assertEquals(44, MasonryLayout.gapFor(1200, 4, CELL));
    }

    @Test
    void gapGrowsWithWidthUntilTheNextColumnFits() {
        assertTrue(MasonryLayout.gapFor(1250, 4, CELL) > MasonryLayout.gapFor(1100, 4, CELL));
        // 5 columns need 5 * 244 + 6 * 12 = 1292.
        assertEquals(5, MasonryLayout.columnsFor(1292, CELL, MIN_GAP));
        assertEquals(MIN_GAP, MasonryLayout.gapFor(1292, 5, CELL));
    }

    @Test
    void gapIsNeverNegative() {
        assertEquals(0, MasonryLayout.gapFor(100, 1, CELL));
    }
}
