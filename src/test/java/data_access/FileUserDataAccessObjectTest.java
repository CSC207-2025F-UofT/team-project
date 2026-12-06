package data_access;

import entity.User;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.AccountStorageException;
import use_case.signup.DuplicateUsernameException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileUserDataAccessObjectTest {
    @TempDir
    Path directory;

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
    void twoOpenApplicationsKeepBothRegistrationsAndTheirOwnSessions() {
        Path file = directory.resolve("accounts.properties");
        FileUserDataAccessObject first = new FileUserDataAccessObject(file);
        FileUserDataAccessObject second = new FileUserDataAccessObject(file);
        CompletableFuture.allOf(
                CompletableFuture.runAsync(() -> first.save(new User("Alice", "alice-hash"))),
                CompletableFuture.runAsync(() -> second.save(new User("Bob", "bob-hash")))
        ).join();

        assertTrue(first.existsByName("Bob"));
        assertEquals("alice-hash", second.get("Alice").getPasswordHash());
        assertEquals("bob-hash", first.get("Bob").getPasswordHash());
        assertThrows(DuplicateUsernameException.class, () -> second.save(new User("Alice", "replacement")));
        first.setCurrentUsername("Alice");
        assertNull(second.getCurrentUsername());
    }

    @Test
    void damagedFileIsPreservedAndOpenStoreRecoversAfterRepair() throws Exception {
        Path file = directory.resolve("accounts.properties");
        FileUserDataAccessObject store = new FileUserDataAccessObject(file);
        String malformed = "Alice=\\uINVALID";
        Files.writeString(file, malformed);
        assertThrows(AccountStorageException.class, () -> store.get("Alice"));
        assertThrows(AccountStorageException.class, () -> store.save(new User("Bob", "bob-hash")));
        assertEquals(malformed, Files.readString(file));

        Files.writeString(file, "Alice=original-hash");
        store.save(new User("Bob", "bob-hash"));
        assertEquals("original-hash", store.get("Alice").getPasswordHash());
        assertTrue(store.existsByName("Bob"));
    }

    @Test
    void failedSaveDoesNotCreateAnAccountInMemory() throws Exception {
        Path parent = directory.resolve("not-a-directory");
        Files.writeString(parent, "occupied");
        FileUserDataAccessObject users = new FileUserDataAccessObject(parent.resolve("accounts.properties"));
        assertThrows(AccountStorageException.class, () -> users.save(new User("William", "hash")));
        Files.delete(parent);
        assertFalse(users.existsByName("William"));
        users.save(new User("William", "recovered-hash"));
        assertEquals("recovered-hash", users.get("William").getPasswordHash());
    }

    @Test
    void unreadableStorageIsReportedWithoutOverwritingIt() {
        assertThrows(AccountStorageException.class, () -> new FileUserDataAccessObject(directory));
    }
}
