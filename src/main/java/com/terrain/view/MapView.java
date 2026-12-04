package com.terrain.view;

import com.terrain.entity.model.TerrainMap;

import com.terrain.interface_adapter.ColorPalette;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;

// wraps the JavaFX Canvas and provides a view of the terrain map
public class MapView extends StackPane {

    private static final double ZOOM_RATE = 0.0015;
    private static final double MIN_ZOOM = 0.01;
    private static final double MAX_ZOOM = 100;

    private final Canvas canvas;
    private boolean fitPending; // whether the canvas needs to be fit to the view
    private double fitScale; // the scale factor for fitting
    private Point2D dragPosition; // position of the mouse during dragging

    public MapView() {
        canvas = new Canvas();
        canvas.setManaged(false);

        // ensures the canvas is contained by the MapView
        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(widthProperty());
        clip.heightProperty().bind(heightProperty());
        setClip(clip);
        setMinSize(0, 0);

        // adds the canvas to the MapView, and sets up event handlers for zooming and dragging
        getChildren().add(canvas);
        addEventHandler(ScrollEvent.SCROLL, this::zoom);
        addEventHandler(MouseEvent.MOUSE_PRESSED, this::startDrag);
        addEventHandler(MouseEvent.MOUSE_DRAGGED, this::drag);
        addEventHandler(MouseEvent.MOUSE_RELEASED, this::endDrag);
    }

    public Canvas getCanvas() {
        return canvas;
    }

    // converts a ColorPalette.Rgb to a JavaFX Color
    public Color toColor(ColorPalette.Rgb rgb) {
        return Color.color(rgb.red(), rgb.green(), rgb.blue());
    }

    // displays the given TerrainMap on the canvas, scaling it to fit the view
    public void display(TerrainMap map) {
        int width = map.getWidth();
        int height = map.getHeight();

        // init canvas size and clear it
        canvas.setWidth(width);
        canvas.setHeight(height);
        canvas.getGraphicsContext2D().clearRect(0, 0, width, height);

        // get the elevation bounds for color mapping
        map.getElevationBounds();
        double maxElevation = map.getMaxElevation();
        double minElevation = map.getMinElevation();


        // draw the terrain map on the canvas
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                var tile = map.getTile(x, y);

                double elevation = tile.getElevation();
                var color = ColorPalette.colorAt(tile.getType().name(), elevation, minElevation, maxElevation);
                canvas.getGraphicsContext2D().setFill(toColor(color));
                canvas.getGraphicsContext2D().fillRect(x, y, 1, 1);
            }
        }

        // reset the view to fit the canvas
        canvas.setTranslateX(0);
        canvas.setTranslateY(0);
        dragPosition = null;
        fitPending = true;
        fitCanvas();
        requestLayout();
    }

    // draws a precomputed colour per tile (indexed [x][y]), e.g. the result of a terrain cleanup.
    // Unlike display(), this keeps the current zoom and pan if the size is unchanged, so before/after can be compared.
    public void displayColors(ColorPalette.Rgb[][] colors) {
        int width = colors.length;
        int height = width == 0 ? 0 : colors[0].length;
        boolean sizeChanged = canvas.getWidth() != width || canvas.getHeight() != height;

        canvas.setWidth(width);
        canvas.setHeight(height);
        var graphics = canvas.getGraphicsContext2D();
        graphics.clearRect(0, 0, width, height);
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                graphics.setFill(toColor(colors[x][y]));
                graphics.fillRect(x, y, 1, 1);
            }
        }

        if (sizeChanged) {
            canvas.setTranslateX(0);
            canvas.setTranslateY(0);
            dragPosition = null;
            fitPending = true;
            fitCanvas();
            requestLayout();
        }
    }

    private void fitCanvas() {
        // fits the canvas to the available space
        Insets insets = getInsets();
        double availableWidth = getWidth() - insets.getLeft() - insets.getRight();
        double availableHeight = getHeight() - insets.getTop() - insets.getBottom();
        if (fitPending && availableWidth > 0 && availableHeight > 0) {
            fitScale = Math.min(availableWidth / canvas.getWidth(), availableHeight / canvas.getHeight());
            canvas.setScaleX(fitScale);
            canvas.setScaleY(fitScale);
            fitPending = false;
        }
    }

    // zooms the canvas based on the scroll event
    private void zoom(ScrollEvent event) {
        // event.getDeltaY() just returns how much the user scrolled
        // don't zoom if still fitting, or if canvas not displayed, or if no scroll happened
        if (fitPending || fitScale == 0 || event.getDeltaY() == 0) {
            return;
        }

        double oldScale = canvas.getScaleX();
        // calculate the new scale based on the scroll event
        double scale = Math.max(fitScale * MIN_ZOOM,
                Math.min(fitScale * MAX_ZOOM, oldScale * Math.exp(event.getDeltaY() * ZOOM_RATE)));
        double ratio = scale / oldScale;

        // finding where mouse is on canvas so scrolling zooms in on that point as opposed to the center
        Point2D cursor = sceneToLocal(event.getSceneX(), event.getSceneY());
        Point2D center = canvas.localToParent(canvas.getWidth() / 2, canvas.getHeight() / 2);

        // translation of canvas to mouse pos
        canvas.setTranslateX(canvas.getTranslateX() + (1 - ratio) * (cursor.getX() - center.getX()));
        canvas.setTranslateY(canvas.getTranslateY() + (1 - ratio) * (cursor.getY() - center.getY()));

        // actually apply the scale to the canvas
        canvas.setScaleX(scale);
        canvas.setScaleY(scale);
        event.consume(); // stop event from propagating
    }

    // starts dragging the canvas
    private void startDrag(MouseEvent event) {
        if (!fitPending && fitScale > 0 && event.getButton() == MouseButton.PRIMARY) {
            dragPosition = sceneToLocal(event.getSceneX(), event.getSceneY());
            event.consume(); // stop event from propagating
        }
    }

    // drags the canvas
    private void drag(MouseEvent event) {
        // only drag if the left mouse button is down, and we have an initial drag position
        if (dragPosition != null && event.isPrimaryButtonDown()) {
            // new pos of mouse
            Point2D position = sceneToLocal(event.getSceneX(), event.getSceneY());

            // move canvas to new pos
            canvas.setTranslateX(canvas.getTranslateX() + position.getX() - dragPosition.getX());
            canvas.setTranslateY(canvas.getTranslateY() + position.getY() - dragPosition.getY());
            dragPosition = position; // update drag position for next event
            event.consume(); // stop event from propagating
        }
    }

    // ends dragging the canvas
    private void endDrag(MouseEvent event) {
        if (event.getButton() == MouseButton.PRIMARY) {
            dragPosition = null;
            event.consume(); // stop event from propagating
        }
    }

    // overrides StackPane's layoutChildren to fit the canvas to the view and center it
    // this is called whenever the MapView is resized
    @Override
    protected void layoutChildren() {
        fitCanvas();
        Insets insets = getInsets(); // insets are like padding
        double availableWidth = getWidth() - insets.getLeft() - insets.getRight();
        double availableHeight = getHeight() - insets.getTop() - insets.getBottom();

        // move the canvas to the center of the designated space
        canvas.relocate(insets.getLeft() + (availableWidth - canvas.getWidth()) / 2,
                insets.getTop() + (availableHeight - canvas.getHeight()) / 2);
    }
}
