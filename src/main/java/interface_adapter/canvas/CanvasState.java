package interface_adapter.canvas;

import java.awt.*;
import java.awt.geom.Line2D;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The state for the Canvas View Model.
 * Holds only plain display data (no entities), so the View never depends on entity classes.
 */
public class CanvasState {

    private String saveMessage = "";
    public String getSaveMessage() { return saveMessage; }
    public void setSaveMessage(String message) { saveMessage = message; }
    private String projectId;
    private String projectTitle;
    private String publishName;
    private String publishMessage = "";
    private Canvas canvas;
    private int canvasWidth;
    private int canvasHeight;
    private Color canvasColour;
    private String errorMessage;
    private String exportMessage = "";
    private String userId;
    private String displayName;
    private boolean canUndo;
    private boolean canRedo;

    private List<String> layerNames = new ArrayList<>();
    private String selectedLayerName;

    private List<DrawnLayer> layers = new ArrayList<>();

    public Canvas getCanvas() {
        return canvas;
    }
    public void setCanvas(Canvas canvas) {
        this.canvas = canvas;
    }

    public String getProjectId() {
        return projectId;
    }
    public void setProjectId(String id) {
        this.projectId = id;
    }

    public String getTitle() {return projectTitle;}
    public void setTitle(String title) {this.projectTitle = title;}

    public String getPublishName() {
        return publishName;
    }
    public void setPublishName(String name) {
        this.publishName = name;
    }

    public String getPublishMessage() {
        return publishMessage;
    }
    public void setPublishMessage(String message) {
        this.publishMessage = message;
    }

    public String getUserId() {
        return userId;
    }
    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getDisplayName() {
        return displayName;
    }
    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public int getCanvasWidth() {return canvasWidth;}
    public void setCanvasWidth(int width) {this.canvasWidth = width;}

    public int getCanvasHeight() {return canvasHeight;}
    public void setCanvasHeight(int height) {this.canvasHeight = height;}

    public Color getCanvasColour() {return canvasColour;}
    public void setCanvasColour(Color colour) {this.canvasColour = colour;}

    public String getErrorMessage() {return errorMessage;}
    public void setErrorMessage(String errorMessage) {this.errorMessage = errorMessage;}

    public String getExportMessage() {return exportMessage;}
    public void setExportMessage(String exportMessage) {this.exportMessage = exportMessage;}

    public List<String> getLayerNames() {return Collections.unmodifiableList(layerNames);}
    public void setLayerNames(List<String> layerNames) {this.layerNames = new ArrayList<>(layerNames);}

    public String getSelectedLayerName() {return selectedLayerName;}
    public void setSelectedLayerName(String selectedLayerName) {this.selectedLayerName = selectedLayerName;}

    public List<DrawnLayer> getLayers() {return Collections.unmodifiableList(layers);}
    public void setLayers(List<DrawnLayer> layers) {this.layers = new ArrayList<>(layers);}

    public boolean getCanUndo() {
        return canUndo;
    }
    public void setCanUndo(boolean canUndo) {
        this.canUndo = canUndo;
    }

    public boolean getCanRedo() {
        return canRedo;
    }
    public void setCanRedo(boolean canRedo) {
        this.canRedo = canRedo;
    }

    public void addDrawnStroke(String layerId, String strokeId, String colour, double width,
                               List<Point2D.Double> points) {
        DrawnDrawing drawing = (DrawnDrawing) findLayer(layerId);

        if (drawing == null) {
            drawing = new DrawnDrawing(layerId, true, new ArrayList<>());
            layers.add(drawing);
        }

        drawing.getStrokes().add(new DrawnStroke(
                layerId, strokeId, colour, width, points
        ));
    }

    // Replaces the points of the stroke with the given id (used after a stroke is moved)
    public void moveDrawnStroke(String strokeId, List<Point2D.Double> newPoints) {
        for (DrawnLayer layer : layers) {
            if (layer instanceof DrawnDrawing) {
                DrawnDrawing drawnDrawing = (DrawnDrawing) layer;
                List<DrawnStroke> drawing = drawnDrawing.getStrokes();
                for (int i = 0; i < drawing.size(); i++) {
                    final DrawnStroke old = drawing.get(i);
                    if (old.getStrokeId().equals(strokeId)) {
                        drawing.set(i, new CanvasState.DrawnStroke(layer.getLayerId(), strokeId, old.getColour(),
                                old.getWidth(), newPoints));
                        return;
                    }
                }
            }
        }
    }

    public void addDrawnShape(String layerId, String shapeType, String colour, double width,
                              double size, double x, double y, boolean visible) {
        layers.add(new CanvasState.DrawnShape(layerId, shapeType, colour, width, size, x, y, visible));
    }

    public void moveDrawnShape(String layerId, double x, double y) {
        for (DrawnLayer layer : layers) {
            if (layer.getLayerId().equals(layerId)) {
                DrawnShape shape = (DrawnShape) layer;
                shape.setX(x);
                shape.setY(y);
            }
        }
    }

    public void addDrawnImage(String imageId, BufferedImage image, int x, int y, boolean visible) {
        layers.add(new DrawnImage(imageId, image, x, y, visible));
    }

