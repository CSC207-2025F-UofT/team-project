
package data_access;

import entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class FileUserDataAccessObjectTest {

    @TempDir
    Path tempDirectory;

    private Path jsonFile;
    private FileUserDataAccessObject dataAccess;

    @BeforeEach
    void setUp() {
        jsonFile = tempDirectory.resolve("users.json");
        dataAccess = new FileUserDataAccessObject(jsonFile);
    }

    @Test
    void saveAndRetrieveUser() {
        User user = new User(
                "user-1", "testuser", "exampleHash");

        dataAccess.save(user);

        assertTrue(dataAccess.existsByName("testuser"));

        User retrieved = dataAccess.getUser("testuser");

        assertEquals("user-1", retrieved.getUserId());
        assertEquals("testuser", retrieved.getUsername());
        assertEquals("exampleHash", retrieved.getPasswordHash());
    }

    @Test
    void fileIsCreated() {
        dataAccess.save(new User(
                "user-1", "testuser", "exampleHash"));

        assertTrue(Files.exists(jsonFile));
    }

    @Test
    void userPersistsAfterRestart() {
        dataAccess.save(new User(
                "user-1", "testuser", "exampleHash"));

        FileUserDataAccessObject reopened =
                new FileUserDataAccessObject(jsonFile);

        assertTrue(reopened.existsByName("testuser"));

        User user = reopened.getUser("testuser");

        assertEquals("user-1", user.getUserId());
        assertEquals("exampleHash", user.getPasswordHash());
    }

    @Test
    void nonexistentUser() {
        assertFalse(dataAccess.existsByName("unknown"));
        assertNull(dataAccess.getUser("unknown"));
    }

    @Test
    void duplicateUsername() {
        dataAccess.save(new User(
                "user-1", "testuser", "exampleHash"));

        assertThrows(IllegalArgumentException.class, () ->
                dataAccess.save(new User(
                        "user-2", "testuser", "differentHash")));

        assertEquals("user-1",
                dataAccess.getUser("testuser").getUserId());
    }

    @Test
    void multipleUsersPersist() {
        dataAccess.save(new User(
                "user-1", "alice", "hash1"));

        dataAccess.save(new User(
                "user-2", "bob", "hash2"));

        FileUserDataAccessObject reopened =
                new FileUserDataAccessObject(jsonFile);

        assertTrue(reopened.existsByName("alice"));
        assertTrue(reopened.existsByName("bob"));
    }
}
