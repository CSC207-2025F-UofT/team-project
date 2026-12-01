package Database;

import DataAccess.UserDataAccessInterface;
import Entities.Department;
import Entities.Organization;
import Entities.User;
import Entities.UserProfile;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;


public class UserDataAccessObject implements UserDataAccessInterface {
    @Override
    public void create(User user) throws SQLException {
        UserProfile profile = validateUser(user);
        String organizationName = getOrganizationName(user);
        String departmentName = getDepartmentName(user);

        String sql = "INSERT INTO public.users "
                + "(username, password, organization_name, first_name, last_name, age, gender, occupation, "
                + "biography, department) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = openConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, user.getUsername());
            statement.setString(2, user.getPassword());
            statement.setString(3, organizationName);
            statement.setString(4, profile.getFirstName());
            statement.setString(5, profile.getLastName());
            statement.setInt(6, profile.getAge());
            statement.setString(7, profile.getGender());
            statement.setString(8, profile.getOccupation());
            statement.setString(9, profile.getBiography());
            statement.setString(10, departmentName);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("Creating the user did not insert exactly one row.");
            }
        }
    }

    @Override
    public void update(String username, User user) throws SQLException {
        UserProfile profile = validateUser(user);
        validateUsername(username);
        String organizationName = getOrganizationName(user);
        String departmentName = getDepartmentName(user);
        if (!username.equals(user.getUsername())) {
            throw new IllegalArgumentException("Username cannot be changed.");
        }

        String sql = "UPDATE public.users SET password = ?, organization_name = ?, first_name = ?, "
                + "last_name = ?, age = ?, gender = ?, occupation = ?, biography = ?, department = ? "
                + "WHERE username = ?";
        try (Connection connection = openConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, user.getPassword());
            statement.setString(2, organizationName);
            statement.setString(3, profile.getFirstName());
            statement.setString(4, profile.getLastName());
            statement.setInt(5, profile.getAge());
            statement.setString(6, profile.getGender());
            statement.setString(7, profile.getOccupation());
            statement.setString(8, profile.getBiography());
            statement.setString(9, departmentName);
            statement.setString(10, username);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("Updating the user did not update exactly one row.");
            }
        }
    }

    @Override
    public Optional<User> findByUsername(String username) throws SQLException {
        validateUsername(username);
        String sql = "SELECT username, password, organization_name, first_name, last_name, age, gender, "
                + "occupation, biography, department "
                + "FROM public.users WHERE username = ?";
        try (Connection connection = openConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet results = statement.executeQuery()) {
                if (!results.next()) {
                    return Optional.empty();
                }
                return Optional.of(mapUser(results));
            }
        }
    }

    @Override
    public boolean doesUserExist(String username) throws SQLException {
        validateUsername(username);
        String sql = "SELECT username"
                + "FROM public.users WHERE username = ?";
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet results = statement.executeQuery()) {
                return results.next();
            }
        }
    }

    static Connection openConnection() throws SQLException {
    return DriverManager.getConnection(
            "jdbc:postgresql://ep-lingering-voice-be3x9s30-pooler.c-9.us-east-2.aws.neon.tech/neondb?sslmode=require",
            "neondb_owner",
            "npg_lQMNDIZV2w5T");
}
    private static User mapUser(ResultSet result) throws SQLException {
        Integer age = result.getObject("age", Integer.class);
        if (age == null) {
            throw new SQLException("A user row has no age, but public.users.age is required.");
        }
        UserProfile profile = UserProfile.UserProfileFactory(
                result.getString("first_name"),
                result.getString("last_name"),
                age,
                result.getString("gender"),
                result.getString("occupation"),
                result.getString("biography"),
                "",
                "");
        User user = User.UserFactory(result.getString("username"), result.getString("password"), profile);
        user.setOrganizations(new Organization[] {
                Organization.OrganizationFactory(result.getString("organization_name"), "")
        });
        String departmentName = result.getString("department");
        if (departmentName != null && !departmentName.isEmpty()) {
            user.setDepartments(new Department[] {new Department(departmentName)});
        }
        return user;
    }

    private static String getOrganizationName(User user) {
        Organization[] organizations = user.getOrganizations();
        if (organizations == null || organizations.length != 1
                || organizations[0] == null || organizations[0].getName() == null
                || organizations[0].getName().isEmpty()) {
            throw new IllegalArgumentException("Exactly one organization is required.");
        }
        return organizations[0].getName();
    }

    private static String getDepartmentName(User user) {
        Department[] departments = user.getDepartments();
        if (departments == null || departments.length == 0) {
            return "";
        }
        if (departments.length != 1 || departments[0] == null) {
            throw new IllegalArgumentException("A user can have at most one department.");
        }
        String name = departments[0].getName();
        return name == null ? "" : name;
    }

    private static UserProfile validateUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User is required.");
        }
        validateUsername(user.getUsername());
        if (user.getPassword() == null) {
            throw new IllegalArgumentException("Password is required.");
        }
        UserProfile profile = user.getUserProfile();
        if (profile == null) {
            throw new IllegalArgumentException("User profile with age is required.");
        }
        try {
            profile.getAge();
        } catch (NullPointerException exception) {
            throw new IllegalArgumentException("User profile age is required.", exception);
        }
        return profile;
    }

    private static void validateUsername(String username) {
        if (username == null) {
            throw new IllegalArgumentException("Username is required.");
        }
    }
}

