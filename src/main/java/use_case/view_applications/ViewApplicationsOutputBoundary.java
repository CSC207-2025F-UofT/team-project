package use_case.view_applications;

import java.util.List;

public interface ViewApplicationsOutputBoundary {
    void prepareSuccessView(List<AdminApplicationDetails> applications);
    void prepareFailureView(String errorMessage);
}
