package views;

import interface_adapter.route_planner.MapPoint;
import org.openstreetmap.gui.jmapviewer.Coordinate;
import org.openstreetmap.gui.jmapviewer.MapPolygonImpl;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.awt.geom.Path2D;
import java.util.List;
import java.util.stream.Collectors;

// The walking path drawn as an open line (a polygon would join the end back to the start).
class PathLine extends MapPolygonImpl {

    private static final Color COLOR = new Color(30, 110, 230);
    private static final Stroke STROKE = new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);

    PathLine(List<MapPoint> path) {
        super(path.stream()
                .map(point -> new Coordinate(point.getLatitude(), point.getLongitude()))
                .collect(Collectors.toList()));
    }

    @Override
    public void paint(Graphics g, List<Point> points) {
        final Path2D line = new Path2D.Double();
        line.moveTo(points.get(0).x, points.get(0).y);
        points.forEach(point -> line.lineTo(point.x, point.y));

        final Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(COLOR);
        g2.setStroke(STROKE);
        g2.draw(line);
        g2.dispose();
    }
}
