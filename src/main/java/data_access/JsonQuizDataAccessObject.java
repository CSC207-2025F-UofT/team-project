
package data_access;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import entity.Quiz;
import entity.Attempt;

import use_case.browse.BrowseDataAccessInterface;
import use_case.create_quiz.SaveQuizDataAccessInterface;
import use_case.play_quiz.PlayQuizDataAccessInterface;
import use_case.view_results.ViewResultsDataAccessInterface;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.NoSuchFileException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JsonQuizDataAccessObject implements
        BrowseDataAccessInterface,
        SaveQuizDataAccessInterface,
        PlayQuizDataAccessInterface,
        ViewResultsDataAccessInterface {

    private final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    private final Path quizzesPath;
    private final Path attemptsPath;

    private static final Type QUIZ_LIST_TYPE =
            new TypeToken<List<Quiz>>() {}.getType();

    private static final Type ATTEMPT_LIST_TYPE =
            new TypeToken<List<Attempt>>() {}.getType();

    public JsonQuizDataAccessObject() {
        this(
                Path.of("data", "quizzes.json"),
                Path.of("data", "attempts.json")
        );
    }

    public JsonQuizDataAccessObject(
            Path quizzesPath,
            Path attemptsPath) {

        this.quizzesPath = quizzesPath;
        this.attemptsPath = attemptsPath;
    }

    /**
     * Clears all saved quizzes while preserving attempt history.
     */
    @Override
    public void clearAllQuizzes() {
        writeList(quizzesPath, List.of());
    }

    /**
     * Clears all saved attempts while preserving saved quizzes.
     */
    @Override
    public void clearAllAttempts() {
        writeList(attemptsPath, List.of());
    }

    @Override
    public List<Quiz> loadAllQuizzes() {
        return readList(quizzesPath, QUIZ_LIST_TYPE);
    }

    @Override
    public List<Attempt> loadAllAttempts() {
        return readList(attemptsPath, ATTEMPT_LIST_TYPE);
    }

    @Override
    public void saveQuiz(Quiz quiz) {
        List<Quiz> quizzes = loadAllQuizzes();

        quizzes.removeIf(existing ->
                existing.getId().equals(quiz.getId()));

        quizzes.add(quiz);

        writeList(quizzesPath, quizzes);
    }

    @Override
    public void saveAttempt(Attempt attempt) {
        List<Attempt> attempts = loadAllAttempts();

        attempts.removeIf(existing ->
                existing.getId().equals(attempt.getId()));

        attempts.add(attempt);

        writeList(attemptsPath, attempts);
    }

    @Override
    public Optional<Quiz> findQuizById(String quizId) {
        return loadAllQuizzes().stream()
                .filter(quiz ->
                        quiz.getId().equals(quizId))
                .findFirst();
    }

    @Override
    public Optional<Attempt> findById(String attemptId) {
        return loadAllAttempts().stream()
                .filter(attempt ->
                        attempt.getId().equals(attemptId))
                .findFirst();
    }

    private <T> List<T> readList(Path path, Type type) {
        try {
            String json = Files.readString(path);
            if (json.isBlank()) {
                return new ArrayList<>();
            }
            List<T> items = gson.fromJson(json, type);

            if (items == null) {
                throw new IllegalStateException(
                        "Invalid data in " + path);
            }

            return new ArrayList<>(items);

        } catch (NoSuchFileException e) {
            return new ArrayList<>();

        } catch (IOException e) {
            throw new UncheckedIOException(
                    "Unable to read " + path, e);
        }
    }

    private void writeList(Path path, List<?> items) {
        try {
            Path parent = path.toAbsolutePath().getParent();
            Files.createDirectories(parent);

            Files.writeString(path, gson.toJson(items));

        } catch (IOException e) {
            throw new UncheckedIOException(
                    "Unable to save " + path, e);
        }
    }
}
