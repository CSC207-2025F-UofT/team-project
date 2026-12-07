package views;

import interface_adapter.route_planner.WaypointItem;
import org.openstreetmap.gui.jmapviewer.Coordinate;
import org.openstreetmap.gui.jmapviewer.MapMarkerDot;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;

// A coloured map pin whose tip sits on the waypoint, labelled with its role ("Start", "Stop 1", "End").
class PinMarker extends MapMarkerDot {

    private final Color color;

    PinMarker(WaypointItem waypoint, Color color) {
        super(waypoint.getRole(), new Coordinate(waypoint.getLatitude(), waypoint.getLongitude()));
        this.color = color;
    }

    @Override
    public void paint(Graphics g, Point tip, int radius) {
        final Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        final Area pin = new Area(new Ellipse2D.Double(tip.x - 8, tip.y - 26, 16, 16));
        final int[] xs = {tip.x - 7, tip.x + 7, tip.x};
        final int[] ys = {tip.y - 15, tip.y - 15, tip.y};
        pin.add(new Area(new Polygon(xs, ys, 3)));
        g2.setColor(color);
        g2.fill(pin);
        g2.setColor(color.darker());
        g2.draw(pin);
        g2.setColor(Color.WHITE);
        g2.fill(new Ellipse2D.Double(tip.x - 3, tip.y - 21, 6, 6));
        g2.dispose();

        paintText(g, new Point(tip.x + 4, tip.y - 22));
    }
}
