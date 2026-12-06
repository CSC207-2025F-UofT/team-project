package view.map.waypoints;

import org.jxmapviewer.JXMapViewer;
import org.jxmapviewer.painter.AbstractPainter;

import org.jxmapviewer.viewer.GeoPosition;

import java.awt.*;
import java.awt.geom.Point2D;
import java.util.List;


public class RouteTripPainter extends AbstractPainter<JXMapViewer> {

    public record Route(Color color, List<GeoPosition> points) {
    }

    private List<Route> routes = List.of();

    public RouteTripPainter() {
        setAntialiasing(true);
        setCacheable(false); // viewport changes on pan/zoom, so never cache
    }

    public void setRoutes(List<Route> routes) {
        this.routes = routes;
    }

    @Override
    protected void doPaint(Graphics2D g, JXMapViewer map, int width, int height) {
        Rectangle viewport = map.getViewportBounds();
        g.translate(-viewport.getX(), -viewport.getY());
        g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        int zoom = map.getZoom();
        for (Route route : routes) {
            g.setColor(route.color());
            Point2D prev = null;
            for (GeoPosition pos : route.points()) {
                Point2D cur = map.getTileFactory().geoToPixel(pos, zoom);
                if (prev != null) {
                    g.drawLine((int) prev.getX(), (int) prev.getY(), (int) cur.getX(), (int) cur.getY());
                }
                prev = cur;
            }
        }
    }
}