    public void moveDrawnImage(String imageId, int x, int y) {
        for (DrawnLayer layer : layers) {
            if (layer.getLayerId().equals(imageId)) {
                DrawnImage image = (DrawnImage) layer;
                image.setPosition(x, y);
            }
        }
    }

    public void scaleDrawnImage(String imageId, BufferedImage scaledImage) {
        for (DrawnLayer layer : layers) {
            if (layer.getLayerId().equals(imageId)) {
                DrawnImage image = (DrawnImage) layer;
                image.setScaledImage(scaledImage);
            }
        }
    }

    public DrawnLayer findLayer(String layerId) {
        for (DrawnLayer layer : layers) {
            if (layer.getLayerId().equals(layerId)) {
                return layer;
            }
        }
        return null;
    }

    /**
     * The display data for one stroke
     */
    public static class DrawnStroke {
        private final String layerId;
        private final String strokeId;
        private final String colour;
        private final double width;
        private final List<Point2D.Double> points;

        public DrawnStroke(String layerId, String strokeId, String colour, double width,
                           List<Point2D.Double> points) {
            this.layerId = layerId;
            this.strokeId = strokeId;
            this.colour = colour;
            this.width = width;
            this.points = new ArrayList<>(points);
        }

        public String getLayerId() {return layerId;}

        public String getStrokeId() { return strokeId; }

        public String getColour() {
            return colour;
        }

        public double getWidth() {
            return width;
        }

        public List<Point2D.Double> getPoints() {
            return Collections.unmodifiableList(points);
        }

        // Whether (x, y) is on this stroke's line
        public boolean isNear(double x, double y) {
            final double reach = width / 2 + 5;
            if (points.size() == 1) {
                return points.get(0).distance(x, y) <= reach;
            }
            for (int i = 1; i < points.size(); i++) {
                final Point2D.Double a = points.get(i - 1);
                final Point2D.Double b = points.get(i);
                if (Line2D.ptSegDist(a.x, a.y, b.x, b.y, x, y) <= reach) {
                    return true;
                }
            }
            return false;
        }
    }

    /**
     * The display data for drawing layer
     */
    public static class DrawnDrawing implements DrawnLayer {
        private final String layerId;
        private final boolean visible;
        private final List<DrawnStroke> drawing;
        private final double transparency;

        public DrawnDrawing(String layerId, boolean visible, List<DrawnStroke> drawing) {
            this(layerId, visible, drawing, 1.0);
        }

        public DrawnDrawing(String layerId, boolean visible, List<DrawnStroke> drawing, double transparency) {
            this.layerId = layerId;
            this.visible = visible;
            this.drawing = drawing;
            this.transparency = transparency;
        }

        @Override
        public String getLayerId() {
            return layerId;
        }

        @Override
        public boolean isVisible() {
            return visible;
        }

        @Override
        public double getTransparency() { return transparency; }

        public List<DrawnStroke> getStrokes() {
            return drawing;
        }
    }

    /**
     * The display data for image layer
     */
    public static class DrawnImage implements DrawnLayer {
        private final String layerId;
        private BufferedImage image;
        private int x;
        private int y;
        private final boolean visible;

        public DrawnImage(String layerId, BufferedImage image, int x, int y, boolean visible) {
            this.layerId = layerId;
            this.image = image;
            this.x = x;
            this.y = y;
            this.visible = visible;
        }

        public BufferedImage getImage() {return image;}
        public void setScaledImage(BufferedImage scaledImage) {
            this.image = scaledImage;
        }
        public int getX() {return x;}
        public int getY() {return y;}
        public void setPosition(int x, int y) {
            this.x = x;
            this.y = y;
        }

        @Override
        public boolean isVisible() {return visible;}

        @Override
        public String getLayerId() {
            return layerId;
        }
    }

    /**
     * The display data for shape layer
     */
    public static class DrawnShape implements DrawnLayer {
        private final String layerId;
        private final String shapeType;
        private final String colour;
        private final double width;
        private final double size;
        private double transparency = 1.0;
        private double x;
        private double y;
        private final boolean visible;

        public DrawnShape(String layerId, String shapeType, String colour, double width,
                          double size, double x, double y, boolean visible) {
            this.layerId = layerId;
            this.shapeType = shapeType;
            this.colour = colour;
            this.width = width;
            this.size = size;
            this.x = x;
            this.y = y;
            this.visible = visible;
        }

        @Override
        public String getLayerId() {
            return layerId;
        }

        @Override
        public boolean isVisible() {
            return visible;
        }

        public DrawnShape(String layerId, String shapeType, String colour, double width,
                          double size, double x, double y, boolean visible, double transparency) {
            this(layerId, shapeType, colour, width, size, x, y, visible);
            this.transparency = transparency;
        }

        @Override
        public double getTransparency() { return transparency; }

        public String getShapeType() {
            return shapeType;
        }

        public String getColour() {
            return colour;
        }

        public double getWidth() {
            return width;
        }

        public double getSize() {
            return size;
        }

        public double getX() {
            return x;
        }
        public void setX(double x) {
            this.x = x;
        }

        public double getY() {
            return y;
        }
        public void setY(double y) {
            this.y = y;
        }

        public boolean contains(double px, double py) {
            return px >= x && px <= x + size && py >= y && py <= y + size;
        }
    }
}
