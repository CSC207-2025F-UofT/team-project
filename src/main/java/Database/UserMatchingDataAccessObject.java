package Database;

import DataAccess.UserMatchingDataAccessInterface;
import UseCases.Core.UserMatchingData;
import java.sql.Array;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.Optional;

public class UserMatchingDataAccessObject implements UserMatchingDataAccessInterface {
    @Override
    public void create(UserMatchingData matchingData) throws SQLException {
        validateMatchingData(matchingData);
        String sql = "INSERT INTO public.user_matching_data "
                + "(username, seen, collisions, outgoing, incoming, preferred_age, "
                + "preferred_department, preferred_gender) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = UserDataAccessObject.openConnection()) {
            Array[] arrays = createArrays(connection, matchingData);
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, matchingData.getUsername());
                bindArrays(statement, arrays, 2);
                bindPreferences(statement, matchingData, 6);
                if (statement.executeUpdate() != 1) {
                    throw new SQLException("Creating user matching data did not insert exactly one row.");
                }
            }
        }
    }

    @Override
    public void update(UserMatchingData matchingData) throws SQLException {
        validateMatchingData(matchingData);
        String sql = "UPDATE public.user_matching_data "
                + "SET seen = ?, collisions = ?, outgoing = ?, incoming = ?, preferred_age = ?, "
                + "preferred_department = ?, preferred_gender = ? WHERE username = ?";
        try (Connection connection = UserDataAccessObject.openConnection()) {
            Array[] arrays = createArrays(connection, matchingData);
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                bindArrays(statement, arrays, 1);
                bindPreferences(statement, matchingData, 5);
                statement.setString(8, matchingData.getUsername());
                if (statement.executeUpdate() != 1) {
                    throw new SQLException("Updating user matching data did not update exactly one row.");
                }
            }
        }
    }

    @Override
    public void updatePreferences(UserMatchingData matchingData) throws SQLException {
        validatePreferences(matchingData);
        String sql = "UPDATE public.user_matching_data "
                + "SET preferred_age = ?, preferred_department = ?, preferred_gender = ? "
                + "WHERE username = ?";
        try (Connection connection = UserDataAccessObject.openConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            bindPreferences(statement, matchingData, 1);
            statement.setString(4, matchingData.getUsername());
            if (statement.executeUpdate() != 1) {
                throw new SQLException("Updating user matching preferences did not update exactly one row.");
            }
        }
    }

    @Override
    public Optional<UserMatchingData> findByUsername(String username) throws SQLException {
        validateUsername(username);
        String sql = "SELECT username, seen, collisions, outgoing, incoming, preferred_age, "
                + "preferred_department, preferred_gender "
                + "FROM public.user_matching_data WHERE username = ?";
        try (Connection connection = UserDataAccessObject.openConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet results = statement.executeQuery()) {
                if (!results.next()) {
                    return Optional.empty();
                }

                UserMatchingData matchingData = new UserMatchingData(results.getString("username"));
                matchingData.setSeenOthers(readValues(results, "seen"));
                matchingData.setCollisions(readValues(results, "collisions"));
                matchingData.setOutgoings(readValues(results, "outgoing"));
                matchingData.setIncomings(readValues(results, "incoming"));
                matchingData.setPreferredAge(readPreference(results, "preferred_age"));
                matchingData.setPreferredDepartment(readPreference(results, "preferred_department"));
                matchingData.setPreferredGender(readPreference(results, "preferred_gender"));
                return Optional.of(matchingData);
            }
        }
    }

    private static Array[] createArrays(Connection connection, UserMatchingData matchingData)
            throws SQLException {
        return new Array[] {
            connection.createArrayOf("text", matchingData.getSeenOthers().toArray(new String[0])),
            connection.createArrayOf("text", matchingData.getCollisions().toArray(new String[0])),
            connection.createArrayOf("text", matchingData.getOutgoings().toArray(new String[0])),
            connection.createArrayOf("text", matchingData.getIncomings().toArray(new String[0]))
        };
    }

    private static void bindArrays(PreparedStatement statement, Array[] arrays, int firstIndex)
            throws SQLException {
        for (int i = 0; i < arrays.length; i++) {
            statement.setArray(firstIndex + i, arrays[i]);
        }
    }

    private static void bindPreferences(
            PreparedStatement statement, UserMatchingData matchingData, int firstIndex)
            throws SQLException {
        statement.setString(firstIndex, matchingData.getPreferredAge());
        statement.setString(firstIndex + 1, matchingData.getPreferredDepartment());
        statement.setString(firstIndex + 2, matchingData.getPreferredGender());
    }

    private static String readPreference(ResultSet results, String column) throws SQLException {
        String preference = results.getString(column);
        if (preference == null || preference.trim().isEmpty()) {
            throw new SQLException("Matching data preference is missing: " + column);
        }
        return preference;
    }

    private static HashSet<String> readValues(ResultSet results, String column) throws SQLException {
        Array sqlArray = results.getArray(column);
        if (sqlArray == null) {
            return new HashSet<>();
        }
        Object rawValues = sqlArray.getArray();
        if (!(rawValues instanceof Object[])) {
            throw new SQLException("Matching data column is not an array: " + column);
        }

        HashSet<String> values = new HashSet<>();
        for (Object value : (Object[]) rawValues) {
            if (!(value instanceof String)) {
                throw new SQLException("Matching data array contains a non-text value: " + column);
            }
            values.add((String) value);
        }
        return values;
    }

    private static void validateMatchingData(UserMatchingData matchingData) {
        if (matchingData == null) {
            throw new IllegalArgumentException("User matching data is required.");
        }
        validateUsername(matchingData.getUsername());
        if (matchingData.getSeenOthers() == null
                || matchingData.getCollisions() == null
                || matchingData.getOutgoings() == null
                || matchingData.getIncomings() == null
                || matchingData.getPreferredAge() == null
                || matchingData.getPreferredDepartment() == null
                || matchingData.getPreferredGender() == null) {
            throw new IllegalArgumentException("Matching data collections and preferences are required.");
        }
    }

    private static void validatePreferences(UserMatchingData matchingData) {
        if (matchingData == null) {
            throw new IllegalArgumentException("User matching data is required.");
        }
        validateUsername(matchingData.getUsername());
        if (matchingData.getPreferredAge() == null
                || matchingData.getPreferredAge().trim().isEmpty()
                || matchingData.getPreferredDepartment() == null
                || matchingData.getPreferredDepartment().trim().isEmpty()
                || matchingData.getPreferredGender() == null
                || matchingData.getPreferredGender().trim().isEmpty()) {
            throw new IllegalArgumentException("Matching data preferences are required.");
        }
    }

    private static void validateUsername(String username) {
        if (username == null || username.isEmpty()) {
            throw new IllegalArgumentException("Username is required.");
        }
    }
}
