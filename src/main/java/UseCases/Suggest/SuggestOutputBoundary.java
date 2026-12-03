package UseCases.Suggest;

import Boundary.OutputBoundary;

public interface SuggestOutputBoundary extends OutputBoundary {
    void prepareSuggestion(SuggestOutputData data);
}
