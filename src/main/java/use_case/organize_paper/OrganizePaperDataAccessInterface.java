package use_case.organize_paper;

import entity.PaperLibrary;

public interface OrganizePaperDataAccessInterface {
    PaperLibrary loadLibrary(String userId);

    void saveLibrary(String userId, PaperLibrary library);
}
