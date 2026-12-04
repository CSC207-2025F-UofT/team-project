package interface_adapter.browse;

import java.util.List;

public class BrowseState {

    private final List<Row> quizzes;
    private final List<Row> attempts;
    private final String errorMessage;

    public BrowseState() {
        this(List.of(), List.of(), "");
    }

    public BrowseState(
            List<Row> quizzes,
            List<Row> attempts,
            String errorMessage) {

        this.quizzes = List.copyOf(quizzes);
        this.attempts = List.copyOf(attempts);
        this.errorMessage = errorMessage;
    }

    public List<Row> getQuizzes() {
        return quizzes;
    }

    public List<Row> getAttempts() {
        return attempts;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public static class Row {

        public final String id;
        public final String name;
        public final String detail;
        public final String date;

        public Row(
                String id,
                String name,
                String detail,
                String date) {

            this.id = id;
            this.name = name;
            this.detail = detail;
            this.date = date;
        }
    }
}
