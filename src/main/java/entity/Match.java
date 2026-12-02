package entity;

/**
 * Represents a potential match and their similarity
 * to the current quiz taker.
 */
public class Match {

    private final QuizResult quizResult;
    private final double similarityPercentage;

    public Match(QuizResult quizResult, double similarityPercentage) {
        this.quizResult = quizResult;
        this.similarityPercentage = similarityPercentage;
    }

    public QuizResult getQuizResult() {
        return quizResult;
    }

    public double getSimilarityPercentage() {
        return similarityPercentage;
    }

    public String getUserName() {
        return quizResult.getUserName();
    }

    public Library getMatchedLibrary() {
        return quizResult.getMatchedLibrary();
    }
}