
package interface_adapter.recommend;

import entity.SideQuest;
import interface_adapter.ViewManagerModel;
import use_case.recommend.RecommendOutputBoundary;
import use_case.recommend.RecommendOutputData;

import java.util.ArrayList;
import java.util.List;

/**
 * Turns the interactor's output into view-model state, and decides which
 * screen to show next.
 */
public class RecommendPresenter implements RecommendOutputBoundary {

    private final RecommendViewModel viewModel;
    private final ViewManagerModel viewManagerModel;

    public RecommendPresenter(RecommendViewModel viewModel,
                              ViewManagerModel viewManagerModel) {
        this.viewModel = viewModel;
        this.viewManagerModel = viewManagerModel;
    }

    @Override
    public void prepareSuccessView(RecommendOutputData outputData) {
        RecommendState state = viewModel.getState();
        state.setQuestSummaries(toSummaries(outputData.getRankedQuests()));
        state.setErrorMessage("");
        viewModel.setState(state);
        viewModel.firePropertyChanged();

        // Success: move on to the recommendation page
        viewManagerModel.setActiveView(RecommendViewModel.RECOMMENDATION_VIEW);
        viewManagerModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        RecommendState state = viewModel.getState();
        state.setQuestSummaries(List.of());
        state.setErrorMessage(errorMessage);
        viewModel.setState(state);
        viewModel.firePropertyChanged();
        // Failure: stay on the questionnaire, which shows the error message
    }

    private List<QuestSummary> toSummaries(List<SideQuest> quests) {
        List<QuestSummary> summaries = new ArrayList<>();
        for (SideQuest quest : quests) {
            summaries.add(new QuestSummary(
                    quest.getId(),
                    quest.getName(),
                    OptionLabels.label(quest.getExpectedTime()),
                    OptionLabels.label(quest.getBudget()),
                    quest.getExp(),
                    quest.isStarred()));
        }
        return summaries;
    }
}
