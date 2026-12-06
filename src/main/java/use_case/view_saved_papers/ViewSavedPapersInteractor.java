package use_case.view_saved_papers;

import entity.PaperLibrary;

public class ViewSavedPapersInteractor implements ViewSavedPapersInputBoundary {
    private final ViewSavedPapersDataAccessInterface dataAccess;
    private final ViewSavedPapersOutputBoundary outputBoundary;
    private final String userId;

    public ViewSavedPapersInteractor(ViewSavedPapersDataAccessInterface dataAccess,
                                     ViewSavedPapersOutputBoundary outputBoundary,
                                     String userId) {
        this.dataAccess = dataAccess;
        this.outputBoundary = outputBoundary;
        this.userId = userId;
    }

    @Override
    public void execute() {
        final PaperLibrary library = dataAccess.loadLibrary(userId);
        outputBoundary.prepareSuccessView(new ViewSavedPapersOutputData(library.getSavedUrls()));
    }
}
