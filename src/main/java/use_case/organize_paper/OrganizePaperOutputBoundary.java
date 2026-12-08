package use_case.organize_paper;

public interface OrganizePaperOutputBoundary {
    void prepareLibraryView(OrganizePaperOutputData data);

    void prepareSuccessView(OrganizePaperOutputData data);

    void prepareFailView(String message);
}
