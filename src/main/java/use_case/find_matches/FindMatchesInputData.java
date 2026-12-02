package use_case.find_matches;

import entity.QuizResult;

public class FindMatchesInputData {

    private final QuizResult currentResult;

    public FindMatchesInputData(QuizResult currentResult) {
        this.currentResult = currentResult;
    }

    public QuizResult getCurrentResult() {
        return currentResult;
    }
}