package view.map.waypoints;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.viewer.WaypointRenderer;

import java.awt.*;
import java.awt.geom.Point2D;

public class PhotoLocationWaypointRenderer implements WaypointRenderer<PhotoLocationWaypoint> {
    @Override
    public void paintWaypoint(Graphics2D g, JXMapViewer map, PhotoLocationWaypoint waypoint) {
        Point2D point = map.getTileFactory().geoToPixel(waypoint.getPosition(), map.getZoom());

        int x = (int)point.getX();
        int y = (int)point.getY();

        g = (Graphics2D) g.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g.setColor(waypoint.getColor());
        g.fillOval(x - 8, y - 8, 16, 16);
        g.setColor(Color.BLACK);
        g.drawOval(x - 8, y - 8, 16, 16);
    }
}
