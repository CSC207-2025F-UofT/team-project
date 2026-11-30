package trivia.use_case.create_quiz;

import java.io.IOException;
import java.util.List;
import java.util.UUID;
import trivia.entity.Question;
import trivia.entity.Quiz;

public final class CreateQuizInteractor {
    public interface Repository {
        void save(Quiz quiz) throws IOException;
    }

    public interface Output {
        void saved(Quiz quiz);
        void failed(String message);
    }

    private final Repository repository;
    private final Output output;

    public CreateQuizInteractor(Repository repository, Output output) {
        this.repository = repository;
        this.output = output;
    }

    public boolean save(String existingId, String title, List<Question> questions) {
        String id = existingId == null ? UUID.randomUUID().toString() : existingId;
        Quiz quiz;
        try {
            quiz = new Quiz(id, title == null ? "" : title.strip(), questions);
            repository.save(quiz);
        } catch (IllegalArgumentException ex) {
            output.failed(ex.getMessage());
            return false;
        } catch (IOException ex) {
            output.failed("Could not save quiz: " + ex.getMessage());
            return false;
        }
        output.saved(quiz);
        return true;
    }
}
