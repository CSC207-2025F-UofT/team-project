package data_access;

import java.sql.*;

import use_case.login.LoginDataAccessInterface;
import entity.User;
import use_case.signup.SignupDataAccessInterface;
import use_case.book_appointment.BookAppointmentUserDataAccessInterface;

import java.util.ArrayList;
import java.util.List;

import javax.xml.transform.Result;

public class SQLiteDataAccessObject implements LoginDataAccessInterface, SignupDataAccessInterface,
        BookAppointmentUserDataAccessInterface {

    public SQLiteDataAccessObject() {
        String sql = "CREATE TABLE IF NOT EXISTS users("
                + "username TEXT PRIMARY KEY NOT NULL, "
                + "password TEXT NOT NULL)";

        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:database.db");
             Statement statement = conn.createStatement()) {

            statement.execute(sql);

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

    @Override
    public boolean existsByName(String username) {
        return get(username) != null;
    }

    @Override
    public void save(User user) {
        String sql = "INSERT INTO users(username, password) VALUES(?, ?)";
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:database.db");
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.execute();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

    @Override
    public User get(String username) {
        String sql = "SELECT username, password FROM users WHERE username = ?";
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:database.db");
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(rs.getString("username"), rs.getString("password"));
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<String> getAllUsernames() {
        String sql = "SELECT username FROM users ORDER BY username";
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:database.db");
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery()) {
            final List<String> usernames = new ArrayList<>();
            while (rs.next()) {
                usernames.add(rs.getString("username"));
            }
            return usernames;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    public void remove(String username) {
        String sql = "DELETE FROM users WHERE username = ?";
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:database.db");
            PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

}
