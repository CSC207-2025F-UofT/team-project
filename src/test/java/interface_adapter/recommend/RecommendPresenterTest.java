package interface_adapter.recommend;

import entity.Location;
import entity.SideQuest;
import interface_adapter.ViewManagerModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.recommend.RecommendOutputData;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecommendPresenterTest {

    private RecommendViewModel viewModel;
    private ViewManagerModel viewManagerModel;
    private RecommendPresenter presenter;

    @BeforeEach
    void setUp() {
        viewModel = new RecommendViewModel();
        viewManagerModel = new ViewManagerModel();
        presenter = new RecommendPresenter(viewModel, viewManagerModel);
    }

    /**
     * expectedTime must be one of under_10_minutes, under_30_minutes, under_60_minutes,
     * over_60_minutes (SideQuest derives its EXP from it and rejects anything else).
     */
    private SideQuest quest(String name, String expectedTime, String budget) {
        return new SideQuest(name, "id-" + name, "indoor", budget, expectedTime,
                "Not Started", new Location(43.65, -79.38), List.of("coffee"),
                false, SideQuest.DEFAULT_QUEST);
    }

    private SideQuest starredQuest(String name) {
        return new SideQuest(name, "id-" + name, "indoor", "free", "under_10_minutes",
                "Not Started", new Location(43.65, -79.38), List.of("coffee"),
                true, SideQuest.DEFAULT_QUEST);
    }

    @Test
    void successCarriesQuestIdAndStarredFlag() {
        presenter.prepareSuccessView(new RecommendOutputData(List.of(
                quest("Plain", "under_10_minutes", "free"),
                starredQuest("Loved"))));

        List<QuestSummary> s = viewModel.getState().getQuestSummaries();
        assertEquals("id-Plain", s.get(0).getId());
        assertFalse(s.get(0).isStarred());
        assertEquals("id-Loved", s.get(1).getId());
        assertTrue(s.get(1).isStarred());
    }

    @Test
    void successPutsSummariesInStateInRankedOrder() {
        List<SideQuest> ranked = List.of(
                quest("Visit a new cafe", "under_30_minutes", "less_than_twenty"),
                quest("Take a sunset walk", "under_10_minutes", "free"));

        presenter.prepareSuccessView(new RecommendOutputData(ranked));

        List<QuestSummary> summaries = viewModel.getState().getQuestSummaries();
        assertEquals(2, summaries.size());
        assertEquals("Visit a new cafe", summaries.get(0).getName());
        assertEquals(40, summaries.get(0).getExp());   // under_30_minutes -> 40 EXP
        assertEquals("Take a sunset walk", summaries.get(1).getName());
        assertEquals(20, summaries.get(1).getExp());   // under_10_minutes -> 20 EXP
    }

    @Test
    void successShowsReadableTimeAndCostLabels() {
        presenter.prepareSuccessView(new RecommendOutputData(List.of(
                quest("A", "under_10_minutes", "free"),
                quest("B", "under_30_minutes", "less_than_twenty"),
                quest("C", "under_60_minutes", "less_than_fifty"),
                quest("D", "over_60_minutes", "over_fifty"))));

        List<QuestSummary> s = viewModel.getState().getQuestSummaries();
        assertEquals("Under 10 min", s.get(0).getTimeText());
        assertEquals("Free", s.get(0).getCostText());
        assertEquals("Under 30 min", s.get(1).getTimeText());
        assertEquals("Under $20", s.get(1).getCostText());
        assertEquals("Under 1 hour", s.get(2).getTimeText());
        assertEquals("Under $50", s.get(2).getCostText());
        assertEquals("Over 1 hour", s.get(3).getTimeText());
        assertEquals("Over $50", s.get(3).getCostText());
    }

    @Test
    void successFallsBackToRawCodeForUnknownBudget() {
        presenter.prepareSuccessView(new RecommendOutputData(List.of(
                quest("Odd one", "under_10_minutes", "mystery_budget"))));

        assertEquals("mystery_budget",
                viewModel.getState().getQuestSummaries().get(0).getCostText());
    }

    @Test
    void successClearsErrorAndSwitchesToRecommendationView() {
        viewModel.getState().setErrorMessage("old error");

        presenter.prepareSuccessView(new RecommendOutputData(List.of(
                quest("Try a new recipe", "under_60_minutes", "less_than_twenty"))));

        assertEquals("", viewModel.getState().getErrorMessage());
        assertEquals(RecommendViewModel.RECOMMENDATION_VIEW,
                viewManagerModel.getActiveView());
    }

    @Test
    void successFiresViewModelAndViewManagerEvents() {
        AtomicInteger viewModelEvents = new AtomicInteger();
        AtomicInteger viewManagerEvents = new AtomicInteger();
        viewModel.addPropertyChangeListener(e -> viewModelEvents.incrementAndGet());
        viewManagerModel.addPropertyChangeListener(e -> viewManagerEvents.incrementAndGet());

        presenter.prepareSuccessView(new RecommendOutputData(List.of(
                quest("Browse a bookshop", "under_30_minutes", "free"))));

        assertEquals(1, viewModelEvents.get());
        assertEquals(1, viewManagerEvents.get());
    }

    @Test
    void failSetsErrorMessageAndEmptiesList() {
        presenter.prepareFailView("No quests match. Try a bigger budget or more time.");

        assertEquals("No quests match. Try a bigger budget or more time.",
                viewModel.getState().getErrorMessage());
        assertTrue(viewModel.getState().getQuestSummaries().isEmpty());
    }

    @Test
    void failDoesNotChangeActiveView() {
        viewManagerModel.setActiveView(RecommendViewModel.QUESTIONNAIRE_VIEW);

        presenter.prepareFailView("Please answer all questions.");

        assertEquals(RecommendViewModel.QUESTIONNAIRE_VIEW,
                viewManagerModel.getActiveView());
    }

    @Test
    void failFiresViewModelEventButNotViewManagerEvent() {
        AtomicInteger viewModelEvents = new AtomicInteger();
        AtomicInteger viewManagerEvents = new AtomicInteger();
        viewModel.addPropertyChangeListener(e -> viewModelEvents.incrementAndGet());
        viewManagerModel.addPropertyChangeListener(e -> viewManagerEvents.incrementAndGet());

        presenter.prepareFailView("Please answer all questions.");

        assertEquals(1, viewModelEvents.get());
        assertEquals(0, viewManagerEvents.get());
    }

    @Test
    void failAfterSuccessClearsPreviousResults() {
        presenter.prepareSuccessView(new RecommendOutputData(List.of(
                quest("Find a new trail", "under_60_minutes", "free"))));
        assertEquals(1, viewModel.getState().getQuestSummaries().size());

        presenter.prepareFailView("No quests match. Try a bigger budget or more time.");

        assertTrue(viewModel.getState().getQuestSummaries().isEmpty());
    }
}