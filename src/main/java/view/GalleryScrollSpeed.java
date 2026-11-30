package view;

import javax.swing.JScrollBar;
import javax.swing.JScrollPane;

/**
 * Use Case 3 (Browse and Filter Pets): makes the gallery's scroll panes (the card grid, the filter panel and the
 * detail page) move at a comfortable speed. Only {@link GalleryView} and {@link PetDetailView} use it.
 * Swing scrolls a panel that has no scrolling hints by one pixel for each step of the mouse wheel, which feels
 * stuck on a long list of cards.
 */
final class GalleryScrollSpeed {
    /** Pixels moved for one step of the mouse wheel or one click on a scroll bar arrow. */
    static final int UNIT_INCREMENT = 32;
    /** Pixels moved by a click in the scroll bar track or the Page Down key. */
    static final int BLOCK_INCREMENT = 320;

    private GalleryScrollSpeed() {
    }

    /**
     * Sets the scroll steps of both bars of a scroll pane.
     *
     * @param pane the scroll pane to speed up
     */
    static void apply(JScrollPane pane) {
        final JScrollBar vertical = pane.getVerticalScrollBar();
        vertical.setUnitIncrement(UNIT_INCREMENT);
        vertical.setBlockIncrement(BLOCK_INCREMENT);
        final JScrollBar horizontal = pane.getHorizontalScrollBar();
        horizontal.setUnitIncrement(UNIT_INCREMENT);
        horizontal.setBlockIncrement(BLOCK_INCREMENT);
    }
}
