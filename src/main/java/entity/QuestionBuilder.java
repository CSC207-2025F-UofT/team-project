package entity;

import java.util.ArrayList;
import java.util.List;

/**
 * Builder for creating Question objects
 */
public class QuestionBuilder {
    String questionText;
    List<Answer> correctAnswers;
    AnswerFactory answerFactory;

    /**
     * A basic constructor that sets up the QuestionBuilder
     */
    public QuestionBuilder() {
        answerFactory = new AnswerFactory();
        correctAnswers = new ArrayList<>();
    }

    /**
     * @param questionText The main text of the question
     * @return A QuestionBuilder representing the same Question as before but with new questionText
     */
    public QuestionBuilder setQuestionText(String questionText) {
        this.questionText = questionText;
        return this;
    }

    /**
     * @param primaryAnswer The main text of the question
     * @param acceptedVariants A list of additional accepted answers
     * @param score The number of points this answer is worth
     * @return A QuestionBuilder representing the same Question as before but with a new associated Answer
     */
    public QuestionBuilder addAnswer(String primaryAnswer, List<String> acceptedVariants, int score) {
        correctAnswers.add(answerFactory.create(primaryAnswer, acceptedVariants, score));
        return this;
    }

    /**
     * Create and return the Question object associated with this QuestionBuilder
     * @return A Question object with the questionText and correctAnswers specified by the QuestionBuilder's fields
     */
    public Question toQuestion() {
        return new Question(this.questionText, this.correctAnswers);
    }
}
