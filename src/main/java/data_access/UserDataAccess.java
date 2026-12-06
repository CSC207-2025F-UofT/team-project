package data_access;

import entity.Document;
import entity.User;
import use_case.login.LoginUserDataAccessInterface;
import use_case.signup.SignupUserDataAccessInterface;

import java.io.*;
import java.util.*;

/**
 * DAO for user data implemented using a File to persist the data.
 */
public class UserDataAccess implements LoginUserDataAccessInterface,
        SignupUserDataAccessInterface {

    private static final String HEADER = "name,password,documentsCreated,documentsAccessed";

    private final File csvFile;
    private final Map<String, Integer> headers = new LinkedHashMap<>();
    private final Map<String, User> accounts = new HashMap<>();

    private String currentUsername;

    /**
     * Construct this DAO for saving to and reading from a local file.
     * @param csvPath the path of the file to save to
     * @throws RuntimeException if there is an IOException when accessing the file
     */
    public UserDataAccess(String csvPath) {
        csvFile = new File(csvPath);

        headers.put("name", 0);
        headers.put("password", 1);
        headers.put("documentsCreated", 2);
        headers.put("documentsAccessed", 3);
    }
    public void load() {
        if (csvFile.length() == 0) {
            save();
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(csvFile))) {
            final String header = reader.readLine();

            if (!header.equals(HEADER)) {
                throw new RuntimeException(String.format("header should be%n: %s%n but was:%n%s", HEADER, header));
            }

            String row;
            while ((row = reader.readLine()) != null) {
                final String[] col = row.split(",", 4);
                final String name = String.valueOf(col[headers.get("name")]);
                // An empty password column means the user has no password.
                final String password = col[headers.get("password")];
                final User user = new User(name, password.isEmpty() ? null : password,
                        new ArrayList<>(), new ArrayList<>());
                accounts.put(name, user);
            }

        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }

    public void save() {
        final BufferedWriter writer;
        try {
            writer = new BufferedWriter(new FileWriter(csvFile));
            writer.write(String.join(",", headers.keySet()));
            writer.newLine();

            for (User user : accounts.values()) {
                StringJoiner documentsCreated = new StringJoiner(";");
                for (Document documentCreated : user.getDocumentsCreated()) {
                    documentsCreated.add(documentCreated.getName());
                }
                StringJoiner documentsAccessed = new StringJoiner(";");
                for (Document documentAccessed : user.getDocumentsAccessed()) {
                    documentsAccessed.add(documentAccessed.getName());
                }
                final String password = user.getPassword() == null ? "" : user.getPassword();
                final String line = String.format("%s,%s,%s,%s",
                        user.getName(), password, documentsCreated, documentsAccessed);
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
        accounts.put(user.getName(), user);
        save();
    }

    @Override
    public User get(String name) { return accounts.get(name); }

    @Override
    public boolean existsByName(String name) { return accounts.containsKey(name); }

    @Override
    public void setCurrentUsername(String name) {
        currentUsername = name;
    }

    @Override
    public String getCurrentUsername() {
        return currentUsername;
    }

}
