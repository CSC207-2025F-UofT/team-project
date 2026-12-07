package use_case.load_question;

import data_access.InMemoryDataAccessObject;
import entity.Question;
import entity.QuestionBuilder;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * A class containing tests for the LoadQuestion use case
 */
public class LoadQuestionInteractorTest {

    /**
     * A test of the use case executing as expected, where an available question is successfully loaded
     */
    @Test
    void successTest() {
        InMemoryDataAccessObject dataAccessObject = new InMemoryDataAccessObject();

        // For the success test, we need to add a question to the data access before retrieving one.
        QuestionBuilder questionBuilder = new QuestionBuilder();
        Question testQuestion = questionBuilder.setQuestionText("Name something that can be inflated or deflated")
                .addAnswer("Balloon", null, 44)
                .addAnswer("Tire", null, 25)
                .addAnswer("Beach ball", null, 10)
                .addAnswer("Ego", null, 7)
                .addAnswer("Raft", null, 5)
                .toQuestion();
        dataAccessObject.saveQuestion(testQuestion);

        // This creates a successPresenter that tests whether the test case is as we expect.
        LoadQuestionOutputBoundary successPresenter = new LoadQuestionOutputBoundary() {
            @Override
            public void prepareSuccessView(LoadQuestionOutputData outputData) {
                assertEquals("Name something that can be inflated or deflated", outputData.getQuestionText());
                assertEquals(5, outputData.getAnswerCount());
            }

            @Override
            public void prepareFailView(String error) {
                fail("Use case failure is unexpected.");
            }
        };

        LoadQuestionInputBoundary interactor = new LoadQuestionInteractor(dataAccessObject, successPresenter);
        interactor.execute();
    }

    /**
     * A test of the use case failing when no question is available to load
     */
    @Test
    void failureNoQuestionTest() {
        InMemoryDataAccessObject dataAccessObject = new InMemoryDataAccessObject();

        // For the failure test, the data access object should be empty.

        // This creates a failurePresenter that tests whether the test case is as we expect.
        LoadQuestionOutputBoundary failurePresenter = new LoadQuestionOutputBoundary() {
            @Override
            public void prepareSuccessView(LoadQuestionOutputData outputData) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String error) {
                assertEquals("No unused questions available", error);
            }
        };

        LoadQuestionInputBoundary interactor = new LoadQuestionInteractor(dataAccessObject, failurePresenter);
        interactor.execute();
    }
}
