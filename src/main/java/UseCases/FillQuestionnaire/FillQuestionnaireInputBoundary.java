package UseCases.FillQuestionnaire;

import Boundary.InputBoundary;

public interface FillQuestionnaireInputBoundary extends InputBoundary {
    /**
     * Executes the fill questionnaire use case.
     */
    void execute(FillQuestionnaireInputData inputData);
}
