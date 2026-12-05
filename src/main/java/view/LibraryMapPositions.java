package view;

import java.awt.geom.Point2D;

/**
 * Stores normalized marker positions for the campus map image.
 */
public final class LibraryMapPositions {

    private LibraryMapPositions() {
    }

    public static Point2D.Double getPosition(String libraryId) {
        return switch (libraryId) {
            case "ROBARTS" ->
                    new Point2D.Double(0.090, 0.417);

            case "GERSTEIN" ->
                    new Point2D.Double(0.470, 0.670);

            case "GRAHAM" ->
                    new Point2D.Double(0.290, 0.383);

            case "EMMANUEL" ->
                    new Point2D.Double(0.535, 0.211);

            case "UC" ->
                    new Point2D.Double(0.386, 0.611);

            case "THOMAS_FISHER" ->
                    new Point2D.Double(0.130, 0.470);

            default -> null;
        };
    }
}
