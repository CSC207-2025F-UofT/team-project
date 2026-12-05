package use_case.save_result;

import use_case.QuizResultData;

public record SaveResultOutputData(QuizResultData savedResult, String libraryName) {
}


