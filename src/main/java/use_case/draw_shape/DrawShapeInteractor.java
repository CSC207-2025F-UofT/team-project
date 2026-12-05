package use_case.draw_shape;

import use_case.undo_redo.*;

import entity.Layer;
import entity.Project;
import entity.Shape;
import entity.ShapeType;

import java.util.ArrayList;
import java.util.List;

/**
 * The Draw Shape Interactor. Draws the chosen shape on the canvas as a new layer,
 * at the position and size the user dragged out.
 */
public class DrawShapeInteractor implements DrawShapeInputBoundary {

    private final DrawShapeDataAccessInterface projectDataAccessObject;
    private final EditHistory editHistory;
    private final DrawShapeOutputBoundary drawShapePresenter;

    public DrawShapeInteractor(DrawShapeDataAccessInterface dao, DrawShapeOutputBoundary presenter) {
        this(dao, presenter, new EditHistory());
    }

    public DrawShapeInteractor(DrawShapeDataAccessInterface drawShapeDataAccessInterface,
                               DrawShapeOutputBoundary drawShapeOutputBoundary, EditHistory editHistory) {
        this.editHistory = java.util.Objects.requireNonNull(editHistory);
        this.projectDataAccessObject = drawShapeDataAccessInterface;
        this.drawShapePresenter = drawShapeOutputBoundary;
    }

    @Override
    public void execute(DrawShapeInputData drawShapeInputData) {
        final Project project = projectDataAccessObject.getCurrentProject();
        final ShapeType type = parseShapeType(drawShapeInputData.getShapeType());
        final Double width = parseWidth(drawShapeInputData.getWidth());

        if (project == null) {
            drawShapePresenter.prepareFailView("No project is open.");
        }
        else if (type == null) {
            drawShapePresenter.prepareFailView("Please choose a circle, square, star or heart.");
        }
        else if (width == null) {
            drawShapePresenter.prepareFailView("Width must be a positive number.");
        }
        else if (drawShapeInputData.getSize() <= 0) {
            drawShapePresenter.prepareFailView("Shape size must be positive.");
        }
        else {
            try {
                final String name = "Layer " + (project.getCanvas().getLayers().size() + 1);
                final Shape shape = new Shape(name, type, drawShapeInputData.getColour(), width,
                        drawShapeInputData.getSize());
                shape.centreAt(drawShapeInputData.getCentreX(), drawShapeInputData.getCentreY());

                editHistory.execute(new CreateLayerCommand(project.getCanvas(), shape));
                projectDataAccessObject.save(project);

                final List<String> layerNames = new ArrayList<>();
                for (Layer layer : project.getCanvas().getLayers()) {
                    layerNames.add(layer.getName());
                }

                final DrawShapeOutputData drawShapeOutputData = new DrawShapeOutputData(
                        shape.getLayerId(), shape.getType().name(), shape.getColour(), shape.getWidth(),
                        shape.getSize(), shape.getX(), shape.getY(), layerNames);
                drawShapePresenter.prepareSuccessView(drawShapeOutputData);
            }
            catch (IllegalArgumentException ex) {
                drawShapePresenter.prepareFailView(ex.getMessage());
            }
        }
    }

    /**
     * @return the shape type, or null if it isn't one of the supported shapes
     */
    private static ShapeType parseShapeType(String shapeType) {
        if (shapeType == null) {
            return null;
        }
        try {
            return ShapeType.valueOf(shapeType.trim().toUpperCase());
        }
        catch (IllegalArgumentException ex) {
            return null;
        }
    }

    /**
     * @return the width as a number, or null if it isn't a positive number
     */
    private static Double parseWidth(String width) {
        if (width == null) {
            return null;
        }
        try {
            final double value = Double.parseDouble(width.trim());
            return value > 0 ? value : null;
        }
        catch (NumberFormatException ex) {
            return null;
        }
    }
}
