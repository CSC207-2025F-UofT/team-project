package use_case.view_saved_papers;

import entity.PaperLibrary;

public interface ViewSavedPapersDataAccessInterface {
    PaperLibrary loadLibrary(String userId);
}
