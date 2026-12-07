package data_access;

import entity.*;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.List;

/**
 * Renders Project into BufferedImage.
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
            } else if (layer instanceof Shape) {
                drawShape(g2d, (Shape) layer);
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

    private void drawShape(Graphics2D g2d, Shape shape) {
        double x = shape.getX();
        double y = shape.getY();
        double size = shape.getSize();

        java.awt.Shape outline;
        switch (shape.getType()) {
            case CIRCLE:
                outline = new Ellipse2D.Double(x, y, size, size);
                break;
            case SQUARE:
                outline = new Rectangle2D.Double(x, y, size, size);
                break;
            case HEART:
                outline = createHeart(x, y, size);
                break;
            default:
                outline = createStar(x + size / 2, y + size / 2, size / 2);
                break;
        }

        g2d.setColor(Color.decode(shape.getColour()));
        g2d.setStroke(new BasicStroke(
                (float) shape.getWidth(),
                BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND
        ));
        g2d.draw(outline);
    }

    private static Path2D.Double createHeart(double x, double y, double size) {
        final int heartPoints = 200;
        final double scale = size / 32;
        final double topGap = (size - 29 * scale) / 2;

        Path2D.Double heart = new Path2D.Double();
        for (int i = 0; i <= heartPoints; i++) {
            double t = 2 * Math.PI * i / heartPoints;
            double curveX = 16 * Math.pow(Math.sin(t), 3);
            double curveY = 13 * Math.cos(t) - 5 * Math.cos(2 * t) - 2 * Math.cos(3 * t) - Math.cos(4 * t);
            double px = x + (curveX + 16) * scale;
            double py = y + topGap + (12 - curveY) * scale;
            if (i == 0) {
                heart.moveTo(px, py);
            } else {
                heart.lineTo(px, py);
            }
        }
        heart.closePath();
        return heart;
    }

    private static Path2D.Double createStar(double cx, double cy, double outerRadius) {
        double innerRadius = outerRadius * 0.4;
        Path2D.Double star = new Path2D.Double();
        for (int i = 0; i < 10; i++) {
            double radius = i % 2 == 0 ? outerRadius : innerRadius;
            double angle = -Math.PI / 2 + i * Math.PI / 5;
            double px = cx + radius * Math.cos(angle);
            double py = cy + radius * Math.sin(angle);
            if (i == 0) {
                star.moveTo(px, py);
            } else {
                star.lineTo(px, py);
            }
        }
        star.closePath();
        return star;
    }
}