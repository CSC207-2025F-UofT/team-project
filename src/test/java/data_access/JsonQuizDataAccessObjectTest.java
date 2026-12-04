package data_access;

import entity.Attempt;
import entity.Question;
import entity.Quiz;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.nio.file.Files;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class JsonQuizDataAccessObjectTest {

    @TempDir
    Path tempDir;

    private JsonQuizDataAccessObject dao;
    private Quiz quiz;
    private Attempt attempt;

    @BeforeEach
    void setUp() {
        dao = new JsonQuizDataAccessObject(
                tempDir.resolve("quizzes.json"),
                tempDir.resolve("attempts.json")
        );

        Question question = new Question(
                "Capital of Canada?",
                List.of("Toronto", "Ottawa"),
                1,
                "Geography",
                "easy"
        );

        quiz = new Quiz(
                "quiz-001",
                "Geography Quiz",
                List.of(question),
                1000L
        );

        attempt = new Attempt(
                "attempt-001",
                quiz.getId(),
                quiz.getName(),
                quiz.getQuestions(),
                List.of(1),
                1,
                2000L
        );
    }

    @Test
    void missingFilesReturnEmptyLists() {
        assertTrue(dao.loadAllQuizzes().isEmpty());
        assertTrue(dao.loadAllAttempts().isEmpty());
    }

    @Test
    void saveAndLoadQuiz() {
        dao.saveQuiz(quiz);

        assertEquals(1, dao.loadAllQuizzes().size());

        Quiz loaded = dao.findQuizById("quiz-001")
                .orElseThrow();

        assertEquals("Geography Quiz", loaded.getName());
        assertEquals(1, loaded.getQuestions().size());

        assertEquals(
                "Capital of Canada?",
                loaded.getQuestions().get(0).getText()
        );
    }

    @Test
    void saveAndLoadAttempt() {
        dao.saveAttempt(attempt);

        assertEquals(1, dao.loadAllAttempts().size());

        Attempt loaded = dao.findById("attempt-001")
                .orElseThrow();

        assertEquals(1, loaded.getScore());
        assertEquals("quiz-001", loaded.getQuizId());
        assertEquals(List.of(1), loaded.getChosenIndexes());
    }

    @Test
    void unknownIdsReturnEmpty() {
        assertTrue(dao.findQuizById("missing").isEmpty());
        assertTrue(dao.findById("missing").isEmpty());
    }

    @Test
    void duplicateQuizIdReplacesExistingQuiz() {
        dao.saveQuiz(quiz);

        Quiz updated = new Quiz(
                quiz.getId(),
                "Updated Quiz",
                quiz.getQuestions(),
                3000L
        );

        dao.saveQuiz(updated);

        assertEquals(1, dao.loadAllQuizzes().size());

        assertEquals(
                "Updated Quiz",
                dao.findQuizById("quiz-001")
                        .orElseThrow().getName()
        );
    }

    @Test
    void dataSurvivesNewDaoInstance() {
        dao.saveQuiz(quiz);
        dao.saveAttempt(attempt);

        JsonQuizDataAccessObject newDao =
                new JsonQuizDataAccessObject(
                        tempDir.resolve("quizzes.json"),
                        tempDir.resolve("attempts.json")
                );

        assertEquals(1, newDao.loadAllQuizzes().size());
        assertEquals(1, newDao.loadAllAttempts().size());
    }

    @Test
    void emptyFilesReturnEmptyLists() throws IOException {
        Files.writeString(
                tempDir.resolve("quizzes.json"), "");

        Files.writeString(
                tempDir.resolve("attempts.json"), "");

        assertTrue(dao.loadAllQuizzes().isEmpty());
        assertTrue(dao.loadAllAttempts().isEmpty());
    }

    @Test
    void whitespaceFilesReturnEmptyLists() throws IOException {
        Files.writeString(
                tempDir.resolve("quizzes.json"), "  \n");

        Files.writeString(
                tempDir.resolve("attempts.json"), "  \n");

        assertTrue(dao.loadAllQuizzes().isEmpty());
        assertTrue(dao.loadAllAttempts().isEmpty());
    }

}
