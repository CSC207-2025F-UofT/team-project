package trivia.use_case.generate_quiz;

import java.io.IOException;
import trivia.entity.Quiz;

/** Port for saving a confirmed generated quiz. */
public interface GeneratedQuizRepository {
    void save(Quiz quiz) throws IOException;
}
