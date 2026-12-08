package Database;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.ToNumberPolicy;
import com.google.gson.reflect.TypeToken;
import DataAccess.UserInfoDataAccessInterface;
import UseCases.Core.UserQuestionnaireData;
import org.postgresql.util.PGobject;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Optional;

public class UserInfoDataAccessObject implements UserInfoDataAccessInterface {
    private static final Gson GSON = new GsonBuilder()
            .setObjectToNumberStrategy(ToNumberPolicy.LONG_OR_DOUBLE)
            .create();
    private static final Type RESPONSE_MAP_TYPE = new TypeToken<HashMap<String, Object>>() {}.getType();

    @Override
    public void create(UserQuestionnaireData questionnaireData) throws SQLException {
        validateQuestionnaireData(questionnaireData);
        String sql = "INSERT INTO public.user_info (username, responses) "
                + "VALUES (?, ?)";
        try (Connection connection = UserDataAccessObject.openConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, questionnaireData.getUsername());
            statement.setObject(2, toJsonb(questionnaireData));
            if (statement.executeUpdate() != 1) {
                throw new SQLException("Creating questionnaire data did not insert exactly one row.");
            }
        }
    }

    @Override
    public void update(UserQuestionnaireData questionnaireData) throws SQLException {
        validateQuestionnaireData(questionnaireData);
        String sql = "UPDATE public.user_info SET responses = ? WHERE username = ?";
        try (Connection connection = UserDataAccessObject.openConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setObject(1, toJsonb(questionnaireData));
            statement.setString(2, questionnaireData.getUsername());
            if (statement.executeUpdate() != 1) {
                throw new SQLException("Updating questionnaire data did not update exactly one row.");
            }
        }
    }

    @Override
    public Optional<UserQuestionnaireData> findByUsername(String username) throws SQLException {
        validateUsername(username);
        String sql = "SELECT username, responses "
                + "FROM public.user_info WHERE username = ?";
        try (Connection connection = UserDataAccessObject.openConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet results = statement.executeQuery()) {
                if (!results.next()) {
                    return Optional.empty();
                }
                return Optional.of(new UserQuestionnaireData(
                        results.getString("username"), fromJson(results.getString("responses"))));
            }
        }
    }

    static PGobject toJsonb(UserQuestionnaireData questionnaireData) throws SQLException {
        validateQuestionnaireData(questionnaireData);
        PGobject jsonb = new PGobject();
        jsonb.setType("jsonb");
        try {
            jsonb.setValue(GSON.toJson(questionnaireData.getData()));
        } catch (JsonParseException e) {
            throw new SQLException("Could not serialize questionnaire responses as JSON.", e);
        }
        return jsonb;
    }

    static HashMap<String, Object> fromJson(String json) throws SQLException {
        if (json == null) {
            throw new SQLException("Questionnaire responses are NULL.");
        }
        try {
            JsonElement parsed = JsonParser.parseString(json);
            if (!parsed.isJsonObject()) {
                throw new SQLException("Questionnaire responses must be a JSON object.");
            }
            return GSON.fromJson(parsed, RESPONSE_MAP_TYPE);
        } catch (JsonParseException e) {
            throw new SQLException("Could not parse questionnaire responses JSON.", e);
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
