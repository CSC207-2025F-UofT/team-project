package use_case.export_project;

import entity.Canvas;
import entity.Drawing;
import entity.Image;
import entity.Layer;
import entity.Stroke;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.util.List;

/**
 * Renders a Canvas (background + visible layers) into a single BufferedImage.
 */
public class CanvasRenderer {

    public BufferedImage render(Canvas canvas) {
        BufferedImage result = new BufferedImage(
                canvas.getWidth(), canvas.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = result.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g.setColor(Color.decode(canvas.getBackgroundColor()));
        g.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        // Only line that depends on the stacking convention: index 0 = bottom, last = top.
        List<Layer> bottomToTop = canvas.getLayers();

        for (Layer layer : bottomToTop) {
            if (!layer.isVisible()) {
                continue;
            }
            g.setComposite(AlphaComposite.getInstance(
                    AlphaComposite.SRC_OVER, (float) layer.getTransparency()));

            if (layer instanceof Image) {
                Image image = (Image) layer;
                g.drawImage(image.getEditedImage(), image.getX(), image.getY(), null);
            }
            else if (layer instanceof Drawing) {
                drawStrokes(g, (Drawing) layer);
            }
        }
        g.dispose();
        return result;
    }

    // Stroke points are canvas coordinates (DrawingPanel doesn't offset them by the layer x/y either).
    private void drawStrokes(Graphics2D g, Drawing drawing) {
        for (Stroke stroke : drawing.getStrokes()) {
            List<Point2D.Double> points = stroke.getPoints();
            if (points.isEmpty()) {
                continue;
            }
            double width = stroke.getWidth();
            g.setColor(Color.decode(stroke.getColour()));

            if (points.size() == 1) {
                Point2D.Double p = points.get(0);
                g.fill(new Ellipse2D.Double(p.x - width / 2, p.y - width / 2, width, width));
                continue;
            }

            Path2D.Double path = new Path2D.Double();
            path.moveTo(points.get(0).x, points.get(0).y);
            for (int i = 1; i < points.size(); i++) {
                path.lineTo(points.get(i).x, points.get(i).y);
            }
            g.setStroke(new BasicStroke((float) width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(path);
        }
    }
}