package Database;

import DataAccess.UserProfileDataAccessInterface;
import Entities.UserProfile;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class UserProfileDataAccessObject implements UserProfileDataAccessInterface {
    @Override
    public void create(String username, UserProfile profile) throws SQLException {
        validate(username, profile);
        String sql = "INSERT INTO public.user_profiles "
                + "(username, first_name, last_name, age, gender, occupation, biography, contacturl, "
                + "profilepictureurl, spotifyuserid) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = UserDataAccessObject.openConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            bindProfile(statement, username, profile);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("Creating the user profile did not insert exactly one row.");
            }
        }
    }

    @Override
    public void update(String username, UserProfile profile) throws SQLException {
        validate(username, profile);
        String sql = "UPDATE public.user_profiles SET first_name = ?, last_name = ?, age = ?, "
                + "gender = ?, occupation = ?, biography = ?, contacturl = ?, profilepictureurl = ?, "
                + "spotifyuserid = ? "
                + "WHERE username = ?";
        try (Connection connection = UserDataAccessObject.openConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            bindProfileFields(statement, profile, 1);
            statement.setString(10, username);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("Updating the user profile did not update exactly one row.");
            }
        }
    }

    @Override
    public Optional<UserProfile> findByUsername(String username) throws SQLException {
        validateUsername(username);
        String sql = "SELECT username, first_name, last_name, age, gender, occupation, biography, "
                + "contacturl, profilepictureurl, spotifyuserid FROM public.user_profiles WHERE username = ?";
        try (Connection connection = UserDataAccessObject.openConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet results = statement.executeQuery()) {
                if (!results.next()) {
                    return Optional.empty();
                }
                Integer age = results.getObject("age", Integer.class);
                if (age == null) {
                    throw new SQLException("A user profile row has no age, but age is required.");
                }
                return Optional.of(UserProfile.UserProfileFactory(
                        results.getString("username"),
                        results.getString("first_name"),
                        results.getString("last_name"),
                        age,
                        results.getString("gender"),
                        results.getString("occupation"),
                        results.getString("biography"),
                        results.getString("contacturl"),
                        results.getString("profilepictureurl"),
                        results.getString("spotifyuserid")));
            }
        }
    }

    @Override
    public boolean deleteByUsername(String username) throws SQLException {
        validateUsername(username);
        try (Connection connection = UserDataAccessObject.openConnection();
                PreparedStatement statement =
                        connection.prepareStatement("DELETE FROM public.user_profiles WHERE username = ?")) {
            statement.setString(1, username);
            return statement.executeUpdate() == 1;
        }
    }

    private static void bindProfile(PreparedStatement statement, String username, UserProfile profile)
            throws SQLException {
        statement.setString(1, username);
        bindProfileFields(statement, profile, 2);
    }

    private static void bindProfileFields(
            PreparedStatement statement, UserProfile profile, int firstFieldIndex) throws SQLException {
        statement.setString(firstFieldIndex, profile.getFirstName());
        statement.setString(firstFieldIndex + 1, profile.getLastName());
        statement.setInt(firstFieldIndex + 2, profile.getAge());
        statement.setString(firstFieldIndex + 3, profile.getGender());
        statement.setString(firstFieldIndex + 4, profile.getOccupation());
        statement.setString(firstFieldIndex + 5, profile.getBiography());
        statement.setString(firstFieldIndex + 6, profile.getContactUrl());
        statement.setString(firstFieldIndex + 7, profile.getProfilePictureUrl());
        statement.setString(firstFieldIndex + 8, profile.getSpotifyUserId());
    }

    private static void validate(String username, UserProfile profile) {
        validateUsername(username);
        if (profile == null) {
            throw new IllegalArgumentException("User profile is required.");
        }
    }

    private static void validateUsername(String username) {
        if (username == null || username.isEmpty()) {
            throw new IllegalArgumentException("Username is required.");
        }
    }
}
