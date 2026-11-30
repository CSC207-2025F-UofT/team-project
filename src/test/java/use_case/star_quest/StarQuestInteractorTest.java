package use_case.star_quest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.support.FakeSideQuestDataAccess;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class StarQuestInteractorTest {

    private final Set<String> stars = new HashSet<>();
    private FakePresenter presenter;
    private StarQuestInteractor interactor;

    @BeforeEach
    void setUp() {
        FakeSideQuestDataAccess quests = new FakeSideQuestDataAccess();
        quests.add("1", FakeSideQuestDataAccess.quest("Try pho", 40));
        presenter = new FakePresenter();
        StarQuestDataAccessInterface storage = (username, questId, starred) -> {
            if (starred) {
                stars.add(username + "/" + questId);
            } else {
                stars.remove(username + "/" + questId);
            }
        };
        interactor = new StarQuestInteractor(storage, quests::getSideQuest, presenter);
    }

    @Test
    void starsQuestForThatUser() {
        interactor.execute(new StarQuestInputData("daniel", "1", true));

        assertEquals(Set.of("daniel/1"), stars);
        assertEquals("1", presenter.success.getQuestId());
        assertEquals("Try pho", presenter.success.getQuestName());
        assertTrue(presenter.success.isStarred());
        assertNull(presenter.error);
    }

    @Test
    void unstarsQuest() {
        stars.add("daniel/1");
        interactor.execute(new StarQuestInputData("daniel", "1", false));

        assertTrue(stars.isEmpty());
        assertFalse(presenter.success.isStarred());
    }

    @Test
    void failsForUnknownQuest() {
        interactor.execute(new StarQuestInputData("daniel", "missing", true));

        assertEquals("This quest no longer exists.", presenter.error);
        assertTrue(stars.isEmpty());
    }

    @Test
    void failsWithoutUser() {
        interactor.execute(new StarQuestInputData(" ", "1", true));
        assertEquals("Please log in to star quests.", presenter.error);

        presenter = new FakePresenter();
        interactor = new StarQuestInteractor((u, q, s) -> fail("must not save"), id -> null, presenter);
        interactor.execute(new StarQuestInputData(null, "1", true));
        assertEquals("Please log in to star quests.", presenter.error);
    }

    private static class FakePresenter implements StarQuestOutputBoundary {
        StarQuestOutputData success;
        String error;

        @Override
        public void prepareSuccessView(StarQuestOutputData outputData) {
            success = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }
}
