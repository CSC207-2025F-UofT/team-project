package trivia.use_case.view_results;

import trivia.entity.SubmittedAnswer;

import java.util.List;

public class ResultsOutputData {
    private final String quiz_name;
    private final List<String> resultIds;
    private final List<String> participantNames;
    private final List<Integer> scores;
    private final int totalQuestions;

    public ResultsOutputData(String quizName, List<String> resultIds, List<String> participantNames, List<Integer> scores, int totalQuestions) {

        this.quiz_name = quizName;
        this.resultIds = resultIds;
        this.participantNames = participantNames;
        this.scores = scores;
        this.totalQuestions = totalQuestions;
    }

    public String getQuiz_name() {
        return quiz_name;
    }

    public List<String> getResultIds() {
        return resultIds;
    }

    public List<String> getParticipantNames() {
        return participantNames;
    }

    public List<Integer> getScores() {
        return scores;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }
}
