package view;

import interface_adapter.canvas.CanvasState;
import interface_adapter.canvas.CanvasViewModel;
import interface_adapter.canvas.DrawnLayer;
import interface_adapter.draw_shape.DrawShapeController;
import interface_adapter.draw_shape.DrawShapeState;
import interface_adapter.draw_shape.DrawShapeViewModel;
import interface_adapter.edit_image.EditImageController;
import interface_adapter.free_draw.FreeDrawController;
import interface_adapter.free_draw.FreeDrawState;
import interface_adapter.free_draw.FreeDrawViewModel;
import interface_adapter.free_draw.FreeDrawViewModelListener;
import interface_adapter.move_shape.MoveShapeController;
import interface_adapter.move_stroke.MoveStrokeController;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * The drawing surface in the middle of the Canvas View.
 * Paints imported images, strokes and shapes.
 * - Draw tool: records the mouse while the user drags and sends the finished stroke to Free Draw.
 * - Shape tool: pressing and dragging sizes a new shape (shown while dragging).
 * - Select tool: pressing on a shape and dragging moves it.
 * - Eyedropper: pickColourOnce(...) lets the next click pick a colour from the canvas.
 */
public class DrawingPanel extends JPanel implements FreeDrawViewModelListener {

    public enum Tool {
        SELECT, DRAW, SHAPE, OTHER
    }

    private final CanvasViewModel canvasViewModel;
    private final FreeDrawViewModel freeDrawViewModel;
    private final DrawShapeViewModel drawShapeViewModel;
    private FreeDrawController freeDrawController;
    private EditImageController editImageController;
    private DrawShapeController drawShapeController;
    private MoveShapeController moveShapeController;
    private MoveStrokeController moveStrokeController;

    private Tool tool = Tool.SELECT;

    // The stroke the user is drawing before the mouse is released
    private final List<Point2D.Double> currentPoints = new ArrayList<>();

    // The size of a shape with a click (no drag)
    private static final double DEFAULT_SHAPE_SIZE = 80;

    private static final double MIN_DRAG_SIZE = 6;

    // The new shape being sized with the Shape tool
    private Point2D.Double shapeStart;
    private Point2D.Double shapeEnd;

    // The shape the user is dragging with the Select tool
    private CanvasState.DrawnShape draggedShape;
    private double dragOffsetX;
    private double dragOffsetY;
    private double dragX;
    private double dragY;

    // The stroke the user is dragging with the Select tool
    private CanvasState.DrawnStroke draggedStroke;
    private double strokePressX;
    private double strokePressY;
    private double strokeDx;
    private double strokeDy;

    private boolean movingImage;
    private boolean resizingImage;

    // The image the user is dragging with the Select tool
    private CanvasState.DrawnImage draggedImage;
    private Point dragStart;
    private int originalX;
    private int originalY;
    private int originalWidth;
    private int originalHeight;
    // Preview dimensions and position while dragging
    private int previewX;
    private int previewY;
    private int previewWidth;
    private int previewHeight;
    private static final int HANDLE_SIZE = 10;

    // Eyedropper
    private Consumer<Color> colourPickedCallback;
    private Color colourUnderMouse;
    private Point mousePosition;
    private boolean sampling;

