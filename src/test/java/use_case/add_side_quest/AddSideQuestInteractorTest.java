package use_case.add_side_quest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import entity.Location;
import entity.SideQuest;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AddSideQuestInteractorTest {
    private static final Location ROBARTS = new Location(43.6645, -79.3996);

    private final FakeStorage storage = new FakeStorage();
    private final RecordingPresenter presenter = new RecordingPresenter();
    private final AddSideQuestInteractor interactor = new AddSideQuestInteractor(storage, presenter);

    /** Keeps quests in a list instead of the CSV, and can pretend saving blew up. */
    private static class FakeStorage implements AddSideQuestDataAccessInterface {
        private final List<SideQuest> saved = new ArrayList<>();
        private boolean failOnSave;

        @Override
        public void save(SideQuest sideQuest) {
            if (failOnSave) {
                throw new IllegalStateException("disk full or whatever");
            }
            saved.add(sideQuest);
        }

        @Override
        public List<SideQuest> getAllQuests() {
            return new ArrayList<>(saved);
        }

        @Override
        public SideQuest getQuestById(String id) {
            return null;
        }

        @Override
        public List<String> getAllTags() {
            return List.of();
        }

        @Override
        public String getNextId() {
            return String.valueOf(saved.size() + 1);
        }
    }

    /** Just remembers what the interactor told it. */
    private static class RecordingPresenter implements AddSideQuestOutputBoundary {
        private AddSideQuestOutputData success;
        private String error;

        @Override
        public void prepareSuccessView(AddSideQuestOutputData outputData) {
            success = outputData;
        }

        @Override
        public void prepareFailView(String error) {
            this.error = error;
        }
    }

    private static AddSideQuestInputData input(String description, String isIndoor, double budget,
                                               double minutes, Location location, List<String> interests) {
        return new AddSideQuestInputData(description, isIndoor, budget, minutes, location, interests);
    }

    private static AddSideQuestInputData validInput() {
        return input("Study at Robarts", "indoor", 0, 45, ROBARTS, List.of("academic", "library"));
    }

    private void assertFailsWith(String expectedError, AddSideQuestInputData inputData) {
        interactor.execute(inputData);

        assertEquals(expectedError, presenter.error);
        assertNull(presenter.success);
        assertTrue(storage.saved.isEmpty());
    }

    @Test
    void validQuestGetsSavedAndReported() {
        interactor.execute(validInput());

        assertEquals(1, storage.saved.size());
        SideQuest quest = storage.saved.get(0);
        assertEquals("Study at Robarts", quest.getName());
        assertEquals("1", quest.getId());
        assertEquals("indoor", quest.getIsIndoor());
        assertEquals("not started", quest.getProgressLevel());
        assertEquals(ROBARTS, quest.getLocation());
        assertEquals(List.of("academic", "library"), quest.getInterests());
        assertEquals(SideQuest.CUSTOM_QUEST, quest.getQuestType());

        assertNull(presenter.error);
        assertEquals("1", presenter.success.getQuestId());
        assertEquals("Study at Robarts", presenter.success.getQuestName());
        assertEquals(60, presenter.success.getExp());
    }

    @ParameterizedTest
    @CsvSource({"0, free", "19.99, less_than_twenty", "20, less_than_fifty", "50, over_fifty"})
    void budgetGoesIntoTheRightCategory(double budget, String expectedCategory) {
        interactor.execute(input("Grab lunch", "either", budget, 45, ROBARTS, List.of("food")));

        assertEquals(expectedCategory, storage.saved.get(0).getBudget());
    }

    @ParameterizedTest
    @CsvSource({"9.5, under_10_minutes, 20", "10, under_30_minutes, 40", "30, under_60_minutes, 60",
        "60, over_60_minutes, 100"})
    void timeGoesIntoTheRightCategoryAndXp(double minutes, String expectedCategory, int expectedExp) {
        interactor.execute(input("Go for a walk", "outdoor", 0, minutes, ROBARTS, List.of("nature")));

        assertEquals(expectedCategory, storage.saved.get(0).getExpectedTime());
        assertEquals(expectedExp, presenter.success.getExp());
    }

    @Test
    void emptyDescriptionFails() {
        assertFailsWith("Please enter a description for your Side Quest.",
                input("", "indoor", 0, 45, ROBARTS, List.of("food")));
    }

    @Test
    void negativeBudgetFails() {
        assertFailsWith("Budget cannot be a negative value.",
                input("Grab lunch", "indoor", -1, 45, ROBARTS, List.of("food")));
    }

    @Test
    void missingLocationFails() {
        assertFailsWith("Please select a location in which your Side Quest occurred at.",
                input("Grab lunch", "indoor", 5, 45, null, List.of("food")));
    }

    @Test
    void moreThanFiveInterestsFails() {
        assertFailsWith("Please select up to 5 tags.",
                input("Grab lunch", "indoor", 5, 45, ROBARTS, List.of("a", "b", "c", "d", "e", "f")));
    }

    @Test
    void storageBlowingUpShowsAnErrorInsteadOfCrashing() {
        storage.failOnSave = true;

        interactor.execute(validInput());

        assertEquals("Your Side Quest couldn't be saved. Please try again.", presenter.error);
        assertNull(presenter.success);
    }
}
