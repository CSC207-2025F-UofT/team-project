package trivia.use_case.view_results;

public class ResultsInputData {

    private final String quiz_id;

    public ResultsInputData(String quiz_id) {
        this.quiz_id = quiz_id;
    }

    public String getQuiz_id() {
        return quiz_id;
    }

}
