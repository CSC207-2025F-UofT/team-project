package view.homepage;

import interface_adapter.recommend.QuestSummary;
import interface_adapter.recommend.RecommendViewModel;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Keeps the home page's "Recommended for you" row in sync with the RecommendViewModel.
 * Whenever the use case produces new results, the first few appear as carousel cards.
 * HomePageView itself stays free of view-model code: it only has showRecommendedQuests(...).
 */
public final class RecommendedCarouselBinder {

    private static final int MAX_CARDS = 6;

    private final HomePageView homePageView;
    private final RecommendViewModel viewModel;
    private final Consumer<QuestSummary> onViewQuest;
    private final BiConsumer<QuestSummary, Boolean> onFavoriteChange;

    /**
     * @param onViewQuest      called with the quest whose card's "View Quest" button was pressed
     * @param onFavoriteChange called with the quest and its new starred state when a heart is toggled
     */
    public RecommendedCarouselBinder(HomePageView homePageView, RecommendViewModel viewModel,
                                     Consumer<QuestSummary> onViewQuest,
                                     BiConsumer<QuestSummary, Boolean> onFavoriteChange) {
        this.homePageView = homePageView;
        this.viewModel = viewModel;
        this.onViewQuest = onViewQuest;
        this.onFavoriteChange = onFavoriteChange;
        viewModel.addPropertyChangeListener(event -> refresh());
        refresh();
    }

    private void refresh() {
        List<QuestSummary> summaries = viewModel.getState().getQuestSummaries();
        List<HomePageView.RecommendedQuest> cards = new ArrayList<>();
        for (QuestSummary summary : summaries.subList(0, Math.min(MAX_CARDS, summaries.size()))) {
            cards.add(new HomePageView.RecommendedQuest(summary.getName(),
                    () -> onViewQuest.accept(summary),
                    starred -> onFavoriteChange.accept(summary, starred)));
        }
        homePageView.showRecommendedQuests(cards);
    }
}