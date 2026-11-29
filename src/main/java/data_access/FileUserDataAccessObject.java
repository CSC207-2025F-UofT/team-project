package data_access;

import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;
import com.opencsv.CSVWriter;
import com.opencsv.exceptions.CsvException;
import entity.User;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import use_case.complete_quest.CompleteQuestUserDataAccessInterface;
import use_case.log_in.LoginUserDataAccessInterface;
import use_case.set_profile_picture.SetProfilePictureUserDataAccessInterface;
import use_case.sign_up.SignupUserDataAccessInterface;
import use_case.view_profile.ViewProfileUserDataAccessInterface;

/** Stores users in a CSV file with the columns username, password, exp, profilePicturePath. */
public class FileUserDataAccessObject implements SignupUserDataAccessInterface,
        LoginUserDataAccessInterface, ViewProfileUserDataAccessInterface,
        SetProfilePictureUserDataAccessInterface, CompleteQuestUserDataAccessInterface {

    private static final String[] HEADER = {"username", "password", "exp", "profilePicturePath"};

    private final Path csvFile;
    private final Map<String, User> users = new LinkedHashMap<>();
    private String currentUsername;

    public FileUserDataAccessObject(String filePath) {
        this.csvFile = Path.of(filePath);
        if (Files.exists(csvFile)) {
            load();
        } else {
            writeAll();
        }
    }

    private void load() {
        try (CSVReader reader = new CSVReaderBuilder(new FileReader(csvFile.toFile()))
                .withSkipLines(1).build()) {
            for (String[] row : reader.readAll()) {
                String picture = row.length < 4 || row[3].isEmpty() ? null : row[3];
                User user = new User(row[0], picture, Integer.parseInt(row[2]), row[1]);
                users.put(user.getUsername(), user);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read users.", e);
        } catch (CsvException e) {
            throw new RuntimeException("Could not parse the users file.", e);
        }
    }

    private void writeAll() {
        try (CSVWriter writer = new CSVWriter(new FileWriter(csvFile.toFile()))) {
            writer.writeNext(HEADER, false);
            for (User user : users.values()) {
                String picture = user.getProfilePicturePath() == null ? "" : user.getProfilePicturePath();
                writer.writeNext(new String[] {user.getUsername(), user.getPassword(),
                        String.valueOf(user.getExp()), picture});
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not save users.", e);
        }
    }

    @Override
    public boolean existsByName(String username) {
        return users.containsKey(username);
    }

    @Override
    public User get(String username) {
        return users.get(username);
    }

    @Override
    public void save(User user) {
        users.put(user.getUsername(), user);
        writeAll();
    }

    @Override
    public String getCurrentUsername() {
        return currentUsername;
    }

    @Override
    public void setCurrentUsername(String username) {
        this.currentUsername = username;
    }

    @Override
    public User getUser(String username) {
        return get(username);
    }

    @Override
    public void saveUser(User user) {
        save(user);
    }
}