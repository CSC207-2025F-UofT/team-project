package data_access;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import entity.User;
import use_case.authentication.UserSession;
import use_case.login.LoginUserDataAccessInterface;
import use_case.signup.SignupUserDataAccessInterface;

public class FileUserDataAccessObject implements
        LoginUserDataAccessInterface, SignupUserDataAccessInterface, UserSession {

    private static final String HEADER =
            "userId,displayName,email,passwordHash";

    private final Path csvPath;
    private final Map<String, User> users = new HashMap<>();
    private User currentUser;

    public FileUserDataAccessObject(Path csvPath) {
        this.csvPath = csvPath.toAbsolutePath();

        try {
            loadUsers();
        } catch (IOException exception) {
            throw new UncheckedIOException("Could not read user accounts.", exception);
        }
    }

    private void loadUsers() throws IOException {
        if (Files.notExists(csvPath)) {
            return;
        }

        List<String> lines = Files.readAllLines(csvPath);
        if (lines.isEmpty() || !HEADER.equals(lines.get(0))) {
            throw new IOException("Invalid user CSV header.");
        }

        for (int index = 1; index < lines.size(); index++) {
            String[] fields = lines.get(index).split(",", -1);
            if (fields.length != 4) {
                throw new IOException("Invalid user CSV row " + (index + 1));
            }

            User user = new User(fields[0], fields[1], fields[2], fields[3]);
            String email = normalizeEmail(user.getEmail());
            if (users.putIfAbsent(email, user) != null) {
                throw new IOException("Duplicate email in user CSV row " + (index + 1));
            }
        }
    }

    @Override
    public User findByEmail(String email) {
        return email == null ? null : users.get(normalizeEmail(email));
    }

    @Override
    public void save(User user) {
        Objects.requireNonNull(user, "User cannot be null.");
        String email = normalizeEmail(user.getEmail());

        if (users.containsKey(email)) {
            throw new IllegalArgumentException("This email is already registered.");
        }

        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        for (User existingUser : users.values()) {
            lines.add(toCsvRow(existingUser));
        }
        lines.add(toCsvRow(user));

        try {
            writeUsers(lines);
        } catch (IOException exception) {
            throw new UncheckedIOException("Could not save user account.", exception);
        }

        users.put(email, user);
    }

    private void writeUsers(List<String> lines) throws IOException {
        Path directory = csvPath.getParent();
        Files.createDirectories(directory);
        Path temporaryFile = Files.createTempFile(directory, "users-", ".tmp");

        try {
            Files.write(temporaryFile, lines);
            Files.move(temporaryFile, csvPath,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } finally {
            Files.deleteIfExists(temporaryFile);
        }
    }

    private static String toCsvRow(User user) {
        return String.join(",",
                csvField(user.getUserId()),
                csvField(user.getDisplayName()),
                csvField(user.getEmail()),
                csvField(user.getPasswordHash()));
    }

    private static String csvField(String value) {
        if (value.indexOf(',') >= 0 || value.indexOf('"') >= 0
                || value.indexOf('\n') >= 0 || value.indexOf('\r') >= 0) {
            throw new IllegalArgumentException(
                    "Account fields cannot contain commas, quotes, or line breaks.");
        }
        return value;
    }

    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    @Override
    public User getCurrentUser() {
        return currentUser;
    }

    @Override
    public void setCurrentUser(User user) {
        currentUser = Objects.requireNonNull(user, "User cannot be null.");
    }

    @Override
    public void clear() {
        currentUser = null;
    }
}