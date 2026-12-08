package UseCases.JoinOrganization;

import Boundary.OutputBoundary;

public interface JoinOrganizationOutputBoundary extends OutputBoundary {
    void prepareSuccessView(); //TODO: need argument? JoinOrganizationOutputData outputData

    void prepareFailView(String errorMessage);
}
