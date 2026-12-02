package use_case.open_project;

import java.util.List;

public interface OpenProjectOutputBoundary {
    void prepareProjectListView(List<SavedProjectSummary> projects);
    void prepareSuccessView(OpenProjectOutputData outputData);
    void prepareFailView(String message);
}
