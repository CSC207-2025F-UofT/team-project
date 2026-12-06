package use_case.import_image;

import entity.Image;
import entity.Layer;
import entity.Project;
import use_case.LoadedProjectDataAccessInterface;
import use_case.search_for_image.SearchForImageDataAccessInterface;
import use_case.undo_redo.CreateLayerCommand;
import use_case.undo_redo.EditHistory;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class ImportImageInteractor implements ImportImageInputBoundary {
    private final ImportImageDataAccessInterface imageDataAccessObject;
    private final LoadedProjectDataAccessInterface savedProjectsDataAccessObject;
    private final SearchForImageDataAccessInterface unsplashDataAccessObject;
    private final EditHistory editHistory;
    private final ImportImageOutputBoundary importImagePresenter;

    public ImportImageInteractor(ImportImageDataAccessInterface imageDataAccessObject,
                                 LoadedProjectDataAccessInterface savedProjectsDataAccessObject,
                                 SearchForImageDataAccessInterface unsplashDataAccessObject,
                                 EditHistory editHistory,
                                 ImportImageOutputBoundary presenter) {
        this.imageDataAccessObject = imageDataAccessObject;
        this.savedProjectsDataAccessObject = savedProjectsDataAccessObject;
        this.unsplashDataAccessObject = unsplashDataAccessObject;
        this.editHistory = editHistory;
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
                Project currentProject = savedProjectsDataAccessObject.getProject(projectId);

                BufferedImage loadedImage = imageDataAccessObject.readImage(selectedFile);

                Image image = createImage(loadedImage, projectId, currentProject);

                CreateLayerCommand command = new CreateLayerCommand(currentProject.getCanvas(), image);
                editHistory.execute(command);

                final List<String> layerNames = new ArrayList<>();
                for (Layer layer : currentProject.getCanvas().getLayers()) {
                    layerNames.add(layer.getName());
                }

                ImportImageOutputData outputData = new ImportImageOutputData(image.getLayerId(), image.getEditedImage(),
                        layerNames);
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

            Project currentProject = savedProjectsDataAccessObject.getProject(projectId);

            BufferedImage loadedImage = unsplashDataAccessObject.downloadImage(imageUrl);

            Image image = createImage(loadedImage, projectId, currentProject);

            CreateLayerCommand command = new CreateLayerCommand(currentProject.getCanvas(), image);
            editHistory.execute(command);

            final List<String> layerNames = new ArrayList<>();
            for (Layer layer : currentProject.getCanvas().getLayers()) {
                layerNames.add(layer.getName());
            }

            ImportImageOutputData outputData = new ImportImageOutputData(image.getLayerId(), image.getEditedImage(),
                    layerNames);
            importImagePresenter.prepareSuccessView(outputData);

        } catch (IOException e) {importImagePresenter.prepareFailView("Unable to save the imported image.");

        } catch (RuntimeException e) {
            importImagePresenter.prepareFailView("Unable to retrieve or import the image.");
        }
    }


    private Image createImage(BufferedImage loadedImage, String projectId, Project currentProject) throws IOException {
        BufferedImage scaledImage = imageDataAccessObject.scaleImage(loadedImage, 500, 500);

        Path imagePath = imageDataAccessObject.saveImage(scaledImage, projectId);
        String imageName = "Layer " + (currentProject.getCanvas().getLayers().size() + 1);
        return new Image(imageName, imagePath.toString(), scaledImage);
    }
}
