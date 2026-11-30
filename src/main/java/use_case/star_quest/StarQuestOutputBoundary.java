package use_case.star_quest;

public interface StarQuestOutputBoundary {

    void prepareSuccessView(StarQuestOutputData outputData);

    void prepareFailView(String errorMessage);
}
