package trivia;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import trivia.data_access.QuizFileStore;
import trivia.entity.Question;
import trivia.entity.Quiz;
import trivia.interface_adapter.create_quiz.CreateQuizController;
import trivia.interface_adapter.create_quiz.CreateQuizPresenter;
import trivia.use_case.create_quiz.CreateQuizInteractor;

/** Run main to exercise the creator workflow against an isolated on-disk store. */
public final class CreatorSaveCheck {
    public static void main(String[] args) throws Exception {
        Path directory = Files.createTempDirectory("creator-check");
        try {
            QuizFileStore store = new QuizFileStore(directory);
            List<Quiz> saved = new ArrayList<>();
            List<String> messages = new ArrayList<>();
            CreateQuizPresenter presenter = new CreateQuizPresenter(saved::add, messages::add);
            CreateQuizController creator = new CreateQuizController(
                    new CreateQuizInteractor(store::save, presenter));
            require(!creator.save(null, "Empty", List.of()), "Empty quiz accepted");
            require(store.load().isEmpty() && saved.isEmpty(), "Rejected quiz was saved");
            Question first = new Question("Capital of Canada?", List.of("Toronto", "Ottawa"), 0);
            require(creator.save(null, "Canada", List.of(first)), "Create failed");
            String id = saved.get(0).getId();
            require(!creator.save(id, " ", List.of(first)), "Blank title accepted");
            require(store.load().get(0).getTitle().equals("Canada"), "Invalid edit changed title");
            Question revised = new Question(first.getQuestionText(), first.getAnswerChoices(), 1);
            require(creator.save(id, "Canada revised", List.of(revised)), "Edit failed");
            List<Quiz> reopened = new QuizFileStore(directory).load();
            require(reopened.size() == 1, "Edit duplicated the quiz");
            Quiz quiz = reopened.get(0);
            require(quiz.getId().equals(id) && quiz.getTitle().equals("Canada revised")
                    && quiz.getQuestion(0).isCorrect(1), "Reload lost the edit");
            System.out.println("Passed creator validation, editing and reload checks.");
        } finally {
            try (java.nio.file.DirectoryStream<Path> files = Files.newDirectoryStream(directory)) {
                for (Path file : files) {
                    Files.delete(file);
                }
            }
            Files.delete(directory);
        }
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
