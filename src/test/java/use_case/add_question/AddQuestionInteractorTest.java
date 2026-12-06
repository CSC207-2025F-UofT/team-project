package use_case.add_question;

import data_access.InMemoryDataAccessObject;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class AddQuestionInteractorTest {

    @Test
    void successTest() {
        InMemoryDataAccessObject dataAccess = new InMemoryDataAccessObject();

        AddQuestionOutputBoundary successPresenter = new AddQuestionOutputBoundary() {
            @Override
            public void prepareSuccessView(AddQuestionOutputData outputData) {
                assertEquals("Name a fruit", outputData.getQuestionText());
                assertEquals(2, outputData.getTotalAnswersCount());
                assertEquals(1, outputData.getQuestionsAdded());
                assertEquals("Question successfully added and saved!", outputData.getMessage());
            }

            @Override
            public void prepareFailView(String errorMessage) {
                fail("Use case failure is unexpected: " + errorMessage);
            }
        };
        AddQuestionInputBoundary interactor = new AddQuestionInteractor(dataAccess, successPresenter);
        AddQuestionInputData inputData = new AddQuestionInputData(
                "Name a fruit",
                List.of("Apple", "Banana"),
                List.of(60, 40),
                List.of(List.of("red apple"), List.of("yellow fruit"))
        );
        interactor.execute(inputData);
        assertTrue(dataAccess.questionExists("Name a fruit"));
    }

    @Test
    void failureEmptyQuestionTest() {
        InMemoryDataAccessObject dataAccess = new InMemoryDataAccessObject();

        AddQuestionOutputBoundary failurePresenter = new AddQuestionOutputBoundary() {

            @Override
            public void prepareSuccessView(AddQuestionOutputData outputData) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                assertEquals("Question text cannot be empty.", errorMessage);
            }
        };

        AddQuestionInputBoundary interactor = new AddQuestionInteractor(dataAccess, failurePresenter);
        AddQuestionInputData inputData = new AddQuestionInputData(
                "   ",
                List.of("Apple"),
                List.of(100),
                List.of(new ArrayList<>())
        );

        interactor.execute(inputData);
    }

    @Test
    void failureEmptyAnswersListTest() {
        InMemoryDataAccessObject dataAccess = new InMemoryDataAccessObject();

        AddQuestionOutputBoundary failurePresenter = new AddQuestionOutputBoundary() {
            @Override
            public void prepareSuccessView(AddQuestionOutputData outputData) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                assertEquals("At least one answer must be provided.", errorMessage);
            }
        };

        AddQuestionInputBoundary interactor = new AddQuestionInteractor(dataAccess, failurePresenter);
        AddQuestionInputData inputData = new AddQuestionInputData(
                "Name a fruit",
                new ArrayList<>(),
                new ArrayList<>(),
                new ArrayList<>()
        );

        interactor.execute(inputData);
    }

    @Test
    void failureMismatchedSizesTest() {
        InMemoryDataAccessObject dataAccess = new InMemoryDataAccessObject();

        AddQuestionOutputBoundary failurePresenter = new AddQuestionOutputBoundary() {
            @Override
            public void prepareSuccessView(AddQuestionOutputData outputData) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                assertEquals("Answer lists, scores, and variants must have matching sizes.", errorMessage);
            }
        };

        AddQuestionInputBoundary interactor = new AddQuestionInteractor(dataAccess, failurePresenter);
        AddQuestionInputData inputData = new AddQuestionInputData(
                "Name a fruit",
                List.of("Apple", "Banana"),
                List.of(100),
                List.of(new ArrayList<>(), new ArrayList<>())
        );

        interactor.execute(inputData);
    }

    @Test
    void failureDuplicateQuestionTest() {
        InMemoryDataAccessObject dataAccess = new InMemoryDataAccessObject();

        AddQuestionOutputBoundary firstPresenter = new AddQuestionOutputBoundary() {
            @Override
            public void prepareSuccessView(AddQuestionOutputData outputData) {
                assertEquals("Name a fruit", outputData.getQuestionText());
            }

            @Override
            public void prepareFailView(String errorMessage) {
                fail("First save should succeed.");
            }
        };
        AddQuestionInputBoundary interactor = new AddQuestionInteractor(dataAccess, firstPresenter);
        interactor.execute(new AddQuestionInputData(
                "Name a fruit", List.of("Apple"), List.of(100), List.of(new ArrayList<>())
        ));

        AddQuestionOutputBoundary duplicatePresenter = new AddQuestionOutputBoundary() {
            @Override
            public void prepareSuccessView(AddQuestionOutputData outputData) {
                fail("Duplicate question should not succeed.");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                assertEquals("This question already exists in the question bank.", errorMessage);
            }
        };

        AddQuestionInputBoundary interactor2 = new AddQuestionInteractor(dataAccess, duplicatePresenter);
        interactor2.execute(new AddQuestionInputData(
                "Name a fruit", List.of("Apple"), List.of(100), List.of(new ArrayList<>())
        ));
    }

    @Test
    void failureEmptyAnswerTextTest() {
        InMemoryDataAccessObject dataAccess = new InMemoryDataAccessObject();

        AddQuestionOutputBoundary failurePresenter = new AddQuestionOutputBoundary() {
            @Override
            public void prepareSuccessView(AddQuestionOutputData outputData) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                assertEquals("Answer text cannot be empty.", errorMessage);
            }
        };

        AddQuestionInputBoundary interactor = new AddQuestionInteractor(dataAccess, failurePresenter);
        AddQuestionInputData inputData = new AddQuestionInputData(
                "Name a fruit",
                List.of(""),
                List.of(50),
                List.of(new ArrayList<>())
        );

        interactor.execute(inputData);
    }

    @Test
    void failureNonPositiveScoreTest() {
        InMemoryDataAccessObject dataAccess = new InMemoryDataAccessObject();

        AddQuestionOutputBoundary failurePresenter = new AddQuestionOutputBoundary() {
            @Override
            public void prepareSuccessView(AddQuestionOutputData outputData) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                assertEquals("Each answer must have a positive score.", errorMessage);
            }
        };

        AddQuestionInputBoundary interactor = new AddQuestionInteractor(dataAccess, failurePresenter);
        AddQuestionInputData inputData = new AddQuestionInputData(
                "Name a fruit",
                List.of("Apple"),
                List.of(0),
                List.of(new ArrayList<>())
        );

        interactor.execute(inputData);
    }

    @Test
    void failureMaxQuestionsReachedTest() {
        InMemoryDataAccessObject dataAccess = new InMemoryDataAccessObject();
        final int[] failCount = {0};

        AddQuestionOutputBoundary presenter = new AddQuestionOutputBoundary() {
            @Override
            public void prepareSuccessView(AddQuestionOutputData outputData) {
            }

            @Override
            public void prepareFailView(String errorMessage) {
                assertEquals("Maximum limit of 8 questions reached.", errorMessage);
                failCount[0]++;
            }
        };

        AddQuestionInputBoundary interactor = new AddQuestionInteractor(dataAccess, presenter);

        for (int i = 1; i <= 8; i++) {
            interactor.execute(new AddQuestionInputData(
                    "Question " + i, List.of("Answer"), List.of(100), List.of(new ArrayList<>())
            ));
        }
        assertEquals(0, failCount[0]);

        interactor.execute(new AddQuestionInputData(
                "Question 9", List.of("Answer"), List.of(100), List.of(new ArrayList<>())
        ));
        assertEquals(1, failCount[0]);
    }

    @Test
    void failureTotalScoreNot100Test() {
        InMemoryDataAccessObject dataAccess = new InMemoryDataAccessObject();

        AddQuestionOutputBoundary failurePresenter = new AddQuestionOutputBoundary() {
            @Override
            public void prepareSuccessView(AddQuestionOutputData outputData) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                assertEquals("Total points for all answers must equal 100. Current total: 80", errorMessage);
            }
        };

        AddQuestionInputBoundary interactor = new AddQuestionInteractor(dataAccess, failurePresenter);
        AddQuestionInputData inputData = new AddQuestionInputData(
                "Name a fruit",
                List.of("Apple", "Banana"),
                List.of(50, 30),
                List.of(new ArrayList<>(), new ArrayList<>())
        );

        interactor.execute(inputData);
    }
}