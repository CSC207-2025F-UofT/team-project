package UseCases.JoinOrganization;

import Boundary.OutputBoundary;

public interface JoinOrganizationOutputBoundary extends OutputBoundary {
    void prepareSuccessView();

    void prepareFailView(String errorMessage);
}
