package data_access;

import entity.Canvas;
import entity.Drawing;
import entity.Image;
import entity.Layer;
import entity.Project;
import entity.Stroke;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.util.List;

/**
 * Renders Project into a single flattened BufferedImage.
 */
public class ProjectImageRenderer {

    public BufferedImage render(Project project) {
        Canvas canvas = project.getCanvas();
        BufferedImage outputImage = new BufferedImage(
                canvas.getWidth(),
                canvas.getHeight(),
                BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D g2d = outputImage.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Fill canvas background
        g2d.setColor(Color.decode(canvas.getBackgroundColor()));
        g2d.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        // Render each visible layer in order
        for (Layer layer : canvas.getLayers()) {
            if (!layer.isVisible()) {
                continue;
            }

            g2d.setComposite(AlphaComposite.getInstance(
                    AlphaComposite.SRC_OVER,
                    (float) layer.getTransparency()
            ));

            if (layer instanceof Image) {
                Image imageLayer = (Image) layer;
                BufferedImage img = imageLayer.getEditedImage();
                if (img != null) {
                    g2d.drawImage(img, imageLayer.getX(), imageLayer.getY(), null);
                }
            } else if (layer instanceof Drawing) {
                Drawing drawingLayer = (Drawing) layer;
                drawStrokes(g2d, drawingLayer);
            }
        }

        g2d.dispose();
        return outputImage;
    }

    private void drawStrokes(Graphics2D g2d, Drawing drawing) {
        int offsetX = drawing.getX();
        int offsetY = drawing.getY();

        for (Stroke stroke : drawing.getStrokes()) {
            List<Point2D.Double> points = stroke.getPoints();
            if (points.isEmpty()) {
                continue;
            }

            g2d.setColor(Color.decode(stroke.getColour()));
            g2d.setStroke(new BasicStroke(
                    (float) stroke.getWidth(),
                    BasicStroke.CAP_ROUND,
                    BasicStroke.JOIN_ROUND
            ));

            if (points.size() == 1) {
                Point2D.Double p = points.get(0);
                int x = (int) Math.round(p.x + offsetX);
                int y = (int) Math.round(p.y + offsetY);
                g2d.drawLine(x, y, x, y);
            } else {
                Path2D.Double path = new Path2D.Double();
                Point2D.Double first = points.get(0);
                path.moveTo(first.x + offsetX, first.y + offsetY);
                for (int i = 1; i < points.size(); i++) {
                    Point2D.Double p = points.get(i);
                    path.lineTo(p.x + offsetX, p.y + offsetY);
                }
                g2d.draw(path);
            }
        }
    }
}