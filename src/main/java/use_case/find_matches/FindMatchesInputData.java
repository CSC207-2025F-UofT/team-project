package use_case.find_matches;

import use_case.QuizResultData;

public class FindMatchesInputData {

    private final QuizResultData currentResult;

    public FindMatchesInputData(QuizResultData currentResult) {
        this.currentResult = currentResult;
    }

    public QuizResultData getCurrentResult() {
        return currentResult;
    }
}