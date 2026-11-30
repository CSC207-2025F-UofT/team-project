package data_access;

import entity.User;
import entity.UserFactory;
import use_case.login.LoginUserDataAccessInterface;
import use_case.logout.LogoutUserDataAccessInterface;
import use_case.signup.SignupUserDataAccessInterface;

import entity.EphemerisData;
import use_case.saved_queries.SavedQueriesDataAccessInterface;

import java.io.*;
import java.util.*;

/**
 * DAO for user data implemented using a File to persist the data.
 */
public class FileUserDataAccessObject implements SignupUserDataAccessInterface,
        LoginUserDataAccessInterface,
        LogoutUserDataAccessInterface,
        SavedQueriesDataAccessInterface{

    private static final String HEADER = "username,password";

    private final File csvFile;
    private final Map<String, Integer> headers = new LinkedHashMap<>();
    private final Map<String, User> accounts = new HashMap<>();

    private final FileSavedQueryDataAccessObject savedQueryDAO;
    private final Set<String> loadedSavedQueries = new HashSet<>();

    private String currentUsername;

    /**
     * Construct this DAO for saving to and reading from a local file.
     * @param csvPath the path of the file to save to
     * @param userFactory factory for creating user objects
     * @throws RuntimeException if there is an IOException when accessing the file
     */
    public FileUserDataAccessObject(String csvPath, UserFactory userFactory) {

        csvFile = new File(csvPath);
        savedQueryDAO = new FileSavedQueryDataAccessObject(
                csvFile.toPath().toAbsolutePath()
                        .resolveSibling(csvFile.getName() + ".saved-ephemeris"));

        headers.put("username", 0);
        headers.put("password", 1);

        if (csvFile.length() == 0) {
            save();
        }
        else {

            try (BufferedReader reader = new BufferedReader(new FileReader(csvFile))) {
                final String header = reader.readLine();

                if (!header.equals(HEADER)) {
                    throw new RuntimeException(String.format("header should be%n: %s%n but was:%n%s", HEADER, header));
                }

                String row;
                while ((row = reader.readLine()) != null) {
                    final String[] col = row.split(",");
                    final String username = String.valueOf(col[headers.get("username")]);
                    final String password = String.valueOf(col[headers.get("password")]);
                    final User user = userFactory.create(username, password);
                    accounts.put(username, user);
                }
            }
            catch (IOException ex) {
                throw new RuntimeException(ex);
            }
        }
    }

    private void save() {
        final BufferedWriter writer;
        try {
            writer = new BufferedWriter(new FileWriter(csvFile));
            writer.write(String.join(",", headers.keySet()));
            writer.newLine();

            for (User user : accounts.values()) {
                final String line = String.format("%s,%s",
                        user.getUsername(), user.getPassword());
                writer.write(line);
                writer.newLine();
            }

            writer.close();

        }
        catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }

    @Override
    public void save(User user) {
        accounts.put(user.getUsername(), user);
        this.save();
    }

    @Override
    public User get(String username) {
        return accounts.get(username);
    }

    @Override
    public void setCurrentUsername(String name) {
        currentUsername = name;
    }

    @Override
    public String getCurrentUsername() {
        return currentUsername;
    }

    @Override
    public boolean existsByName(String identifier) {
        return accounts.containsKey(identifier);
    }

    /**
     * Gets the saved observations belonging to the current user.
     * @param username The username of the logged-in account.
     * @return An unmodifiable list of saved observations.
     */
    @Override
    public List<EphemerisData> getSavedQueries(String username) {
        return Collections.unmodifiableList(
                new ArrayList<>(loadSavedUser(username).getSavedQueries()));
    }

    /**
     * Loads the saved observations of the current account if
     * they have not already been loaded.
     * @param username The username of the logged-in account.
     * @return The user with their saved observations loaded.
     * @throws IllegalStateException If there is no matching logged-in account.
     * @throws UncheckedIOException If the observations cannot be read.
     */
    private User loadSavedUser(String username) {
        if (username == null
                || !username.equals(currentUsername)
                || !accounts.containsKey(username)) {
            throw new IllegalStateException("No matching logged-in account.");
        }

        final User user = accounts.get(username);

        if (!loadedSavedQueries.contains(username)) {
            try {
                for (EphemerisData result : savedQueryDAO.read(username)) {
                    user.saveQuery(result);
                }

                loadedSavedQueries.add(username);
            }
            catch (IOException ex) {
                throw new UncheckedIOException(
                        "Unable to load saved queries.", ex);
            }
        }

        return user;
    }

    /**
     * Saves an observation to the current account and updates its CSV file.
     * @param result The observation to save.
     * @throws IllegalStateException If no matching account is logged in.
     * @throws UncheckedIOException If reading or writing observations fails.
     */
    public void saveQueryForCurrentUser(EphemerisData result) {
        Objects.requireNonNull(result, "result");

        final User user = loadSavedUser(currentUsername);

        final List<EphemerisData> updated =
                new ArrayList<>(user.getSavedQueries());

        updated.add(result);

        try {
            savedQueryDAO.write(currentUsername, updated);
        }
        catch (IOException ex) {
            throw new UncheckedIOException(
                    "Unable to save query.", ex);
        }

        user.saveQuery(result);
    }
}