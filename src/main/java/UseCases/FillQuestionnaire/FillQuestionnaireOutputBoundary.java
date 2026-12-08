package UseCases.FillQuestionnaire;

import Boundary.OutputBoundary;

public interface FillQuestionnaireOutputBoundary extends OutputBoundary{
    /**
     * Prepares the success view for the fill questionnaire use case.
     */
    void prepareSuccessView();

    /**
     * Prepares the failure view for the fill questionaire use case.
     */
    void prepareFailView(String errorMessage);

    /**
     * Switches to the homepage view.
     */
    void switchToHomepageView();
}
