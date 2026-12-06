package use_case.open_project;

import entity.Canvas;
import entity.Drawing;
import entity.Image;
import entity.Layer;
import entity.Project;
import entity.Stroke;
import entity.Shape;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A snapshot of display data; no Project/Canvas/Layer references leave this DTO. */
public class OpenProjectOutputData {
    public final String projectId;
    public final String projectName;
    public final int width;
    public final int height;
    public final String backgroundColour;
    public final List<LayerData> layers;

    public OpenProjectOutputData(Project project) {
        projectId = project.getId();
        projectName = project.getName();
        Canvas canvas = project.getCanvas();
        width = canvas.getWidth();
        height = canvas.getHeight();
        backgroundColour = canvas.getBackgroundColor();
        List<LayerData> result = new ArrayList<>();
        for (Layer layer : canvas.getLayers()) { result.add(new LayerData(layer)); }
        layers = Collections.unmodifiableList(result);
    }

    public static class LayerData {
        public final String id;
        public final String name;
        public final int x;
        public final int y;
        public final boolean visible;
        public final double transparency;
        public final BufferedImage image;
        public final List<StrokeData> strokes;
        public final boolean drawing;
        public final String shapeType;
        public final String shapeColour;
        public final double shapeWidth;
        public final double shapeSize;
        LayerData(Layer layer) {
            drawing = layer instanceof Drawing;
            Shape shape = layer instanceof Shape ? (Shape) layer : null;
            shapeType = shape == null ? null : shape.getType().name();
            shapeColour = shape == null ? null : shape.getColour();
            shapeWidth = shape == null ? 0 : shape.getWidth();
            shapeSize = shape == null ? 0 : shape.getSize();
            id = layer.getLayerId();
            name = layer.getName();
            x = layer.getX();
            y = layer.getY();
            visible = layer.isVisible();
            transparency = layer.getTransparency();
            image = layer instanceof Image ? ((Image) layer).getEditedImage() : null;
            List<StrokeData> result = new ArrayList<>();
            if (layer instanceof Drawing) {
                for (Stroke stroke : ((Drawing) layer).getStrokes()) {
                    result.add(new StrokeData(stroke));
                }
            }
            strokes = Collections.unmodifiableList(result);
        }
    }

    public static class StrokeData {
        public final String id;
        public final String colour;
        public final double width;
        public final List<Point2D.Double> points;
        StrokeData(Stroke stroke) {
            id = stroke.getStrokeId();
            colour = stroke.getColour();
            width = stroke.getWidth();
            List<Point2D.Double> result = new ArrayList<>();
            for (Point2D.Double p : stroke.getPoints()) { result.add(new Point2D.Double(p.x, p.y)); }
            points = Collections.unmodifiableList(result);
        }
    }
}
