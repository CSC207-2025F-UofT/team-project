package use_case.organize_paper;

public interface OrganizePaperInputBoundary {
    void load();

    void execute(OrganizePaperInputData inputData);
}
