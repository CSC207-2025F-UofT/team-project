package views;

import interface_adapter.route_planner.MapPoint;
import interface_adapter.route_planner.WaypointItem;
import org.openstreetmap.gui.jmapviewer.Coordinate;
import org.openstreetmap.gui.jmapviewer.DefaultMapController;
import org.openstreetmap.gui.jmapviewer.JMapViewer;
import org.openstreetmap.gui.jmapviewer.MemoryTileCache;
import org.openstreetmap.gui.jmapviewer.interfaces.ICoordinate;
import org.openstreetmap.gui.jmapviewer.interfaces.MapMarker;
import org.openstreetmap.gui.jmapviewer.interfaces.MapPolygon;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

// The OpenStreetMap map: pins for the main waypoints, the path line, and the time summary in the bottom-left corner.
// Left-click adds a waypoint, left-drag pans, scroll zooms.
class RouteMap extends JMapViewer {

    private static final Color START_COLOR = new Color(46, 160, 67);
    private static final Color END_COLOR = new Color(214, 48, 49);
    private static final Color STOP_COLOR = Color.GRAY;
    private static final int MARGIN = 10;

    private final JLabel summary = new JLabel();

    // onClick is called with (latitude, longitude) of each left-click.
    RouteMap(BiConsumer<Double, Double> onClick) {
        super(new MemoryTileCache());

        final DefaultMapController mouseControls = new DefaultMapController(this);
        mouseControls.setMovementMouseButton(MouseEvent.BUTTON1);
        mouseControls.setDoubleClickZoomEnabled(false);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e) && e.getClickCount() == 1) {
                    final ICoordinate position = getPosition(e.getPoint());
                    onClick.accept(position.getLat(), position.getLon());
                }
            }
        });

        summary.setOpaque(true);
        summary.setBackground(Color.WHITE);
        summary.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        summary.setVisible(false);
        add(summary);
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                placeSummary();
            }
        });

        setDisplayPosition(new Coordinate(43.6629, -79.3957), 14); // UofT
    }

    void showWaypoints(List<WaypointItem> waypoints) {
        final List<MapMarker> pins = new ArrayList<>();
        for (int i = 0; i < waypoints.size(); i++) {
            pins.add(new PinMarker(waypoints.get(i), pinColor(i, waypoints.size())));
        }
        setMapMarkerList(pins);
    }

    void showPath(List<MapPoint> path) {
        final List<MapPolygon> lines = new ArrayList<>();
        if (!path.isEmpty()) {
            lines.add(new PathLine(path));
        }
        setMapPolygonList(lines);
    }

    // Hidden when text is null.
    void showSummary(String text) {
        summary.setText(text);
        summary.setVisible(text != null);
        placeSummary();
    }

    private void placeSummary() {
        final Dimension size = summary.getPreferredSize();
        summary.setBounds(MARGIN, getHeight() - size.height - MARGIN, size.width, size.height);
    }

    private static Color pinColor(int index, int count) {
        if (index == 0) {
            return START_COLOR;
        }
        else if (index == count - 1) {
            return END_COLOR;
        }
        return STOP_COLOR;
    }
}
