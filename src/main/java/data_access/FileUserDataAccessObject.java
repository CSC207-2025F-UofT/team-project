package data_access;

import entity.User;
import use_case.AccountStorageException;
import use_case.login.LoginUserDataAccessInterface;
import use_case.logout.LogoutUserDataAccessInterface;
import use_case.signup.SignupUserDataAccessInterface;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;

/** Local account storage for one running application. Login state is not persisted. */
public final class FileUserDataAccessObject implements LoginUserDataAccessInterface,
        SignupUserDataAccessInterface, LogoutUserDataAccessInterface {
    private final Path file;
    private final Properties accounts = new Properties();
    private String currentUsername;

    public FileUserDataAccessObject(Path file) {
        this.file = file.toAbsolutePath();
        if (Files.exists(this.file)) {
            try (Reader reader = Files.newBufferedReader(this.file, StandardCharsets.UTF_8)) {
                accounts.load(reader);
                for (String name : accounts.stringPropertyNames()) {
                    new User(name, accounts.getProperty(name));
                }
            }
            catch (IOException | IllegalArgumentException exception) {
                throw new AccountStorageException("Could not read the account file.", exception);
            }
        }
    }

    @Override
    public synchronized boolean existsByName(String username) {
        return username != null && accounts.containsKey(username);
    }

    @Override
    public synchronized User get(String username) {
        if (username == null) {
            return null;
        }
        String hash = accounts.getProperty(username);
        return hash == null ? null : new User(username, hash);
    }

    @Override
    public synchronized void save(User user) {
        if (accounts.containsKey(user.getName())) {
            throw new AccountStorageException("This username already exists.", null);
        }
        Properties updated = new Properties();
        updated.putAll(accounts);
        updated.setProperty(user.getName(), user.getPasswordHash());
        Path temporary = null;
        try {
            Files.createDirectories(file.getParent());
            temporary = Files.createTempFile(file.getParent(), "accounts-", ".tmp");
            try (Writer writer = Files.newBufferedWriter(temporary, StandardCharsets.UTF_8)) {
                updated.store(writer, "CSC207 accounts: salted password hashes");
            }
            try {
                Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            }
            catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
            accounts.clear();
            accounts.putAll(updated);
        }
        catch (IOException exception) {
            throw new AccountStorageException("Could not save the account.", exception);
        }
        finally {
            if (temporary != null) {
                try { Files.deleteIfExists(temporary); }
                catch (IOException ignored) { /* The original failure is more useful to the caller. */ }
            }
        }
    }

    @Override
    public synchronized String getCurrentUsername() { return currentUsername; }

    @Override
    public synchronized void setCurrentUsername(String username) { currentUsername = username; }
}
