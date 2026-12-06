package interface_adapter.open_project;

import interface_adapter.home.HomeViewModel;
import interface_adapter.ViewManagerModel;
import interface_adapter.canvas.CanvasState;
import interface_adapter.canvas.CanvasViewModel;
import interface_adapter.free_draw.FreeDrawState;
import interface_adapter.free_draw.FreeDrawViewModel;
import use_case.open_project.OpenProjectOutputBoundary;
import use_case.open_project.OpenProjectOutputData;
import use_case.open_project.OpenProjectOutputData.LayerData;
import use_case.open_project.OpenProjectOutputData.StrokeData;
import use_case.open_project.SavedProjectSummary;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class OpenProjectPresenter implements OpenProjectOutputBoundary {
    private final HomeViewModel home;
    private final CanvasViewModel canvas;
    private final FreeDrawViewModel drawing;
    private final ViewManagerModel views;

    public OpenProjectPresenter(HomeViewModel home, CanvasViewModel canvas,
            FreeDrawViewModel drawing, ViewManagerModel views) {
        this.home = home;
        this.canvas = canvas;
        this.drawing = drawing;
        this.views = views;
    }

    @Override
    public void prepareProjectListView(List<SavedProjectSummary> projects) {
        home.getState().setSavedProjects(projects);
        home.getState().setErrorMessage("");
        home.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String message) {
        home.getState().setErrorMessage(message);
        home.notifyStateChanged();
    }

    @Override
    public void prepareSuccessView(OpenProjectOutputData data) {
        display(data);
        views.setState(CanvasViewModel.VIEW_NAME);
        views.notifyViewChanged();
    }

    /** Also reused after editing so saved strokes are not dropped by Import Image. */
    public void display(OpenProjectOutputData data) {
        CanvasState state = canvas.getState();
        state.setProjectId(data.projectId);
        state.setTitle(data.projectName);
        state.setCanvasWidth(data.width);
        state.setCanvasHeight(data.height);
        state.setCanvasColour(Color.decode(data.backgroundColour));
        state.setErrorMessage("");
        List<String> names = new ArrayList<>();
        List<interface_adapter.canvas.DrawnLayer> rendered = new ArrayList<>();
        String active = drawing.getState().getActiveLayerId();
        boolean keepActive = false;
        for (LayerData layer : data.layers) {
            names.add(layer.name);
            keepActive |= layer.id.equals(active);
            if (layer.drawing) {
                List<CanvasState.DrawnStroke> strokes = new ArrayList<>();
                for (StrokeData stroke : layer.strokes) {
                    List<Point2D.Double> points = new ArrayList<>();
                    for (Point2D.Double point : stroke.points) {
                        points.add(new Point2D.Double(point.x + layer.x, point.y + layer.y));
                    }
                    strokes.add(new CanvasState.DrawnStroke(layer.id, stroke.id,
                            stroke.colour, stroke.width, points));
                }
                rendered.add(new CanvasState.DrawnDrawing(layer.id, layer.visible, strokes, layer.transparency));
            } else if (layer.shapeType != null) {
                rendered.add(new CanvasState.DrawnShape(layer.id, layer.shapeType, layer.shapeColour,
                        layer.shapeWidth, layer.shapeSize, layer.x, layer.y, layer.visible, layer.transparency));
            } else if (layer.image != null) {
                BufferedImage pixels = render(layer, data.width, data.height);
                rendered.add(new CanvasState.DrawnImage(pixels, layer.x, layer.y, layer.visible, layer.id));
            }
        }
        state.setLayerNames(names);
        state.setSelectedLayerName(null);
        state.setLayers(rendered);
        FreeDrawState freeState = drawing.getState();
        freeState.setLayerNames(names);
        freeState.setActiveLayerId(keepActive ? active : null);
        freeState.setError(null);
        drawing.notifyStateChanged();
        canvas.notifyStateChanged();
    }

    private BufferedImage render(LayerData layer, int width, int height) {
        int w = layer.image == null ? width : layer.image.getWidth();
        int h = layer.image == null ? height : layer.image.getHeight();
        BufferedImage pixels = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = pixels.createGraphics();
        try {
            graphics.setComposite(AlphaComposite.getInstance(
                    AlphaComposite.SRC_OVER, (float) layer.transparency));
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (layer.image != null) { graphics.drawImage(layer.image, 0, 0, null); }
            for (StrokeData stroke : layer.strokes) {
                graphics.setColor(Color.decode(stroke.colour));
                graphics.setStroke(new BasicStroke((float) stroke.width,
                        BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                if (stroke.points.size() == 1) {
                    Point2D.Double p = stroke.points.get(0);
                    graphics.fill(new Ellipse2D.Double(p.x - stroke.width / 2,
                            p.y - stroke.width / 2, stroke.width, stroke.width));
                } else if (!stroke.points.isEmpty()) {
                    Path2D path = new Path2D.Double();
                    path.moveTo(stroke.points.get(0).x, stroke.points.get(0).y);
                    for (int i = 1; i < stroke.points.size(); i++) {
                        path.lineTo(stroke.points.get(i).x, stroke.points.get(i).y);
                    }
                    graphics.draw(path);
                }
            }
        } finally { graphics.dispose(); }
        return pixels;
    }
}
