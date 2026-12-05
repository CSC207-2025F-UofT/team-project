package use_case.questionnaire;

public interface QuestionnaireOutputBoundary {
    void presentOptions(QuestionnaireOutputData outputData);
    void switchTo(String viewName);
}
