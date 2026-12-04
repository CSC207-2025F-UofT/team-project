package view;

import interface_adapter.canvas.CanvasState;
import interface_adapter.canvas.CanvasViewModel;
import interface_adapter.free_draw.FreeDrawController;
import interface_adapter.free_draw.FreeDrawState;
import interface_adapter.free_draw.FreeDrawViewModel;
import interface_adapter.free_draw.FreeDrawViewModelListener;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * The drawing surface in the middle of the Canvas View.
 * Records the mouse while the user drags, shows the stroke as it's drawn,
 * and sends the finished stroke to the Free Draw controller when the mouse is released.
 */
public class DrawingPanel extends JPanel implements FreeDrawViewModelListener {

    private final CanvasViewModel canvasViewModel;
    private final FreeDrawViewModel freeDrawViewModel;
    private FreeDrawController freeDrawController;

    private boolean drawingEnabled;

    // Eyedropper
    private Consumer<Color> colourPickedCallback;
    private Color colourUnderMouse;
    private Point mousePosition;
    private boolean sampling;

    // The stroke the user is drawing right now (before the mouse is released)
    private final List<Point2D.Double> currentPoints = new ArrayList<>();

    public DrawingPanel(CanvasViewModel canvasViewModel, FreeDrawViewModel freeDrawViewModel) {
        this.canvasViewModel = canvasViewModel;
        this.freeDrawViewModel = freeDrawViewModel;
        freeDrawViewModel.addListener(this);

        final MouseAdapter mouseHandler = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (colourPickedCallback != null) {
                    // Eyedropper click (right-click cancels, any other click picks the colour)
                    finishPickingColour(SwingUtilities.isRightMouseButton(e) ? null : colourAt(e.getX(), e.getY()));
                    return;
                }
                if (!drawingEnabled) {
                    return;
                }
                currentPoints.clear();
                currentPoints.add(new Point2D.Double(e.getX(), e.getY()));
                repaint();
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
                if (!drawingEnabled || currentPoints.isEmpty()) {
                    return;
                }
                addPointIfMoved(e.getX(), e.getY());
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (!drawingEnabled || currentPoints.isEmpty()) {
                    return;
                }
                addPointIfMoved(e.getX(), e.getY());
                finishStroke();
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
        setDrawingEnabled(drawingEnabled);
        repaint();
        callback.accept(colour);
    }

    /**
     * The colour of the canvas at (x, y), this includes background, images and strokes.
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

    public void setFreeDrawController(FreeDrawController freeDrawController) {
        this.freeDrawController = freeDrawController;
    }

    /**
     * Turns drawing on or off, e.g. when the user picks the Draw tool or another tool.
     */
    public void setDrawingEnabled(boolean drawingEnabled) {
        this.drawingEnabled = drawingEnabled;
        setCursor(drawingEnabled
                ? Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR)
                : Cursor.getDefaultCursor());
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

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);   // paints the background colour
        final Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // Imported images, from the canvas state
        for (CanvasState.DrawnImage image : canvasViewModel.getState().getImages()) {
            if (image.isVisible()) {
                g2.drawImage(image.getImage(), image.getX(), image.getY(), this);
            }
        }

        final FreeDrawState state = freeDrawViewModel.getState();

        // Strokes that have been saved by the use case
        for (FreeDrawState.DrawnStroke stroke : state.getDrawnStrokes()) {
            paintStroke(g2, stroke.getColour(), stroke.getWidth(), stroke.getPoints());
        }

        // The stroke being drawn right now, so the user sees it while dragging
        if (!currentPoints.isEmpty()) {
            paintStroke(g2, state.getCurrentColour(), state.getCurrentWidth(), currentPoints);
        }

        if (colourPickedCallback != null && !sampling) {
            paintColourPickHint(g2);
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

    @Override
    public void stateChanged() {
        final FreeDrawState state = freeDrawViewModel.getState();
        if (state.getError() != null) {
            JOptionPane.showMessageDialog(this, state.getError(), "Can't draw here", JOptionPane.WARNING_MESSAGE);
            state.setError(null);
        }
        repaint();
    }
}