    public DrawingPanel(CanvasViewModel canvasViewModel, FreeDrawViewModel freeDrawViewModel,
                        DrawShapeViewModel drawShapeViewModel) {
        this.canvasViewModel = canvasViewModel;
        this.freeDrawViewModel = freeDrawViewModel;
        this.drawShapeViewModel = drawShapeViewModel;
        freeDrawViewModel.addListener(this);
        drawShapeViewModel.addListener(this::shapeStateChanged);

        final MouseAdapter mouseHandler = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (colourPickedCallback != null) {
                    // Eyedropper click (right-click cancels, any other click picks the colour)
                    finishPickingColour(SwingUtilities.isRightMouseButton(e) ? null : colourAt(e.getX(), e.getY()));
                    return;
                }
                if (tool == Tool.DRAW) {
                    currentPoints.clear();
                    currentPoints.add(new Point2D.Double(e.getX(), e.getY()));
                    repaint();
                }
                else if (tool == Tool.SHAPE) {
                    // Start sizing a new shape from where the mouse was pressed
                    shapeStart = new Point2D.Double(e.getX(), e.getY());
                    shapeEnd = shapeStart;
                    repaint();
                }
                else if (tool == Tool.SELECT) {
                    // Reset selection
                    draggedImage = null;
                    draggedShape = null;
                    draggedStroke = null;
                    movingImage = false;
                    resizingImage = false;

                    DrawnLayer layer = getLayerAt(e.getX(), e.getY());
                    if (layer instanceof CanvasState.DrawnImage) {
                        draggedImage = (CanvasState.DrawnImage) layer;
                        originalX = draggedImage.getX();
                        originalY = draggedImage.getY();
                        originalWidth = draggedImage.getImage().getWidth();
                        originalHeight = draggedImage.getImage().getHeight();

                        previewX = originalX;
                        previewY = originalY;
                        previewWidth = originalWidth;
                        previewHeight = originalHeight;

                        dragStart = e.getPoint();
                        if (isOnResizeHandle(draggedImage, e.getX(), e.getY())) {
                            resizingImage = true;
                            movingImage = false;
                            setCursor(Cursor.getPredefinedCursor(Cursor.SE_RESIZE_CURSOR));
                        } else {
                            movingImage = true;
                            resizingImage = false;
                            setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
                        }

                    } else if (layer instanceof CanvasState.DrawnShape) {
                        startDraggingShapeAt(e.getX(), e.getY());
                    } else if (layer instanceof CanvasState.DrawnDrawing){
                        startDraggingStrokeAt(e.getX(), e.getY());
                    }
                    repaint();
                }
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                if (colourPickedCallback != null) {
                    mousePosition = e.getPoint();
                    colourUnderMouse = colourAt(e.getX(), e.getY());
                    repaint();
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (colourPickedCallback != null) {
                    mousePosition = null;
                    repaint();
                }
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (tool == Tool.DRAW && !currentPoints.isEmpty()) {
                    addPointIfMoved(e.getX(), e.getY());
                    repaint();
                }
                else if (tool == Tool.SHAPE && shapeStart != null) {
                    // The preview grows and shrinks with the mouse
                    shapeEnd = new Point2D.Double(e.getX(), e.getY());
                    repaint();
                }
                else if (tool == Tool.SELECT && draggedShape != null) {
                    dragX = e.getX() - dragOffsetX;
                    dragY = e.getY() - dragOffsetY;
                    repaint();
                }
                else if (tool == Tool.SELECT && draggedStroke != null) {
                    strokeDx = e.getX() - strokePressX;
                    strokeDy = e.getY() - strokePressY;
                    repaint();
                }
                if (tool == Tool.SELECT && movingImage && draggedImage != null) {
                    int dx = e.getX() - dragStart.x;
                    int dy = e.getY() - dragStart.y;

                    previewX = originalX + dx;
                    previewY = originalY + dy;

                    repaint();
                    return;
                }

                if (tool == Tool.SELECT && resizingImage && draggedImage != null) {
                    int dx = e.getX() - dragStart.x;
                    int dy = e.getY() - dragStart.y;

                    previewWidth = Math.max(1, originalWidth + dx);
                    previewHeight = Math.max(1, originalHeight + dy);

                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (tool == Tool.DRAW && !currentPoints.isEmpty()) {
                    addPointIfMoved(e.getX(), e.getY());
                    finishStroke();
                }
                else if (tool == Tool.SHAPE && shapeStart != null) {
                    shapeEnd = new Point2D.Double(e.getX(), e.getY());
                    finishShape();
                }
                else if (tool == Tool.SELECT && draggedShape != null) {
                    finishDraggingShape();
                }
                else if (tool == Tool.SELECT && draggedStroke != null) {
                    finishDraggingStroke();
                }
                if (tool == Tool.SELECT && draggedImage != null && (movingImage || resizingImage)) {

                    if (movingImage && editImageController != null) {
                        editImageController.move(draggedImage.getLayerId(), previewX,
                                previewY, previewWidth, previewHeight);
                    }

                    if (resizingImage && editImageController != null) {
                        editImageController.scale(draggedImage.getLayerId(), previewX, previewY,
                                            previewWidth, previewHeight);
                    }

                    movingImage = false;
                    resizingImage = false;
                    dragStart = null;

                    setCursor(Cursor.getDefaultCursor());

                }
            }
        };
        addMouseListener(mouseHandler);
        addMouseMotionListener(mouseHandler);

        // Esc button cancels the eyedropper
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ESCAPE"), "cancelColourPick");
        getActionMap().put("cancelColourPick", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if (colourPickedCallback != null) {
                    finishPickingColour(null);
                }
            }
        });
    }

    public void setEditImageController(EditImageController editImageController) {
        this.editImageController = editImageController;
    }

    public void setFreeDrawController(FreeDrawController freeDrawController) {
        this.freeDrawController = freeDrawController;
    }

    public void setDrawShapeController(DrawShapeController drawShapeController) {
        this.drawShapeController = drawShapeController;
    }

    public void setMoveShapeController(MoveShapeController moveShapeController) {
        this.moveShapeController = moveShapeController;
    }

    public void setMoveStrokeController(MoveStrokeController moveStrokeController) {
        this.moveStrokeController = moveStrokeController;
    }

    /**
     * Changes what the mouse does (when the user picks a tool in the toolbar)
     */
    public void setTool(Tool tool) {
        this.tool = tool;
        currentPoints.clear();
        draggedShape = null;
        draggedStroke = null;
        shapeStart = null;
        shapeEnd = null;
        updateCursor();
        repaint();
    }

    /**
     * Shows the cursor that matches the current tool
     */
    private void updateCursor() {
        if (tool == Tool.DRAW || tool == Tool.SHAPE) {
            setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
        }
        else if (tool == Tool.SELECT) {
            setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
        }
        else {
            setCursor(Cursor.getDefaultCursor());
        }
    }


    // Eyedropper

    /**
     * Lets the user click anywhere on the canvas to pick that colour (used by the eyedropper button).
     * @param callback called once with the picked colour, or with null if the user cancelled (Esc or right-click)
     */
    public void pickColourOnce(Consumer<Color> callback) {
        colourPickedCallback = callback;
        colourUnderMouse = null;
        mousePosition = null;
        setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
        repaint();
    }

    private void finishPickingColour(Color colour) {
        final Consumer<Color> callback = colourPickedCallback;
        colourPickedCallback = null;
        mousePosition = null;
        updateCursor();
        repaint();
        callback.accept(colour);
    }

    /**
     * The colour of the canvas at (x, y), this includes backgrounds, shapes and images.
     */
    private Color colourAt(int x, int y) {
        final BufferedImage pixel = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB);
        final Graphics2D g = pixel.createGraphics();
        g.translate(-x, -y);
        sampling = true;
        paint(g);
        sampling = false;
        g.dispose();
        return new Color(pixel.getRGB(0, 0));
    }

    // Free Draw

    /**
     * Adds a point unless it's the same as the last one (e.g. releasing the mouse without moving).
     */
    private void addPointIfMoved(double x, double y) {
        final Point2D.Double last = currentPoints.get(currentPoints.size() - 1);
        if (last.x != x || last.y != y) {
            currentPoints.add(new Point2D.Double(x, y));
        }
    }

    /**
     * Makes the next stroke start a new drawing layer (called when the Draw tool is selected).
     */
    public void startNewDrawing() {
        freeDrawViewModel.getState().setActiveLayerId(null);
    }


    /**
     * Sends the finished stroke to the use case. If it succeeds, the presenter adds it to the
     * state and stateChanged() repaints it as a saved stroke.
     */
    private void finishStroke() {
        final List<Point2D.Double> points = new ArrayList<>(currentPoints);
        currentPoints.clear();

        if (freeDrawController != null) {
            final FreeDrawState state = freeDrawViewModel.getState();
            freeDrawController.execute(state.getActiveLayerId(), state.getCurrentColour(),
                    state.getCurrentWidth(), points);
        }
        repaint();
    }

    // Draw Shape

    /**
     * The square box the user has dragged out so far: {x, y, size}.
     */
    private double[] shapeBox() {
        final double dx = shapeEnd.x - shapeStart.x;
        final double dy = shapeEnd.y - shapeStart.y;
        final double size = Math.max(Math.abs(dx), Math.abs(dy));
        final double x = dx < 0 ? shapeStart.x - size : shapeStart.x;
        final double y = dy < 0 ? shapeStart.y - size : shapeStart.y;
        return new double[] {x, y, size};
    }

    /**
     * Sends the chosen shape, colour, width and dragged-out size to the Draw Shape use case.
     * A click (no drag) creates a default-sized shape centred on the click.
     */
    private void finishShape() {
        final double[] box = shapeBox();
        final double centreX;
        final double centreY;
        final double size;
        if (box[2] < MIN_DRAG_SIZE) {
            centreX = shapeStart.x;
            centreY = shapeStart.y;
            size = DEFAULT_SHAPE_SIZE;
        }
        else {
            centreX = box[0] + box[2] / 2;
            centreY = box[1] + box[2] / 2;
            size = box[2];
        }
        shapeStart = null;
        shapeEnd = null;

        if (drawShapeController != null) {
            final DrawShapeState state = drawShapeViewModel.getState();
            drawShapeController.execute(state.getSelectedShapeType(), state.getCurrentColour(),
                    state.getCurrentWidth(), centreX, centreY, size);
        }
        repaint();
    }

    // Move Shape

    /**
     * Picks up the top-most shape under the mouse.
     */
    private void startDraggingShapeAt(double x, double y) {
        final List<DrawnLayer> layers = canvasViewModel.getState().getLayers();
        final List<CanvasState.DrawnShape> shapes = new ArrayList<>();
        for (DrawnLayer layer : layers) {
            if (layer instanceof CanvasState.DrawnShape) {
                shapes.add((CanvasState.DrawnShape) layer);
            }
        }
        draggedShape = null;
        for (int i = shapes.size() - 1; i >= 0; i--) {
            if (shapes.get(i).contains(x, y)) {
                draggedShape = shapes.get(i);
                dragOffsetX = x - draggedShape.getX();
                dragOffsetY = y - draggedShape.getY();
                dragX = draggedShape.getX();
                dragY = draggedShape.getY();
                return;
            }
        }
    }

    /**
     * Sends the shape's new position to the Move Shape use case.
     */
    private void finishDraggingShape() {
        final CanvasState.DrawnShape shape = draggedShape;
        draggedShape = null;
        final boolean moved = dragX != shape.getX() || dragY != shape.getY();
        if (moved && moveShapeController != null) {
            moveShapeController.execute(shape.getLayerId(), dragX, dragY);
        }
        repaint();
    }

    // Move Stroke

    /**
     * Picks up the top-most stroke under the mouse.
     */
    private void startDraggingStrokeAt(double x, double y) {
        final List<DrawnLayer> layers = canvasViewModel.getState().getLayers();
        final List<CanvasState.DrawnStroke> strokes = new ArrayList<>();
        for (DrawnLayer layer : layers) {
            if (layer instanceof CanvasState.DrawnDrawing) {
                CanvasState.DrawnDrawing drawing = (CanvasState.DrawnDrawing) layer;
                strokes.addAll(drawing.getStrokes());
            }
        }
        draggedStroke = null;
        for (int i = strokes.size() - 1; i >= 0; i--) {
            if (strokes.get(i).isNear(x, y)) {
                draggedStroke = strokes.get(i);
                strokePressX = x;
                strokePressY = y;
                strokeDx = 0;
                strokeDy = 0;
                return;
            }
        }
    }

    /**
     * Sends how far the stroke was dragged to the Move Stroke use case.
     */
    private void finishDraggingStroke() {
        final CanvasState.DrawnStroke stroke = draggedStroke;
        draggedStroke = null;
        final boolean moved = strokeDx != 0 || strokeDy != 0;
        if (moved && moveStrokeController != null) {
            moveStrokeController.execute(stroke.getLayerId(), stroke.getStrokeId(), strokeDx, strokeDy);
        }
        repaint();
    }

    /**
     * The stroke's points shifted by the current drag
     */
    private List<Point2D.Double> shiftedPoints(List<Point2D.Double> points, double dx, double dy) {
        final List<Point2D.Double> shifted = new ArrayList<>();
        for (Point2D.Double p : points) {
            shifted.add(new Point2D.Double(p.x + dx, p.y + dy));
        }
        return shifted;
    }

    // Painting

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);   // paints the background colour
        final Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        final FreeDrawState freeDrawState = freeDrawViewModel.getState();
        final CanvasState canvasState = canvasViewModel.getState();

        for (DrawnLayer layer : canvasState.getLayers()) {
            if (!layer.isVisible()) {
                continue;
            }
            g2.setComposite(java.awt.AlphaComposite.getInstance(
                    java.awt.AlphaComposite.SRC_OVER, (float) layer.getTransparency()));
            if (layer instanceof CanvasState.DrawnDrawing) {
                // Strokes that have been saved by the use case
                CanvasState.DrawnDrawing drawing = (CanvasState.DrawnDrawing) layer;
                for (CanvasState.DrawnStroke stroke : drawing.getStrokes()) {
                    final List<Point2D.Double> points = stroke == draggedStroke
                            ? shiftedPoints(stroke.getPoints(), strokeDx, strokeDy) : stroke.getPoints();
                    paintStroke(g2, stroke.getColour(), stroke.getWidth(), points);
                }
            } else if (layer instanceof CanvasState.DrawnShape) {
                // Shapes (with the one being dragged drawn at the mouse position)
                CanvasState.DrawnShape shape = (CanvasState.DrawnShape) layer;
                final boolean dragging = shape == draggedShape;
                paintShape(g2, shape, dragging ? dragX : shape.getX(), dragging ? dragY : shape.getY());
            } else if (layer instanceof CanvasState.DrawnImage) {
                CanvasState.DrawnImage image = (CanvasState.DrawnImage) layer;
                if (image == draggedImage) {
                    g2.drawImage(image.getImage(), previewX, previewY, previewWidth, previewHeight, this);

                } else {
                    g2.drawImage(image.getImage(), image.getX(), image.getY(), this);
                }
            }
        }

        g2.setComposite(java.awt.AlphaComposite.SrcOver);

        // A dashed box around the shape being dragged (select tool)
        if (draggedShape != null) {
            final Graphics2D box = (Graphics2D) g2.create();
            box.setColor(new Color(40, 120, 220));
            box.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                    10f, new float[] {6f, 4f}, 0f));
            final double pad = 6 + draggedShape.getWidth() / 2;
            box.draw(new Rectangle2D.Double(dragX - pad, dragY - pad,
                    draggedShape.getSize() + 2 * pad, draggedShape.getSize() + 2 * pad));
            box.dispose();
        }

        // A dashed box around the stroke being dragged (select tool)
        if (draggedStroke != null) {
            final Path2D.Double path = new Path2D.Double();
            for (Point2D.Double p : shiftedPoints(draggedStroke.getPoints(), strokeDx, strokeDy)) {
                if (path.getCurrentPoint() == null) {
                    path.moveTo(p.x, p.y);
                }
                else {
                    path.lineTo(p.x, p.y);
                }
            }
            final Rectangle2D bounds = path.getBounds2D();
            final double pad = 6 + draggedStroke.getWidth() / 2;
            final Graphics2D box = (Graphics2D) g2.create();
            box.setColor(new Color(40, 120, 220));
            box.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                    10f, new float[] {6f, 4f}, 0f));
            box.draw(new Rectangle2D.Double(bounds.getX() - pad, bounds.getY() - pad,
                    bounds.getWidth() + 2 * pad, bounds.getHeight() + 2 * pad));
            box.dispose();
        }

        // The new shape being sized, so the user sees it while dragging
        if (shapeStart != null) {
            final double[] box = shapeBox();
            if (box[2] >= MIN_DRAG_SIZE) {
                final DrawShapeState shapeState = drawShapeViewModel.getState();
                paintShapeOutline(g2, shapeState.getSelectedShapeType(), shapeState.getCurrentColour(),
                        previewWidth(shapeState.getCurrentWidth()), box[0], box[1], box[2], true);
                // Shows a light dashed box for the area that is being dragged out
                final Graphics2D guide = (Graphics2D) g2.create();
                guide.setColor(new Color(150, 150, 150));
                guide.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                        10f, new float[] {4f, 4f}, 0f));
                guide.draw(new Rectangle2D.Double(box[0], box[1], box[2], box[2]));
                guide.dispose();
            }
        }

        // The stroke being drawn, so the user sees it while dragging
        if (!currentPoints.isEmpty()) {
            paintStroke(g2, freeDrawState.getCurrentColour(), freeDrawState.getCurrentWidth(), currentPoints);
        }

        if (colourPickedCallback != null && !sampling) {
            paintColourPickHint(g2);
        }
        if (draggedImage != null) {
            paintImageSelection(g2);
        }

        g2.dispose();
    }

    /**
     * While the eyedropper is on, there is a hint at the top, and a swatch of the colour under the mouse.
     */
    private void paintColourPickHint(Graphics2D g2) {
        final String hint = "Click a colour on the canvas  (Esc to cancel)";
        g2.setFont(getFont().deriveFont(Font.BOLD, 13f));
        final FontMetrics metrics = g2.getFontMetrics();
        final int width = metrics.stringWidth(hint) + 24;
        final int x = Math.max(8, (getVisibleRect().width - width) / 2) + getVisibleRect().x;
        final int y = getVisibleRect().y + 10;
        g2.setColor(new Color(30, 30, 30, 210));
        g2.fillRoundRect(x, y, width, 28, 12, 12);
        g2.setColor(Color.WHITE);
        g2.drawString(hint, x + 12, y + 19);

        if (mousePosition != null && colourUnderMouse != null) {
            final int sx = mousePosition.x + 14;
            final int sy = mousePosition.y + 14;
            g2.setColor(colourUnderMouse);
            g2.fillRect(sx, sy, 28, 28);
            g2.setStroke(new BasicStroke(2f));
            g2.setColor(Color.WHITE);
            g2.drawRect(sx, sy, 28, 28);
            g2.setStroke(new BasicStroke(1f));
            g2.setColor(Color.DARK_GRAY);
            g2.drawRect(sx - 1, sy - 1, 30, 30);
        }
    }

    /**
     * Draws one stroke by connecting its points into a Path2D.
     */
    private void paintStroke(Graphics2D g2, String colour, double width, List<Point2D.Double> points) {
        if (points.isEmpty()) {
            return;
        }
        g2.setColor(Color.decode(colour));

        // A single click has no line to draw, it will show a dot
        if (points.size() == 1) {
            final Point2D.Double p = points.get(0);
            g2.fill(new Ellipse2D.Double(p.x - width / 2, p.y - width / 2, width, width));
            return;
        }

        final Path2D.Double path = new Path2D.Double();
        path.moveTo(points.get(0).x, points.get(0).y);
        for (int i = 1; i < points.size(); i++) {
            path.lineTo(points.get(i).x, points.get(i).y);
        }

        // Round caps and joins make the line look smooth
        g2.setStroke(new BasicStroke((float) width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(path);
    }

    /**
     * Draws the outline of a circle, square, star or heart
     */
    private void paintShape(Graphics2D g2, CanvasState.DrawnShape shape, double x, double y) {
        paintShapeOutline(g2, shape.getShapeType(), shape.getColour(), shape.getWidth(), x, y, shape.getSize(), shape.isVisible());
    }

    /**
     * Draws the outline of the given shape type
     */
    private void paintShapeOutline(Graphics2D g2, String shapeType, String colour, double width,
                                   double x, double y, double size, boolean visible) {
        final java.awt.Shape outline;
        switch (shapeType) {
            case "CIRCLE":
                outline = new Ellipse2D.Double(x, y, size, size);
                break;
            case "SQUARE":
                outline = new Rectangle2D.Double(x, y, size, size);
                break;
            case "HEART":
                outline = createHeart(x, y, size);
                break;
            default:
                outline = createStar(x + size / 2, y + size / 2, size / 2);
                break;
        }
        g2.setColor(Color.decode(colour));
        g2.setStroke(new BasicStroke((float) width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(outline);
    }

    /**
     * The width to preview with (the width chosen in the Width dropdown)
     */
    private static double previewWidth(String width) {
        try {
            final double value = Double.parseDouble(width.trim());
            return value > 0 ? value : 1;
        }
        catch (NumberFormatException | NullPointerException ex) {
            return 1;
        }
    }

    /**
     * Builds the outline of a heart that fits inside a square on the canvas.
     * The square's top-left corner is at (x, y).
     *
     *  @param x the left edge of the square
     *  @param y the top edge of the square
     *  @param size the width and height of the square, in pixels
     *  @return the heart's outline
     */
    private static Path2D.Double createHeart(double x, double y, double size) {
        final int HEART_POINTS = 200;
        final double scale = size / 32;
        final double topGap = (size - 29 * scale) / 2;

        final Path2D.Double heart = new Path2D.Double();
        for (int i = 0; i <= HEART_POINTS; i++) {
            final double t = 2 * Math.PI * i / HEART_POINTS;
            final double curveX = 16 * Math.pow(Math.sin(t), 3);
            final double curveY = 13 * Math.cos(t) - 5 * Math.cos(2 * t) - 2 * Math.cos(3 * t) - Math.cos(4 * t);

            final double pointX = x + (curveX + 16) * scale;
            final double pointY = y + topGap + (12 - curveY) * scale;

            if (i == 0) {
                heart.moveTo(pointX, pointY);
            }
            else {
                heart.lineTo(pointX, pointY);
            }
        }
        heart.closePath();
        return heart;
    }

    /**
     * Builds the outline of a 5-pointed star centred at (cx, cy).
     *
     * @param cx the x coordinate of the star's centre
     * @param cy the y coordinate of the star's centre
     * @param outerRadius how far each tip is from the centre, in pixels
     * @return the star's outline
     */
    private static Path2D.Double createStar(double cx, double cy, double outerRadius) {
        final double innerRadius = outerRadius * 0.4;
        final Path2D.Double star = new Path2D.Double();
        for (int i = 0; i < 10; i++) {
            final double radius = i % 2 == 0 ? outerRadius : innerRadius;
            final double angle = -Math.PI / 2 + i * Math.PI / 5;
            final double px = cx + radius * Math.cos(angle);
            final double py = cy + radius * Math.sin(angle);
            if (i == 0) {
                star.moveTo(px, py);
            }
            else {
                star.lineTo(px, py);
            }
        }
        star.closePath();
        return star;
    }


    @Override
    public void stateChanged() {
        final FreeDrawState state = freeDrawViewModel.getState();
        if (state.getError() != null) {
            JOptionPane.showMessageDialog(this, state.getError(), "Can't draw here", JOptionPane.WARNING_MESSAGE);
            state.setError(null);
        }
        repaint();
    }

    private void shapeStateChanged() {
        final DrawShapeState state = drawShapeViewModel.getState();
        if (state.getError() != null) {
            JOptionPane.showMessageDialog(this, state.getError(), "Can't draw shape", JOptionPane.WARNING_MESSAGE);
            state.setError(null);
        }
        repaint();
    }

    // Image editing helpers


    private DrawnLayer getLayerAt(int x, int y) {
        List<DrawnLayer> layers = canvasViewModel.getState().getLayers();

        for (int i = layers.size() - 1; i >= 0; i--) {
            DrawnLayer layer = layers.get(i);

            if (!layer.isVisible()) {
                continue;
            }
            if (layer instanceof CanvasState.DrawnImage) {
                CanvasState.DrawnImage image = (CanvasState.DrawnImage) layer;
                if (x >= image.getX()
                        && x <= image.getX() + image.getImage().getWidth()
                        && y >= image.getY()
                        && y <= image.getY() + image.getImage().getHeight()) {
                    return image;
                }
            }
            else if (layer instanceof CanvasState.DrawnShape) {
                CanvasState.DrawnShape shape = (CanvasState.DrawnShape) layer;
                if (x >= shape.getX()
                        && x <= shape.getX() + shape.getSize()
                        && y >= shape.getY()
                        && y <= shape.getY() + shape.getSize()) {
                    return shape;
                }
            }
            else if (layer instanceof CanvasState.DrawnDrawing) {
                CanvasState.DrawnDrawing drawing = (CanvasState.DrawnDrawing) layer;
                for (CanvasState.DrawnStroke stroke : drawing.getStrokes()) {
                    if (stroke.isNear(x, y)) {
                        return drawing;
                    }
                }
            }
        }

        return null;
    }

    private CanvasState.DrawnImage getImageAt(int x, int y) {
        List<DrawnLayer> layers = canvasViewModel.getState().getLayers();
        List<CanvasState.DrawnImage> images = new ArrayList<>();

        for (DrawnLayer layer : layers) {
            if (layer instanceof CanvasState.DrawnImage) {
                images.add((CanvasState.DrawnImage) layer);
            }
        }

        for (int i = images.size() - 1; i >= 0; i--) {
            CanvasState.DrawnImage image = images.get(i);

            if (!image.isVisible()) {
                continue;
            }

            if (x >= image.getX()
                    && x <= image.getX() + image.getImage().getWidth()
                    && y >= image.getY()
                    && y <= image.getY() + image.getImage().getHeight()) {
                return image;
            }
        }
        return null;
    }

    private boolean isOnResizeHandle(CanvasState.DrawnImage image, int x, int y) {

        int handleX = image.getX() + image.getImage().getWidth() - HANDLE_SIZE;
        int handleY = image.getY() + image.getImage().getHeight() - HANDLE_SIZE;

        return x >= handleX && x <= handleX + HANDLE_SIZE
                && y >= handleY && y <= handleY + HANDLE_SIZE;
    }

    private void paintImageSelection(Graphics2D g2) {
        // Bounding box
        g2.setColor(Color.BLUE);
        g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                    10f, new float[]{4f, 4f}, 0f));

        g2.drawRect(previewX, previewY, previewWidth, previewHeight);

        // Bottom-right resize handle
        int handleX = previewX + previewWidth - HANDLE_SIZE;
        int handleY = previewY + previewHeight - HANDLE_SIZE;

        g2.setColor(Color.WHITE);
        g2.fillRect(handleX, handleY, HANDLE_SIZE, HANDLE_SIZE);

        g2.setColor(Color.BLUE);
        g2.drawRect(handleX, handleY, HANDLE_SIZE, HANDLE_SIZE);
    }
}
