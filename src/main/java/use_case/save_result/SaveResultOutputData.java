package use_case.save_result;
import entity.QuizResult;

import entity.Library;

public class SaveResultOutputData {
    private String username;
    private Library matchedLibrary;
    private QuizResult quizResult;

    public SaveResultOutputData(String username, Library matchedLibrary) {
        this.username = username;
        this.matchedLibrary = matchedLibrary;

    }

    public String getUserName() {
        return this.username;
    }

    public Library getMatchedLibrary() {
        return this.matchedLibrary;
    }

    public SaveResultOutputData(QuizResult quizResult) {
        this(quizResult.getUserName(),
                quizResult.getMatchedLibrary());

        this.quizResult = quizResult;
    }

    public QuizResult getQuizResult() {
        return quizResult;
    }
}


