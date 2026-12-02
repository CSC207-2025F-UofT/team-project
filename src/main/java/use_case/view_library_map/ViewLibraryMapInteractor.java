package use_case.view_library_map;

import entity.Library;
import entity.LibraryLocation;

import java.util.List;

public class ViewLibraryMapInteractor
        implements ViewLibraryMapInputBoundary {

    private final ViewLibraryMapOutputBoundary presenter;
    private final LibraryLocationDataAccessInterface dao;

    public ViewLibraryMapInteractor(
            ViewLibraryMapOutputBoundary presenter,
            LibraryLocationDataAccessInterface dao) {

        this.presenter = presenter;
        this.dao = dao;
    }

    @Override
    public void execute(ViewLibraryMapInputData inputData) {

        if (inputData == null ||
                inputData.getMatchedLibrary() == null) {

            presenter.prepareFailView(
                    "No matched library found.");
            return;
        }

        Library matchedLibrary = inputData.getMatchedLibrary();

        LibraryLocation matchedLocation =
                dao.findByLibrary(matchedLibrary);

        if (matchedLocation == null) {
            presenter.prepareFailView(
                    "Library location could not be found.");
            return;
        }

        List<LibraryLocation> allLocations =
                dao.getAllLocations();

        ViewLibraryMapOutputData outputData =
                new ViewLibraryMapOutputData(
                        matchedLocation, allLocations);

        presenter.prepareSuccessView(outputData);
    }
}
