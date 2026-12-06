package use_case.edit_image;

public interface EditImageOutputBoundary {

    void prepareSuccessView(MoveImageOutputData outputData);

    void prepareSuccessView(ScaleImageOutputData outputData);

    void prepareFailView(String errorMessage);
}
