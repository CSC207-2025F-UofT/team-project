package view;

import javax.swing.JViewport;
import javax.swing.SwingUtilities;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.Point;

/**
 * Strategy: a concrete Swing {@link LayoutManager} that lays out equal-width cells of any height
 * in columns, like a pinboard. The first cells start a row along the top; each later cell goes
 * under the end of the shortest column, so cells sit just below the one above them.
 *
 * <p>As many columns are used as fit with at least a minimum gap. The spare width is shared
 * equally between the gaps, the outer edges included, so the gaps grow as the window widens
 * until one more column fits.
 *
 * <p>Inside a scroll pane the columns follow the viewport's width, not the panel's preferred
 * width, so the grid gets narrower with the window instead of scrolling sideways.
 */
final class MasonryLayout implements LayoutManager {
    private final int cellWidth;
    private final int minGap;
    private final int cellGap;
    // The height the cells needed at the last layout, to notice when it changes.
    private int lastContentHeight = -1;

    /**
     * @param cellWidth the width of every cell
     * @param minGap the smallest gap between columns, and between a column and the edge
     * @param cellGap the vertical gap between a cell and the one below it
     */
    MasonryLayout(int cellWidth, int minGap, int cellGap) {
        this.cellWidth = cellWidth;
        this.minGap = minGap;
        this.cellGap = cellGap;
    }

    /**
     * How many columns fit in the given width, keeping at least {@code minGap} between columns
     * and at both edges. Always at least one.
     */
    static int columnsFor(int width, int cellWidth, int minGap) {
        // n columns need n * cellWidth + (n + 1) * minGap.
        return Math.max(1, (width - minGap) / (cellWidth + minGap));
    }

    /** The equal gap between columns, and at both edges, for the given width. */
    static int gapFor(int width, int columns, int cellWidth) {
        return Math.max(0, (width - columns * cellWidth) / (columns + 1));
    }

    /**
     * Places cells of the given heights, in order, each under the shortest column; the
     * leftmost column wins a tie, so the first cells fill the top row from the left.
     *
     * @param heights the cells' heights, in order
     * @param columns how many columns there are
     * @param cellGap the vertical gap between a cell and the one below it
     * @return for each cell, its column in {@code x} and its top in {@code y}
     */
    static Point[] arrange(int[] heights, int columns, int cellGap) {
        int[] columnEnds = new int[columns];
        Point[] places = new Point[heights.length];
        for (int index = 0; index < heights.length; index++) {
            int column = 0;
            for (int candidate = 1; candidate < columns; candidate++) {
                if (columnEnds[candidate] < columnEnds[column]) {
                    column = candidate;
                }
            }
            places[index] = new Point(column, columnEnds[column]);
            columnEnds[column] += heights[index] + cellGap;
        }
        return places;
    }

    /** The height of the tallest column, without a gap below its last cell. */
    static int contentHeight(int[] heights, Point[] places) {
        int bottom = 0;
        for (int index = 0; index < heights.length; index++) {
            bottom = Math.max(bottom, places[index].y + heights[index]);
        }
        return bottom;
    }

    @Override
    public void addLayoutComponent(String name, Component component) {
    }

    @Override
    public void removeLayoutComponent(Component component) {
    }

    @Override
    public Dimension preferredLayoutSize(Container parent) {
        Insets insets = parent.getInsets();
        int minWidth = cellWidth + 2 * minGap;
        int width = Math.max(contentWidth(parent), minWidth);
        // Only one column's width is asked for, so that a scroll pane can shrink the grid back
        // to its visible width when the window narrows; the height is for the actual width.
        return new Dimension(minWidth + insets.left + insets.right,
                contentHeight(parent, width) + insets.top + insets.bottom);
    }

    @Override
    public Dimension minimumLayoutSize(Container parent) {
        Insets insets = parent.getInsets();
        return new Dimension(cellWidth + 2 * minGap + insets.left + insets.right,
                insets.top + insets.bottom);
    }

    @Override
    public void layoutContainer(Container parent) {
        Insets insets = parent.getInsets();
        int width = parent.getWidth() - insets.left - insets.right;
        int columns = columnsFor(width, cellWidth, minGap);
        int gap = gapFor(width, columns, cellWidth);
        // Rounding leaves a few pixels over; split them so both edges stay equal.
        int left = insets.left + gap + (width - columns * cellWidth - (columns + 1) * gap) / 2;

        Component[] cells = visibleCells(parent);
        int[] heights = heightsOf(cells);
        Point[] places = arrange(heights, columns, cellGap);
        for (int index = 0; index < cells.length; index++) {
            cells[index].setBounds(left + places[index].x * (cellWidth + gap),
                    insets.top + places[index].y, cellWidth, heights[index]);
        }

        // The scroll pane asked for the preferred size before the new width, or a cell's new
        // height, was known, so when the content height changes ask it to measure again.
        int contentHeight = contentHeight(heights, places);
        if (contentHeight != lastContentHeight) {
            lastContentHeight = contentHeight;
            SwingUtilities.invokeLater(parent::revalidate);
        }
    }

    /** The height the visible cells need when laid out in the given width. */
    private int contentHeight(Container parent, int width) {
        int[] heights = heightsOf(visibleCells(parent));
        return contentHeight(heights, arrange(heights, columnsFor(width, cellWidth, minGap),
                cellGap));
    }

    private static Component[] visibleCells(Container parent) {
        int count = 0;
        Component[] all = parent.getComponents();
        Component[] visible = new Component[all.length];
        for (Component component : all) {
            if (component.isVisible()) {
                visible[count++] = component;
            }
        }
        Component[] result = new Component[count];
        System.arraycopy(visible, 0, result, 0, count);
        return result;
    }

    private static int[] heightsOf(Component[] cells) {
        int[] heights = new int[cells.length];
        for (int index = 0; index < cells.length; index++) {
            heights[index] = cells[index].getPreferredSize().height;
        }
        return heights;
    }

    /** The width to fill: the scroll pane's visible width if inside one, else the panel's. */
    private static int contentWidth(Container parent) {
        Insets insets = parent.getInsets();
        Component viewport = SwingUtilities.getAncestorOfClass(JViewport.class, parent);
        int width = viewport != null ? viewport.getWidth() : parent.getWidth();
        return width - insets.left - insets.right;
    }
}
