package use_case.import_image;

import entity.Image;
import entity.Project;
import use_case.LoadedProjectDataAccessInterface;
import use_case.search_for_image.SearchForImageDataAccessInterface;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

public class ImportImageInteractor implements ImportImageInputBoundary {
    private final ImportImageDataAccessInterface imageDataAccessObject;
    private final LoadedProjectDataAccessInterface savedProjectsDataAccessObject;
    private final SearchForImageDataAccessInterface unsplashDataAccessObject;
    //private final EditHistory editHistory;
    private final ImportImageOutputBoundary importImagePresenter;

    public ImportImageInteractor(ImportImageDataAccessInterface imageDataAccessObject,
                                 LoadedProjectDataAccessInterface savedProjectsDataAccessObject,
                                 SearchForImageDataAccessInterface unsplashDataAccessObject,
                                 //EditHistory editHistory,
                                 ImportImageOutputBoundary presenter) {
        this.imageDataAccessObject = imageDataAccessObject;
        this.savedProjectsDataAccessObject = savedProjectsDataAccessObject;
        this.unsplashDataAccessObject = unsplashDataAccessObject;
        //this.editHistory = editHistory;
        this.importImagePresenter = presenter;
    }

    @Override
    public void execute(ImportImageInputData inputData) {
        File selectedFile = inputData.getSelectedFile();
        String projectId = inputData.getProjectID();

        if (!imageDataAccessObject.isValidImage(selectedFile)) {
            importImagePresenter.prepareFailView("Invalid image file.");
        }

        else {
            try {
                BufferedImage loadedImage = imageDataAccessObject.readImage(selectedFile);

                Path imagePath = imageDataAccessObject.saveImage(loadedImage, projectId);
                Project currentProject = savedProjectsDataAccessObject.getProject(projectId);
                String imageName = "Layer " + (currentProject.getCanvas().getLayers().size() + 1);
                Image image = new Image(imageName, imagePath.toString(), loadedImage);

                //CreateLayerCommand command = new CreateLayerCommand(currentProject.getCanvas(), image);
                //editHistory.executeCommand(command);

                ImportImageOutputData outputData = new ImportImageOutputData(currentProject.getCanvas());
                importImagePresenter.prepareSuccessView(outputData);

            } catch (IOException e) {
                importImagePresenter.prepareFailView("Failed to read or save image file.");
            }
        }
    }

    @Override
    public void execute(ImportOnlineImageInputData inputData) {
        String photoId = inputData.getPhotoId();
        String projectId = inputData.getProjectId();

        try {
            String[] photoDetails = unsplashDataAccessObject.getPhotoDetails(photoId);
            String imageUrl = photoDetails[0];
            String downloadLocation = photoDetails[1];

            unsplashDataAccessObject.trackDownload(downloadLocation);

            BufferedImage loadedImage = unsplashDataAccessObject.downloadImage(imageUrl);

            Path imagePath = imageDataAccessObject.saveImage(loadedImage, projectId);
            Project currentProject = savedProjectsDataAccessObject.getProject(projectId);
            String imageName = "Layer " + (currentProject.getCanvas().getLayers().size() + 1);
            Image image = new Image(imageName, imagePath.toString(), loadedImage);

            //CreateLayerCommand command = new CreateLayerCommand(currentProject.getCanvas(), image);
            //editHistory.executeCommand(command);

            ImportImageOutputData outputData = new ImportImageOutputData(currentProject.getCanvas());
            importImagePresenter.prepareSuccessView(outputData);

        } catch (IOException e) {importImagePresenter.prepareFailView("Unable to save the imported image.");

        } catch (RuntimeException e) {
            importImagePresenter.prepareFailView("Unable to retrieve or import the image.");
        }
    }
}
