package Database;

import DataAccess.UserInfoDataAccessInterface;
import UseCases.Core.UserQuestionnaireData;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Optional;

public class UserInfoDataAccessObject implements UserInfoDataAccessInterface {
    private static final String[] QUESTION_COLUMNS = {"q1", "q2", "q3", "q4", "q5", "q6", "q7"};

    @Override
    public void create(UserQuestionnaireData questionnaireData) throws SQLException {
        validateQuestionnaireData(questionnaireData);
        String sql = "INSERT INTO public.user_info (username, q1, q2, q3, q4, q5, q6, q7) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = UserDataAccessObject.openConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, questionnaireData.getUsername());
            bindAnswers(statement, questionnaireData, 2);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("Creating questionnaire data did not insert exactly one row.");
            }
        }
    }

    @Override
    public void update(UserQuestionnaireData questionnaireData) throws SQLException {
        validateQuestionnaireData(questionnaireData);
        String sql = "UPDATE public.user_info SET q1 = ?, q2 = ?, q3 = ?, q4 = ?, q5 = ?, q6 = ?, q7 = ? "
                + "WHERE username = ?";
        try (Connection connection = UserDataAccessObject.openConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            bindAnswers(statement, questionnaireData, 1);
            statement.setString(8, questionnaireData.getUsername());
            if (statement.executeUpdate() != 1) {
                throw new SQLException("Updating questionnaire data did not update exactly one row.");
            }
        }
    }

    @Override
    public Optional<UserQuestionnaireData> findByUsername(String username) throws SQLException {
        validateUsername(username);
        String sql = "SELECT username, q1, q2, q3, q4, q5, q6, q7 "
                + "FROM public.user_info WHERE username = ?";
        try (Connection connection = UserDataAccessObject.openConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet results = statement.executeQuery()) {
                if (!results.next()) {
                    return Optional.empty();
                }
                HashMap<String, Object> answers = new HashMap<>();
                for (String column : QUESTION_COLUMNS) {
                    answers.put(column, results.getString(column));
                }
                UserQuestionnaireData questionnaireData =
                        new UserQuestionnaireData(results.getString("username"), answers);
                // TODO use Builder method instead!!
                return Optional.of(questionnaireData);
            }
        }
    }

    private static void bindAnswers(
            PreparedStatement statement, UserQuestionnaireData questionnaireData, int firstIndex)
            throws SQLException {
        for (int i = 0; i < QUESTION_COLUMNS.length; i++) {
            Object answer = questionnaireData.getData().get(QUESTION_COLUMNS[i]);
            statement.setString(firstIndex + i, answer == null ? null : answer.toString());
        }
    }

    private static void validateQuestionnaireData(UserQuestionnaireData questionnaireData) {
        if (questionnaireData == null) {
            throw new IllegalArgumentException("Questionnaire data is required.");
        }
        validateUsername(questionnaireData.getUsername());
        if (questionnaireData.getData() == null) {
            throw new IllegalArgumentException("Questionnaire answers are required.");
        }
    }

    private static void validateUsername(String username) {
        if (username == null || username.isEmpty()) {
            throw new IllegalArgumentException("Username is required.");
        }
    }
}
