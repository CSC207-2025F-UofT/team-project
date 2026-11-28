package interface_adapter.recommend;

import java.util.List;

/** Everything the questionnaire and recommendation screens need to display. */
public class RecommendState {
    private List<QuestSummary> questSummaries = List.of();
    private String errorMessage = "";

    public List<QuestSummary> getQuestSummaries() {
        return questSummaries;
    }

    public void setQuestSummaries(List<QuestSummary> questSummaries) {
        this.questSummaries = List.copyOf(questSummaries);
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}