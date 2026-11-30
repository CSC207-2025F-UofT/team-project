package trivia.data_access;

import trivia.entity.Question;
import trivia.entity.Quiz;
import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Stores each authored quiz independently so editing one leaves other quizzes intact. */
public final class QuizFileStore {
    private final Path directory;

    public QuizFileStore(Path directory) {
        this.directory = directory;
    }

    public List<Quiz> load() throws IOException {
        Files.createDirectories(directory);
        List<Quiz> quizzes = new ArrayList<>();
        try (DirectoryStream<Path> files = Files.newDirectoryStream(directory, "*.properties")) {
            for (Path file : files) {
                Properties data = new Properties();
                try (InputStream input = Files.newInputStream(file)) {
                    data.load(input);
                    List<Question> questions = new ArrayList<>();
                    int count = number(data, "count");
                    for (int i = 0; i < count; i++) {
                        String key = "question." + i + ".";
                        List<String> choices = new ArrayList<>();
                        int size = number(data, key + "size");
                        for (int j = 0; j < size; j++) {
                            choices.add(data.getProperty(key + j));
                        }
                        questions.add(new Question(data.getProperty(key + "text"), choices,
                                number(data, key + "correct")));
                    }
                    quizzes.add(new Quiz(data.getProperty("id"), data.getProperty("title"), questions));
                } catch (IllegalArgumentException ex) {
                    throw new IOException("Invalid quiz file: " + file.getFileName(), ex);
                }
            }
        }
        return quizzes;
    }

    private static int number(Properties data, String key) {
        return Integer.parseInt(data.getProperty(key));
    }

    public void save(Quiz quiz) throws IOException {
        Files.createDirectories(directory);
        Properties data = new Properties();
        data.setProperty("id", quiz.getId());
        data.setProperty("title", quiz.getTitle());
        data.setProperty("count", String.valueOf(quiz.getQuestionCount()));
        for (int i = 0; i < quiz.getQuestionCount(); i++) {
            Question question = quiz.getQuestion(i);
            String key = "question." + i + ".";
            data.setProperty(key + "text", question.getQuestionText());
            data.setProperty(key + "correct", String.valueOf(question.getCorrectAnswerIndex()));
            List<String> choices = question.getAnswerChoices();
            data.setProperty(key + "size", String.valueOf(choices.size()));
            for (int j = 0; j < choices.size(); j++) {
                data.setProperty(key + j, choices.get(j));
            }
        }
        String name = Base64.getUrlEncoder().withoutPadding().encodeToString(
                quiz.getId().getBytes(StandardCharsets.UTF_8));
        Path target = directory.resolve(name + ".properties");
        Path pending = Files.createTempFile(directory, "quiz-", ".tmp");
        try {
            try (OutputStream output = Files.newOutputStream(pending)) {
                data.store(output, "Trivia quiz");
            }
            try {
                Files.move(pending, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(pending, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(pending);
        }
    }
}
