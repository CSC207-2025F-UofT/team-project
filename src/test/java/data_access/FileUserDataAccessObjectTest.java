package data_access;

import entity.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.AccountStorageException;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class FileUserDataAccessObjectTest {
    @TempDir Path directory;

    @Test
    void savesAccountsAcrossRestartsButDoesNotRestoreLoginSession() {
        Path file = directory.resolve("nested/accounts.properties");
        FileUserDataAccessObject first = new FileUserDataAccessObject(file);
        first.save(new User("William", "encoded-hash"));
        first.setCurrentUsername("William");
        FileUserDataAccessObject restarted = new FileUserDataAccessObject(file);
        assertTrue(restarted.existsByName("William"));
        assertEquals("encoded-hash", restarted.get("William").getPasswordHash());
        assertNull(restarted.getCurrentUsername());
        assertNull(restarted.get("missing"));
        assertNull(restarted.get(null));
    }

    @Test
    void duplicateSaveDoesNotOverwritePassword() {
        FileUserDataAccessObject users = new FileUserDataAccessObject(directory.resolve("accounts.properties"));
        users.save(new User("William", "original-hash"));
        assertThrows(AccountStorageException.class, () -> users.save(new User("William", "replacement")));
        assertEquals("original-hash", users.get("William").getPasswordHash());
    }

    @Test
    void failedSaveDoesNotCreateAnAccountInMemory() throws Exception {
        Path parent = directory.resolve("not-a-directory");
        Files.writeString(parent, "occupied");
        FileUserDataAccessObject users = new FileUserDataAccessObject(parent.resolve("accounts.properties"));
        assertThrows(AccountStorageException.class, () -> users.save(new User("William", "hash")));
        assertFalse(users.existsByName("William"));
    }

    @Test
    void unreadableStorageIsReportedWithoutOverwritingIt() {
        assertThrows(AccountStorageException.class, () -> new FileUserDataAccessObject(directory));
    }
}
