package interface_adapter.edit_image;

import entity.Image;
import use_case.edit_image.EditImageInputBoundary;
import use_case.edit_image.EditImageInputData;

public class EditImageController {

    private final EditImageInputBoundary interactor;

    public EditImageController(EditImageInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void move(String imageId, int x, int y, int width, int height) {
        EditImageInputData inputData = new EditImageInputData(imageId, x, y, width, height);
        interactor.move(inputData);
    }

    public void scale(String imageId, int x, int y, int width, int height) {
        EditImageInputData inputData = new EditImageInputData(imageId, x, y, width, height);
        interactor.scale(inputData);
    }
}
