package interface_adapter.view_saved_papers;

import use_case.view_saved_papers.ViewSavedPapersInputBoundary;

public class ViewSavedPapersController {
    private final ViewSavedPapersInputBoundary interactor;

    public ViewSavedPapersController(ViewSavedPapersInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute() {
        interactor.execute();
    }
}
