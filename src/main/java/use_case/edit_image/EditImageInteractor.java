package use_case.edit_image;

import entity.Drawing;
import entity.Image;
import entity.Layer;
import entity.Project;
import use_case.InMemoryProjectDataAccessInterface;
import use_case.undo_redo.EditHistory;
import use_case.undo_redo.MoveLayerCommand;

import java.awt.*;
import java.awt.image.BufferedImage;

public class EditImageInteractor implements EditImageInputBoundary {

    private final InMemoryProjectDataAccessInterface projectDataAccessObject;
    private final EditImageOutputBoundary editImagePresenter;
    private final EditHistory editHistory;

    public EditImageInteractor(InMemoryProjectDataAccessInterface projectDataAccessObject,
                               EditImageOutputBoundary editImagePresenter,
                               EditHistory editHistory) {
        this.projectDataAccessObject = projectDataAccessObject;
        this.editImagePresenter = editImagePresenter;
        this.editHistory = editHistory;
    }

    @Override
    public void move(EditImageInputData inputData) {
        String imageId = inputData.getImageId();
        int x = inputData.getX();
        int y = inputData.getY();

        final Project project = projectDataAccessObject.getCurrentProject();
        Image image = findImage(project, imageId);

        if (image == null) {
            editImagePresenter.prepareFailView("Could not find this image.");
        } else if (x < 0| y < 0 |
                x > project.getCanvas().getWidth() - image.getEditedImage().getWidth() |
                y > project.getCanvas().getHeight()- - image.getEditedImage().getHeight()) {
            editImagePresenter.prepareFailView("The image cannot move outside of the canvas.");
        }
        else {

            MoveLayerCommand command = new MoveLayerCommand(image, x, y);
            editHistory.execute(command);

            MoveImageOutputData outputData = new MoveImageOutputData(imageId, x, y);
            editImagePresenter.prepareSuccessView(outputData);
        }
    }

    @Override
    public void scale(EditImageInputData inputData) {
        String imageId = inputData.getImageId();
        int width = inputData.getWidth();
        int height = inputData.getHeight();

        final Project project = projectDataAccessObject.getCurrentProject();
        Image image = findImage(project, imageId);

        if (image == null) {
            editImagePresenter.prepareFailView("Could not find this image.");
        } else if (width <= 0 | height <= 0) {
            editImagePresenter.prepareFailView("Image dimensions must be positive.");
        } else {
            BufferedImage scaledImage = scaleImage(image.getEditedImage(), width, height);
            image.setEditedImage(scaledImage);
            ScaleImageOutputData outputData = new ScaleImageOutputData(imageId, scaledImage);
            editImagePresenter.prepareSuccessView(outputData);
        }

    }


    private Image findImage(Project project, String imageId) {

        for (Layer layer : project.getCanvas().getLayers()) {
            if (imageId.equals(layer.getLayerId()) && layer instanceof Image) {
                return (Image) layer;
            }
        }
        return null;
    }

    private BufferedImage scaleImage(BufferedImage original, int newWidth, int newHeight) {
        BufferedImage scaled = new BufferedImage(
                newWidth,
                newHeight,
                BufferedImage.TYPE_INT_ARGB
        );

        Graphics2D g2 = scaled.createGraphics();
        g2.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BICUBIC
        );

        g2.drawImage(original, 0, 0, newWidth, newHeight, null);
        g2.dispose();

        return scaled;
    }
}