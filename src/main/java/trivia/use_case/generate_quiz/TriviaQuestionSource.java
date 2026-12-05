package trivia.use_case.generate_quiz;

import java.util.List;
import trivia.entity.Question;

/** Port to any online source of trivia questions. */
public interface TriviaQuestionSource {
    List<TriviaCategory> fetchCategories() throws TriviaSourceException;

    List<Question> fetchQuestions(int amount, Integer categoryId, String difficulty)
            throws TriviaSourceException;
}
