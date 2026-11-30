package use_case.edit_quiz;


import entity.Question;
import entity.Quiz;

import java.util.ArrayList;
import java.util.List;

/**
 * Every change builds a new quiz, and the Quiz itself can be handed out as a snapshot without being copied.
 */
public class QuizDraft {
    private Quiz current;

    public QuizDraft(Quiz quiz) {
        this.current = quiz;
    }

    public Quiz snapshot() {
        return current;
    }

    public void restore(Quiz snapshot) {
        this.current = snapshot;
    }

    public int getQuestionCount() {
        return current.getQuestionCount();
    }

    public void replaceQuestion(int index, Question question) {
        List<Question> questions = new ArrayList<>(current.getQuestions());
        questions.set(index, question);
        current = new Quiz(current.getTitle(), questions);
    }

    public void insertQuestion(int index, Question question) {
        List<Question> questions = new ArrayList<>(current.getQuestions());
        questions.add(index, question);
        current = new Quiz(current.getTitle(), questions);
    }

    public void removeQuestion(int index) {
        List<Question> questions = new ArrayList<>(current.getQuestions());
        questions.remove(index);
        current = new Quiz(current.getTitle(), questions);
    }
}
