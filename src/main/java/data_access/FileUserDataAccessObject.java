package data_access;

import entity.User;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.Properties;
import use_case.AccountStorageException;
import use_case.login.LoginUserDataAccessInterface;
import use_case.logout.LogoutUserDataAccessInterface;
import use_case.signup.DuplicateUsernameException;
import use_case.signup.SignupUserDataAccessInterface;

/**
 * Shares the account file between application instances; each instance owns its login session.
 */
public final class FileUserDataAccessObject implements LoginUserDataAccessInterface,
        SignupUserDataAccessInterface, LogoutUserDataAccessInterface {
    // Serializes file lock acquisition in this JVM. The file lock also coordinates separate JVMs.
    private static final Object WRITE_LOCK = new Object();
    private final Path file;
    private String currentUsername;

    public FileUserDataAccessObject(Path file) {
        this.file = file.toAbsolutePath().normalize();
        if (Files.exists(this.file)) {
            readAccounts();
        }
    }

    private Properties readAccounts() {
        Properties accounts = new Properties();
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            accounts.load(reader);
            for (String name : accounts.stringPropertyNames()) {
                new User(name, accounts.getProperty(name));
            }
            return accounts;
        } catch (NoSuchFileException exception) {
            return accounts;
        } catch (IOException | IllegalArgumentException exception) {
            throw new AccountStorageException("Could not read the account file.", exception);
        }
    }

    @Override
    public boolean existsByName(String username) {
        return username != null && readAccounts().containsKey(username);
    }

    @Override
    public User get(String username) {
        if (username == null) {
            return null;
        }
        String hash = readAccounts().getProperty(username);
        return hash == null ? null : new User(username, hash);
    }

    @Override
    public void save(User user) {
        synchronized (WRITE_LOCK) {
            try {
                Files.createDirectories(file.getParent());
                Path lockFile = file.resolveSibling(file.getFileName() + ".lock");
                // Hold a separate lock file because writing replaces the account file itself.
                try (FileChannel channel = FileChannel.open(lockFile, StandardOpenOption.CREATE,
                        StandardOpenOption.WRITE);
                     FileLock ignored = channel.lock()) {
                    Properties accounts = readAccounts();
                    if (accounts.containsKey(user.getName())) {
                        throw new DuplicateUsernameException();
                    }
                    accounts.setProperty(user.getName(), user.getPasswordHash());
                    writeAccounts(accounts);
                }
            } catch (IOException exception) {
                throw new AccountStorageException("Could not save the account.", exception);
            }
        }
    }

    private void writeAccounts(Properties accounts) throws IOException {
        Path temporary = null;
        try {
            temporary = Files.createTempFile(file.getParent(), "accounts-", ".tmp");
            try (Writer writer = Files.newBufferedWriter(temporary, StandardCharsets.UTF_8)) {
                accounts.store(writer, "CSC207 accounts: salted password hashes");
            }
            try {
                Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            if (temporary != null) {
                try {
                    Files.deleteIfExists(temporary);
                } catch (IOException ignored) { /* The original failure is more useful to the caller. */ }
            }
        }
    }

    @Override
    public synchronized String getCurrentUsername() {
        return currentUsername;
    }

    @Override
    public synchronized void setCurrentUsername(String username) {
        currentUsername = username;
    }
}
