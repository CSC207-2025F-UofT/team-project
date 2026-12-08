package UseCases.ViewHomepage;

import Boundary.OutputBoundary;

public interface ViewHomepageOutputBoundary extends OutputBoundary {
    void prepareSuccessView(ViewHomepageOutputData outputData);
}
