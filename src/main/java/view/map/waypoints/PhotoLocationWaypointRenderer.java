package view.map.waypoints;

import java.awt.geom.Point2D;
import java.awt.*;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.viewer.WaypointRenderer;

public class PhotoLocationWaypointRenderer implements WaypointRenderer<PhotoLocationWaypoint> {
    @Override
    public void paintWaypoint(Graphics2D g, JXMapViewer map, PhotoLocationWaypoint waypoint) {
        Point2D point = map.getTileFactory().geoToPixel(waypoint.getPosition(), map.getZoom());

        int x = (int) point.getX();
        int y = (int) point.getY();

        Graphics2D g2d = (Graphics2D) g.create();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2d.setColor(waypoint.getColor());
        g2d.fillOval(x - 8, y - 8, 16, 16);
        g2d.setColor(Color.BLACK);
        g2d.drawOval(x - 8, y - 8, 16, 16);
    }
}
