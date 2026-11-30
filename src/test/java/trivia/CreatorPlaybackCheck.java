package trivia;

import java.util.ArrayList;
import java.util.List;
import trivia.data_access.InMemoryQuizDataAccessObject;
import trivia.entity.*;
import trivia.use_case.take_quiz.*;

public final class CreatorPlaybackCheck {
    public static void main(String[] args) {
        InMemoryQuizDataAccessObject quizzes = new InMemoryQuizDataAccessObject(List.of());
        Question first = new Question("Two plus two?", List.of("4", "5"), 0);
        Question second = new Question("Three plus three?", List.of("5", "6"), 0);
        quizzes.save(new Quiz("math", "Math", List.of(first, second)));
        Quiz loaded = quizzes.findById("math").orElseThrow();
        Question old = loaded.getQuestion(1);
        Question corrected = new Question(old.getQuestionText(), old.getAnswerChoices(), 1);
        quizzes.save(new Quiz(loaded.getId(), loaded.getTitle(), List.of(loaded.getQuestion(0), corrected)));
        if (quizzes.getAvailableQuizzes().size() != 1) {
            throw new AssertionError("Editing duplicated the quiz.");
        }
        List<QuizResult> results = new ArrayList<>();
        QuizInteractor player = new QuizInteractor(quizzes, results::add, new QuizOutputBoundary() {
            public void present(QuizOutputData output) { }
            public void presentError(String message) { throw new AssertionError(message); }
        });
        player.startQuiz("Edison", "math");
        player.submitAnswer(0);
        player.submitAnswer(1);
        if (results.size() != 1 || results.get(0).getScore() != 2) {
            throw new AssertionError("Expected one completed attempt scoring 2/2.");
        }
        System.out.println("Passed: edited quiz appears once and scores 2/2.");
    }
}
