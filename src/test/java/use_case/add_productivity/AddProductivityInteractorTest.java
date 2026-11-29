package use_case.add_productivity;

import entities.CognitiveData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import use_case.add_productivity.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

public class AddProductivityInteractorTest {
    private FakeProductivityDataAccess dataAcess;
    private FakePresenterTwo presenter;
    private AddProductivityInteractor interactor;

    @BeforeEach
    void setUp() {
        dataAcess = new FakeProductivityDataAccess();
        presenter = new FakePresenterTwo();
        interactor = new AddProductivityInteractor(dataAcess, presenter);
    }

    @Test
    void successTest() {
        // Set up the test with fake input data
        AddProductivityInputData inputData = new AddProductivityInputData(
                "Kate", "20/10/2026", "3.4");
        this.interactor.execute(inputData);

        // Check if the mood was saved
        assertEquals(1, dataAcess.getUpdateRatingCalls());
        assertEquals("Kate", dataAcess.getUpdatedUsername());
        assertEquals(LocalDate.of(2026, 10, 20), dataAcess.getUpdatedDate());
        assertEquals(3.4, dataAcess.getUpdatedRating());

        // Check that the presenter recieved the actual output
        assertNotNull(presenter.getSuccessData());
        assertEquals(3.4, presenter.getSuccessData().getRating());
        assertEquals(LocalDate.of(2026, 10, 20), presenter.getSuccessData().getDate());
        assertEquals("Kate", presenter.getSuccessData().getUsername());

        // Check that there wasn't an error presented
        assertNull(presenter.getExistingRatingMessage());
        assertNull(presenter.getInvalidRatingMessage());
        assertNull(presenter.getInvalidDateErrorMessage());
    }

    @Test
    void invalidDateRatingTest() {
        // Set up the test with fake input data
        AddProductivityInputData inputData = new AddProductivityInputData(
                "Kate", "20/10/2026", "twenty");
        this.interactor.execute(inputData);

        // Check that the error message was displayed
        assertNotNull(presenter.getInvalidRatingMessage());


        // Check that the mood wasn't saved
        assertEquals(0, dataAcess.getUpdateRatingCalls());
        assertNull(presenter.getSuccessData());
        assertNull(presenter.getInvalidDateErrorMessage());
        assertNull(presenter.getExistingRatingMessage());
    }


    /**
     * Making the fake implementation of the data access object so we can unit test
     *
     */
    private static class FakeProductivityDataAccess implements ProductivityDataAccessInterface {
        private int updateRatingCalls = 0;    // How many times the code tries to update the remote mood
        // Save the updated input data
        private String updatedUsername;
        private LocalDate updatedDate;
        private Double updatedRating;

        @Override
        public List<CognitiveData> fetchByUsername(String username){
            return new ArrayList<>();
        }

        @Override
        public void updateProductivity(String username, LocalDate date, Double productivity) {
            this.updateRatingCalls +=1;
            this.updatedUsername = username;
            this.updatedDate = date;
            this.updatedRating = productivity;
        }

        public int getUpdateRatingCalls() {return this.updateRatingCalls;}
        public Double getUpdatedRating() {return this.updatedRating;}
        public String getUpdatedUsername() {return this.updatedUsername;}
        public LocalDate getUpdatedDate() {return updatedDate;}
    }

    private static class FakePresenterTwo implements AddProductivityOutputBoundary {

        private String invalidDateErrorMessage;
        private String existingRatingMessage;
        private String invalidRatingMessage;
        private AddProductivityOutputData successData;

        @Override
        public void prepareInvalidDateView(String errorMessage) {
            this.invalidDateErrorMessage = errorMessage;
        }

        @Override
        public void prepareExistingProductivityView(String error_message) {
            this.existingRatingMessage = error_message;

        }

        @Override
        public void prepareSuccessView(AddProductivityOutputData moodOutputData) {
            this.successData = moodOutputData;
        }

        @Override
        public void prepareInvalidRatingView(String error_message) {
            this.invalidRatingMessage = error_message;
        }

        public AddProductivityOutputData getSuccessData() {return successData;}
        public String getInvalidDateErrorMessage() {return invalidDateErrorMessage;}
        public String getExistingRatingMessage() {return existingRatingMessage;}
        public String getInvalidRatingMessage() {return invalidRatingMessage;}
    }

}
