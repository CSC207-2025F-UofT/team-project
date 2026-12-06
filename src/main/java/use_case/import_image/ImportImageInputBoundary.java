package use_case.import_image;

public interface ImportImageInputBoundary {

    void execute(ImportImageInputData inputData);

    void execute(ImportOnlineImageInputData inputData);
}
