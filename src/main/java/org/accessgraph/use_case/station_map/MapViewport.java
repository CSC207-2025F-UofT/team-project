package org.accessgraph.use_case.station_map;

/** A viewport in Web Mercator world pixels. Zoom, drag, and resize preserve the requested anchor. */
public final class MapViewport {
    public static final int TILE_SIZE = 256;
    public static final int MAX_ZOOM = 19;
    /** The length of the equator, which is what the whole map is wide at any zoom. */
    private static final double EQUATOR_METRES = 40_075_016.686;
    private final double zoom;
    private final int width;
    private final int height;
    private final double left;
    private final double top;

    private MapViewport(double zoom, int width, int height, double left, double top) {
        double world = worldSize(zoom);
        this.zoom = zoom;
        this.width = width;
        this.height = height;
        this.left = left % world;
        this.top = world < height ? (world - height) / 2.0 : Math.max(0, Math.min(world - height, top));
    }

    public static MapViewport centered(double latitude, double longitude, int zoom, int width, int height) {
        return centered(latitude, longitude, (double) zoom, width, height);
    }

    /** As above, at a zoom level that need not be a whole number. */
    public static MapViewport centered(double latitude, double longitude, double zoom, int width, int height) {
        if (!(zoom >= 0 && zoom <= MAX_ZOOM) || width < 1 || height < 1) {
            throw new IllegalArgumentException("Invalid map dimensions or zoom.");
        }
        Pixel center = project(latitude, longitude, zoom);
        return new MapViewport(zoom, width, height, center.x - width / 2.0, center.y - height / 2.0);
    }

    /**
     * A view of the same size that shows everything between two corners, as large as it will go without
     * passing {@code closest}. The box is centered in the part of the view left clear by the margins, which
     * is where it can be seen when panels cover the edges of the map.
     */
    public MapViewport framing(double south, double west, double north, double east, int leftMargin,
                               int topMargin, int rightMargin, int bottomMargin, double closest) {
        int clearWidth = Math.max(40, width - leftMargin - rightMargin);
        int clearHeight = Math.max(40, height - topMargin - bottomMargin);
        // Measured at zoom 0, where the whole world is one tile across.
        Pixel first = project(north, west, 0);
        Pixel second = project(south, east, 0);
        double spanX = Math.max(1e-9, Math.abs(second.x - first.x));
        double spanY = Math.max(1e-9, Math.abs(second.y - first.y));
        // The view rests on a quarter of a zoom level, a little further out than the tightest fit.
        double fitting = Math.floor(Math.log(Math.min(clearWidth / spanX, clearHeight / spanY)) / Math.log(2) * 4) / 4;
        double level = Math.max(0, Math.min(Math.min(MAX_ZOOM, closest), fitting));
        double scale = Math.pow(2, level);
        double middleX = (first.x + second.x) / 2 * scale;
        double middleY = (first.y + second.y) / 2 * scale;
        return new MapViewport(level, width, height, middleX - leftMargin - clearWidth / 2.0,
                middleY - topMargin - clearHeight / 2.0);
    }

    /**
     * The view part of the way from this one to {@code target}: 0 is this view and 1 is the target. The place
     * at the center of the view and the zoom level both move steadily, which is what a glide between two
     * views looks like.
     */
    public MapViewport toward(MapViewport target, double progress) {
        if (progress <= 0) { return this; }
        if (progress >= 1) { return target; }
        double level = zoom + (target.zoom - zoom) * progress;
        double fromX = (left + width / 2.0) / worldSize(zoom);
        double fromY = (top + height / 2.0) / worldSize(zoom);
        double toX = (target.left + target.width / 2.0) / worldSize(target.zoom);
        double toY = (target.top + target.height / 2.0) / worldSize(target.zoom);
        double world = worldSize(level);
        return new MapViewport(level, width, height, (fromX + (toX - fromX) * progress) * world - width / 2.0,
                (fromY + (toY - fromY) * progress) * world - height / 2.0);
    }

    public double getZoom() { return zoom; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public double getLeft() { return left; }
    public double getTop() { return top; }
    /** How many metres of ground one pixel covers at the middle of the view, which shrinks away from the equator. */
    public double metresPerPixel() {
        double world = worldSize(zoom);
        double middle = (top + height / 2.0) / world;
        double latitude = Math.atan(Math.sinh(Math.PI * (1 - 2 * middle)));
        return EQUATOR_METRES * Math.cos(latitude) / world;
    }

    public boolean canZoomIn() { return zoom < MAX_ZOOM; }
    public boolean canZoomOut() { return zoom > 0; }

    public MapViewport zoomAt(double steps, double x, double y) { return zoomTo(zoom + steps, x, y); }

    /** Zooms to an exact level, keeping the world point under (x, y) fixed on screen. */
    public MapViewport zoomTo(double target, double x, double y) {
        double next = Math.max(0, Math.min(MAX_ZOOM, target));
        if (next == zoom) { return this; }
        double scale = Math.pow(2, next - zoom);
        return new MapViewport(next, width, height, (left + x) * scale - x, (top + y) * scale - y);
    }

    public MapViewport pan(double dx, double dy) {
        return new MapViewport(zoom, width, height, left - dx, top - dy);
    }

    public MapViewport resize(int newWidth, int newHeight) {
        if (newWidth == width && newHeight == height) { return this; }
        return new MapViewport(zoom, newWidth, newHeight, left + (width - newWidth) / 2.0,
                top + (height - newHeight) / 2.0);
    }

    public Pixel screenPoint(double latitude, double longitude) {
        Pixel point = project(latitude, longitude, zoom);
        double world = worldSize(zoom);
        double x = point.x - left;
        x += Math.rint((width / 2.0 - x) / world) * world;
        return new Pixel(x, point.y - top);
    }

    private static double worldSize(double zoom) { return TILE_SIZE * Math.pow(2, zoom); }

    private static Pixel project(double latitude, double longitude, double zoom) {
        double world = worldSize(zoom);
        double limitedLatitude = Math.max(-85.05112878, Math.min(85.05112878, latitude));
        double sin = Math.sin(Math.toRadians(limitedLatitude));
        return new Pixel((longitude + 180) / 360 * world,
                (0.5 - Math.log((1 + sin) / (1 - sin)) / (4 * Math.PI)) * world);
    }

    public static final class Pixel {
        public final double x;
        public final double y;

        private Pixel(double x, double y) {
            this.x = x;
            this.y = y;
        }
    }
}
