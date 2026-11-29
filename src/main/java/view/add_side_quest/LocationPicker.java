package view.add_side_quest;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.OSMTileFactoryInfo;
import org.jxmapviewer.cache.FileBasedLocalCache;
import org.jxmapviewer.input.PanMouseInputListener;
import org.jxmapviewer.input.ZoomMouseWheelListenerCursor;
import org.jxmapviewer.viewer.DefaultTileFactory;
import org.jxmapviewer.viewer.GeoPosition;

import javax.swing.event.MouseInputListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.io.File;

/**
 * A small map where the user clicks to pick where their side quest is. You can still drag to move
 * around and scroll to zoom, it's only a plain click (no dragging) that drops the pin.
 * It uses the same OpenStreetMap tiles and cache folder as Serena's map page.
 */
public class LocationPicker extends JXMapViewer {
    private static final String TILE_SERVER = "https://tile.openstreetmap.org";
    private static final String USER_AGENT = "LinkedOut-CSC207/1.0";
    private static final File TILE_CACHE_DIR =
            new File(System.getProperty("user.home"), ".linkedout/tile-cache");
    private static final GeoPosition START_POSITION = new GeoPosition(43.6629, -79.3957);
    private static final int START_ZOOM = 4;
    private static final Color PIN_COLOUR = new Color(0xE0, 0x4F, 0x3F);

    private GeoPosition pickedPosition;
    private Runnable onPick = () -> { };

    /**
     * Makes the map, starting around U of T St. George with nothing picked.
     */
    public LocationPicker() {
        DefaultTileFactory tileFactory =
                new DefaultTileFactory(new OSMTileFactoryInfo("OpenStreetMap", TILE_SERVER));
        tileFactory.setUserAgent(USER_AGENT);
        tileFactory.setLocalCache(new FileBasedLocalCache(TILE_CACHE_DIR, false));
        setTileFactory(tileFactory);
        setZoom(START_ZOOM);
        setAddressLocation(START_POSITION);

        MouseInputListener pan = new PanMouseInputListener(this);
        addMouseListener(pan);
        addMouseMotionListener(pan);
        addMouseWheelListener(new ZoomMouseWheelListenerCursor(this));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                pickedPosition = convertPointToGeoPosition(event.getPoint());
                repaint();
                onPick.run();
            }
        });
        setOverlayPainter((graphics, map, width, height) -> paintPin(graphics));
        setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
    }

    /**
     * Sets what to run every time the user picks a spot, like updating a label.
     *
     * @param onPick what to run after a pick
     */
    public void setOnPick(Runnable onPick) {
        this.onPick = onPick;
    }

    /**
     * Gets the latitude of the picked spot.
     *
     * @return the latitude, or null if nothing's been picked
     */
    public Double getPickedLatitude() {
        return pickedPosition == null ? null : pickedPosition.getLatitude();
    }

    /**
     * Gets the longitude of the picked spot.
     *
     * @return the longitude, or null if nothing's been picked
     */
    public Double getPickedLongitude() {
        return pickedPosition == null ? null : pickedPosition.getLongitude();
    }

    /**
     * Removes the pin and moves the map back to where it started.
     */
    public void clearPick() {
        pickedPosition = null;
        setZoom(START_ZOOM);
        setAddressLocation(START_POSITION);
        repaint();
    }

    private void paintPin(Graphics2D graphics) {
        if (pickedPosition == null) {
            return;
        }
        Graphics2D pinGraphics = (Graphics2D) graphics.create();
        pinGraphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Rectangle viewport = getViewportBounds();
        Point2D point = getTileFactory().geoToPixel(pickedPosition, getZoom());
        float x = (float) (point.getX() - viewport.getX());
        float y = (float) (point.getY() - viewport.getY());

        Path2D pin = new Path2D.Float();
        pin.moveTo(x, y);
        pin.curveTo(x - 4, y - 8, x - 10, y - 12, x - 10, y - 20);
        pin.curveTo(x - 10, y - 26, x - 5, y - 30, x, y - 30);
        pin.curveTo(x + 5, y - 30, x + 10, y - 26, x + 10, y - 20);
        pin.curveTo(x + 10, y - 12, x + 4, y - 8, x, y);
        pinGraphics.setColor(PIN_COLOUR);
        pinGraphics.fill(pin);
        pinGraphics.setColor(Color.WHITE);
        pinGraphics.fill(new Ellipse2D.Float(x - 4, y - 24, 8, 8));
        pinGraphics.dispose();
    }
}
