package use_case.remove_paper;

import entity.PaperLibrary;

public interface RemovePaperDataAccessInterface {
    PaperLibrary loadLibrary(String userId);

    void saveLibrary(String userId, PaperLibrary library);
}
