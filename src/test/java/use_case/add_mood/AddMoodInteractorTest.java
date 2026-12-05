package use_case.add_mood;

import entities.CognitiveData;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


public class AddMoodInteractorTest {
    private FakeMoodDataAccess dataAcess;
    private FakePresenter presenter;
    private AddMoodInteractor interactor;

    @BeforeEach
    void setUp() {
        dataAcess = new FakeMoodDataAccess();
        presenter = new FakePresenter();
        interactor = new AddMoodInteractor(dataAcess, presenter);
    }

    @Test
    void successTest() {
        // Set up the test with fake input data
        AddMoodInputData inputData = new AddMoodInputData("Anxious", "29/11/2026", "Kate");
        this.interactor.execute(inputData);

        // Check if the mood was saved
        assertEquals(1, dataAcess.getUpdateMoodCalls());
        assertEquals("Kate", dataAcess.getUpdatedUsername());
        assertEquals(LocalDate.of(2026, 11, 29), dataAcess.getUpdatedDate());
        assertEquals("Anxious", dataAcess.getUpdatedMood());

        // Check that the presenter recieved the actual output
        assertNotNull(presenter.getSuccessData());
        assertEquals("Anxious", presenter.getSuccessData().getMood());
        assertEquals(LocalDate.of(2026, 11, 29), presenter.getSuccessData().getDate());
        assertEquals("Kate", presenter.getSuccessData().getUsername());

        // Check that there wasn't an error presented
        assertNull(presenter.getExistingMoodMessage());
        assertNull(presenter.getInvalidDateErrorMessage());
    }

    @Test
    void invalidDateFormatTest() {
        // Set up the test with fake input data
        AddMoodInputData inputData = new AddMoodInputData("Anxious", "29-11-2026", "Kate");
        this.interactor.execute(inputData);

        // Check that the error message was displayed
        assertNotNull(presenter.getInvalidDateErrorMessage());


        // Check that the mood wasn't saved
        assertEquals(0, dataAcess.getUpdateMoodCalls());
        assertNull(presenter.getSuccessData());
        assertNull(presenter.getExistingMoodMessage());
    }


    /**
     * Making the fake implementation of the data access object so we can unit test
     *
     */
    private static class FakeMoodDataAccess implements MoodDataAccessInterface {
        private int updateMoodCalls = 0;    // How many times the code tries to update the remote mood
        // Save the updated input data
        private String updatedUsername;
        private LocalDate updatedDate;
        private String updatedMood;

        @Override
        public List<CognitiveData> fetchByUsername(String username){
            return new ArrayList<>();
        }

        @Override
        public void updateMood(String username, LocalDate date, String mood) {
            this.updateMoodCalls +=1;
            this.updatedUsername = username;
            this.updatedDate = date;
            this.updatedMood = mood;
        }

        public int getUpdateMoodCalls() {return this.updateMoodCalls;}
        public String getUpdatedMood() {return this.updatedMood;}
        public String getUpdatedUsername() {return this.updatedUsername;}
        public LocalDate getUpdatedDate() {return updatedDate;}
    }

    private static class FakePresenter implements AddMoodOutputBoundary {

        private String invalidDateErrorMessage;
        private String existingMoodMessage;
        private AddMoodOutputData successData;

        @Override
        public void prepareInvalidDateView(String errorMessage) {
            this.invalidDateErrorMessage = errorMessage;
        }

        @Override
        public void prepareExistingMoodView(String errorMessage) {
            this.existingMoodMessage = errorMessage;
        }

        @Override
        public void prepareSuccessView(AddMoodOutputData moodOutputData) {
            this.successData = moodOutputData;
        }

        public AddMoodOutputData getSuccessData() {return successData;}
        public String getExistingMoodMessage() {return existingMoodMessage;}
        public String getInvalidDateErrorMessage() {return invalidDateErrorMessage;}

        public void switchToHomeScreen() {}
    }



}
