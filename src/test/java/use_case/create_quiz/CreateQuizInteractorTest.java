package use_case.create_quiz;

import entity.Question;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the CreateQuizInteractor.
 * We use fake gateways and presenters to test the business logic in isolation.
 */
class CreateQuizInteractorTest {

    @Test
    void successTest() {
        // 1. Arrange: Fake gateway that returns 2 questions successfully
        FetchQuestionsDataAccessInterface fakeGateway = (category, amount) -> List.of(
                new Question("Q1", List.of("A", "B"), 0, "General", "easy"),
                new Question("Q2", List.of("C", "D"), 1, "General", "easy")
        );

        // Fake save gateway (does nothing, just prevents a NullPointerException)
        SaveQuizDataAccessInterface fakeSaveGateway = (quiz) -> {};

        // Add a flag to track if the presenter was called
        boolean[] called = {false};

        // 2. Arrange: Fake presenter that tests if the success view is called
        CreateQuizOutputBoundary fakePresenter = new CreateQuizOutputBoundary() {
            @Override
            public void prepareSuccessView(List<Question> questions) {
                called[0] = true; // Set flag
                assertEquals(2, questions.size());
                assertEquals("Q1", questions.get(0).getText());
            }

            @Override
            public void prepareFailView(String error) {
                fail("Use case failure is unexpected.");
            }
        };

        // 3. Act: Run the interactor
        CreateQuizInteractor interactor = new CreateQuizInteractor(fakeGateway, fakeSaveGateway, fakePresenter);
        interactor.execute("General", 2);

        // Assert the flag was set
        assertTrue(called[0], "The presenter was never called!");
    }

    @Test
    void failureTest() {
        // 1. Arrange: Fake gateway that throws an error (simulating no internet)
        FetchQuestionsDataAccessInterface errorGateway = (category, amount) -> {
            throw new RuntimeException("Network error");
        };

        SaveQuizDataAccessInterface fakeSaveGateway = (quiz) -> {};
        boolean[] called = {false};

        // 2. Arrange: Fake presenter that expects the fail view
        CreateQuizOutputBoundary fakePresenter = new CreateQuizOutputBoundary() {
            @Override
            public void prepareSuccessView(List<Question> questions) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String error) {
                called[0] = true; // Set flag
                assertTrue(error.contains("API Error"));
            }
        };

        // 3. Act: Run the interactor
        CreateQuizInteractor interactor = new CreateQuizInteractor(errorGateway, fakeSaveGateway, fakePresenter);
        interactor.execute("General", 2);

        // Assert the flag was set
        assertTrue(called[0], "The fail presenter was never called!");
    }
}