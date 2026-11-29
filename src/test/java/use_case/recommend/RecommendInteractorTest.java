
package use_case.recommend;

import entity.Location;
import entity.SideQuest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Runs the real RecommendInteractor and RecommendationEngine against hand-made quests.
 * Time and budget are written as the literal codes SideQuest uses, so these tests also
 * fail if UserPreferences' constants drift away from the quest data.
 */
class RecommendInteractorTest {

    private static final String NO_MATCH = "No quests match. Try a bigger budget or more time.";

    private List<SideQuest> quests;
    private FakePresenter presenter;
    private RecommendInteractor interactor;

    @BeforeEach
    void setUp() {
        quests = new ArrayList<>();
        presenter = new FakePresenter();
        QuestDataAccess dataAccess = new QuestDataAccess() {
            @Override
            public List<SideQuest> getAllQuests() {
                return quests;
            }

            @Override
            public List<String> getAllTags() {
                return List.of();
            }
        };
        interactor = new RecommendInteractor(dataAccess, presenter);
    }

    private void addQuest(String name, String isIndoor, String expectedTime,
                          String budget, String... interests) {
        quests.add(new SideQuest(name, "id-" + name, isIndoor, budget, expectedTime,
                "Not Started", new Location(43.65, -79.38), List.of(interests),
                false, SideQuest.DEFAULT_QUEST));
    }

    private RecommendInputData input(List<String> interests, String activity,
                                     String time, String budget) {
        return new RecommendInputData(interests, activity, time, budget);
    }

    private List<String> rankedNames() {
        List<String> names = new ArrayList<>();
        for (SideQuest quest : presenter.success.getRankedQuests()) {
            names.add(quest.getName());
        }
        return names;
    }

    // ----- validation ---------------------------------------------------------------------

    @Test
    void missingAnswerFailsWithMessage() {
        addQuest("A", "indoor", "under_10_minutes", "free");

        interactor.execute(input(List.of(), null, "over_60_minutes", "over_fifty"));

        assertEquals("Please answer all questions.", presenter.failure);
        assertNull(presenter.success);
    }

    @Test
    void missingBudgetFailsWithMessage() {
        interactor.execute(input(List.of(), "either", "over_60_minutes", null));

        assertEquals("Please answer all questions.", presenter.failure);
    }

    @Test
    void tooManyInterestsFailsWithMessage() {
        List<String> eleven = List.of("1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11");

        interactor.execute(input(eleven, "either", "over_60_minutes", "over_fifty"));

        assertEquals("Please choose at most 10 interests.", presenter.failure);
        assertNull(presenter.success);
    }

    @Test
    void exactlyTenInterestsAreAccepted() {
        addQuest("A", "indoor", "under_10_minutes", "free");
        List<String> ten = List.of("1", "2", "3", "4", "5", "6", "7", "8", "9", "10");

        interactor.execute(input(ten, "either", "over_60_minutes", "over_fifty"));

        assertNull(presenter.failure);
        assertEquals(List.of("A"), rankedNames());
    }

    // ----- filtering ----------------------------------------------------------------------

    @Test
    void shorterAndCheaperQuestsFitWithinTheUsersLimits() {
        addQuest("Quick and free", "indoor", "under_10_minutes", "free");
        addQuest("Half hour, under 20", "indoor", "under_30_minutes", "less_than_twenty");

        interactor.execute(input(List.of(), "either", "under_60_minutes", "less_than_fifty"));

        assertEquals(2, rankedNames().size());
    }

    @Test
    void questsOverTheTimeLimitAreExcluded() {
        addQuest("Fits", "indoor", "under_30_minutes", "free");
        addQuest("Too long", "indoor", "over_60_minutes", "free");

        interactor.execute(input(List.of(), "either", "under_30_minutes", "over_fifty"));

        assertEquals(List.of("Fits"), rankedNames());
    }

    @Test
    void questsOverTheBudgetAreExcluded() {
        addQuest("Fits", "indoor", "under_10_minutes", "less_than_twenty");
        addQuest("Too pricey", "indoor", "under_10_minutes", "less_than_fifty");

        interactor.execute(input(List.of(), "either", "over_60_minutes", "less_than_twenty"));

        assertEquals(List.of("Fits"), rankedNames());
    }

    @Test
    void untouchedQuestionnaireDefaultsShowEveryQuest() {
        addQuest("A", "indoor", "under_10_minutes", "free");
        addQuest("B", "outdoor", "under_60_minutes", "less_than_fifty");
        addQuest("C", "either", "over_60_minutes", "over_fifty");

        // the questionnaire preselects: either / over an hour / over $50
        interactor.execute(input(List.of(), "either", "over_60_minutes", "over_fifty"));

        assertEquals(3, rankedNames().size());
    }

    @Test
    void noMatchingQuestsFailsWithMessage() {
        addQuest("Long one", "indoor", "over_60_minutes", "free");

        interactor.execute(input(List.of(), "either", "under_10_minutes", "free"));

        assertEquals(NO_MATCH, presenter.failure);
        assertNull(presenter.success);
    }

    @Test
    void emptyQuestListFailsWithMessage() {
        interactor.execute(input(List.of(), "either", "over_60_minutes", "over_fifty"));

        assertEquals(NO_MATCH, presenter.failure);
    }

    // ----- ranking ------------------------------------------------------------------------

    @Test
    void moreMatchingInterestsRankHigher() {
        addQuest("No match", "indoor", "under_30_minutes", "free", "art");
        addQuest("Half match", "indoor", "under_30_minutes", "free", "coffee");
        addQuest("Full match", "indoor", "under_30_minutes", "free", "coffee", "hiking");

        interactor.execute(input(List.of("coffee", "hiking"), "either",
                "under_30_minutes", "free"));

        assertEquals(List.of("Full match", "Half match", "No match"), rankedNames());
    }

    @Test
    void matchingActivityTypeRanksHigher() {
        addQuest("Indoor", "indoor", "under_30_minutes", "free");
        addQuest("Outdoor", "outdoor", "under_30_minutes", "free");
        addQuest("Either", "either", "under_30_minutes", "free");

        interactor.execute(input(List.of(), "outdoor", "under_30_minutes", "free"));

        // "Outdoor" and "Either" tie, so only the position of "Indoor" is certain
        assertEquals(3, rankedNames().size());
        assertEquals("Indoor", rankedNames().get(2));
    }

    @Test
    void interestMatchBeatsActivityMatch() {
        addQuest("Interest only", "indoor", "under_30_minutes", "free", "coffee");
        addQuest("Activity only", "outdoor", "under_30_minutes", "free", "art");

        // interest match = 5 points, activity match = 2 points
        interactor.execute(input(List.of("coffee"), "outdoor", "under_30_minutes", "free"));

        assertEquals(List.of("Interest only", "Activity only"), rankedNames());
    }

    @Test
    void successDoesNotCallFailView() {
        addQuest("A", "indoor", "under_10_minutes", "free");

        interactor.execute(input(List.of(), "either", "over_60_minutes", "over_fifty"));

        assertTrue(presenter.success != null);
        assertNull(presenter.failure);
    }

    private static class FakePresenter implements RecommendOutputBoundary {
        RecommendOutputData success;
        String failure;

        @Override
        public void prepareSuccessView(RecommendOutputData outputData) {
            success = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            failure = errorMessage;
        }
    }
}