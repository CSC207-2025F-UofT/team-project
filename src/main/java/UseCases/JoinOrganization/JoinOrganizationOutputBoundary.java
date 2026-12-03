package UseCases.JoinOrganization;

import Boundary.OutputBoundary;

public interface JoinOrganizationOutputBoundary extends OutputBoundary {
    void prepareSuccessView(JoinOrganizationOutputData outputData);

    void prepareFailView(String errorMessage);
}
