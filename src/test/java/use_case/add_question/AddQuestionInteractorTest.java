package use_case.add_question;

import data_access.InMemoryDataAccessObject;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class AddQuestionInteractorTest {

    // Method to generate 8 answers
    private List<String> makeEightAnswers() {
        List<String> list = new ArrayList<>();
        for (int i = 1; i <= 8; i++) {
            list.add("Answer " + i);
        }
        return list;
    }

    // Method to generate 8 scores with 100 points in total
    private List<Integer> makeEightScores() {
        return new ArrayList<>(List.of(20, 20, 10, 10, 10, 10, 10, 10));
    }

    // Method to generate variants
    private List<List<String>> makeEightVariants() {
        List<List<String>> list = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            list.add(new ArrayList<>());
        }
        return list;
    }

    @Test
    void successTest() {
        InMemoryDataAccessObject dataAccess = new InMemoryDataAccessObject();

        AddQuestionOutputBoundary successPresenter = new AddQuestionOutputBoundary() {
            @Override
            public void prepareSuccessView(AddQuestionOutputData outputData) {
                assertEquals("Name a fruit", outputData.getQuestionText());
                assertEquals(8, outputData.getTotalAnswersCount());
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
                "Name a fruit", makeEightAnswers(), makeEightScores(), makeEightVariants()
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
                "  ", makeEightAnswers(), makeEightScores(), makeEightVariants()
        );

        interactor.execute(inputData);
    }

    @Test
    void failureNotEightAnswersTest() {
        InMemoryDataAccessObject dataAccess = new InMemoryDataAccessObject();

        AddQuestionOutputBoundary failurePresenter = new AddQuestionOutputBoundary() {
            @Override
            public void prepareSuccessView(AddQuestionOutputData outputData) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                assertEquals("Exactly 8 answers must be provided.", errorMessage);
            }
        };

        AddQuestionInputBoundary interactor = new AddQuestionInteractor(dataAccess, failurePresenter);
        AddQuestionInputData inputData = new AddQuestionInputData(
                "Name a fruit",
                List.of("Apple"),
                List.of(100),
                List.of(new ArrayList<>())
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
                makeEightAnswers(),
                List.of(20, 20, 10, 10, 10, 10, 20),
                makeEightVariants()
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
                "Name a fruit", makeEightAnswers(), makeEightScores(), makeEightVariants()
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
                "Name a fruit", makeEightAnswers(), makeEightScores(), makeEightVariants()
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

        List<String> answersWithBlank = makeEightAnswers();
        answersWithBlank.set(0, "");

        AddQuestionInputBoundary interactor = new AddQuestionInteractor(dataAccess, failurePresenter);
        AddQuestionInputData inputData = new AddQuestionInputData(
                "Name a fruit", answersWithBlank, makeEightScores(), makeEightVariants()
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

        List<Integer> scoresWithZero = makeEightScores();
        scoresWithZero.set(0, 0);

        AddQuestionInputBoundary interactor = new AddQuestionInteractor(dataAccess, failurePresenter);
        AddQuestionInputData inputData = new AddQuestionInputData(
                "Name a fruit", makeEightAnswers(), scoresWithZero, makeEightVariants()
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
                assertTrue(outputData.getQuestionsAdded() <= 8);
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
                    "Question " + i, makeEightAnswers(), makeEightScores(), makeEightVariants()
            ));
        }
        assertEquals(0, failCount[0]);

        interactor.execute(new AddQuestionInputData(
                "Question 9", makeEightAnswers(), makeEightScores(), makeEightVariants()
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
                assertEquals("Total points for all answers must equal 100. Current total: 90", errorMessage);
            }
        };

        List<Integer> wrongTotalScores = makeEightScores();
        wrongTotalScores.set(0, 10);

        AddQuestionInputBoundary interactor = new AddQuestionInteractor(dataAccess, failurePresenter);
        AddQuestionInputData inputData = new AddQuestionInputData(
                "Name a fruit", makeEightAnswers(), wrongTotalScores, makeEightVariants()
        );

        interactor.execute(inputData);
    }

    @Test
    void failureAnswerConflictsWithVariantTest() {
        InMemoryDataAccessObject dataAccess = new InMemoryDataAccessObject();

        AddQuestionOutputBoundary failurePresenter = new AddQuestionOutputBoundary() {
            @Override
            public void prepareSuccessView(AddQuestionOutputData outputData) {
                fail("Use case success is unexpected.");
            }

            @Override
            public void prepareFailView(String errorMessage) {
                assertEquals("Duplicate answer or variant conflict: \"Fridge\" is already used.", errorMessage);
            }
        };

        List<String> answers = makeEightAnswers();
        answers.set(0, "Refrigerator");
        answers.set(1, "Fridge");

        List<List<String>> variants = makeEightVariants();
        variants.set(0, List.of("fridge"));

        AddQuestionInputBoundary interactor = new AddQuestionInteractor(dataAccess, failurePresenter);
        AddQuestionInputData inputData = new AddQuestionInputData(
                "Name something in a kitchen", answers, makeEightScores(), variants
        );
        interactor.execute(inputData);
    }
}