package use_case.view_library_map;

public interface ViewLibraryMapOutputBoundary {

    void prepareSuccessView(ViewLibraryMapOutputData outputData);

    void prepareFailView(String errorMessage);
}
