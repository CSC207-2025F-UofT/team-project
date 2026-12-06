package views;

import interface_adapter.add_waypoint.AddWaypointController;
import org.openstreetmap.gui.jmapviewer.Coordinate;
import org.openstreetmap.gui.jmapviewer.DefaultMapController;
import org.openstreetmap.gui.jmapviewer.JMapViewer;
import org.openstreetmap.gui.jmapviewer.MemoryTileCache;
import org.openstreetmap.gui.jmapviewer.interfaces.ICoordinate;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

// Route planning screen: left-click adds a waypoint, left-drag pans, scroll zooms.
public class MapView extends JPanel {

    private final JMapViewer map = new JMapViewer(new MemoryTileCache());
    private AddWaypointController addWaypointController;

    public MapView() {
        super(new BorderLayout());

        final DefaultMapController mouseControls = new DefaultMapController(map);
        mouseControls.setMovementMouseButton(MouseEvent.BUTTON1);
        mouseControls.setDoubleClickZoomEnabled(false);

        map.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e) && e.getClickCount() == 1) {
                    addWaypointAt(e.getPoint());
                }
            }
        });
        map.setDisplayPosition(new Coordinate(43.6629, -79.3957), 14); // UofT

        add(map, BorderLayout.CENTER);
        setPreferredSize(new Dimension(800, 600));
    }

    public void setAddWaypointController(AddWaypointController addWaypointController) {
        this.addWaypointController = addWaypointController;
    }

    private void addWaypointAt(Point pixel) {
        final ICoordinate position = map.getPosition(pixel);
        addWaypointController.execute(position.getLat(), position.getLon());
    }
}
