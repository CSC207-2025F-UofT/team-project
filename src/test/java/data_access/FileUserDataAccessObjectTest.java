package data_access;

import entities.User;
import entities.UserFactory;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for FileUserDataAccessObject: users are saved to a JSON file and loaded back.
 * Each test uses its own temporary folder, so the real data/users.json is never touched.
 */
class FileUserDataAccessObjectTest {

    private final UserFactory factory = new UserFactory();

    /** Makes a path to users.json inside a fresh temporary folder (the file doesn't exist yet). */
    private static String newUsersFile() throws IOException {
        final Path folder = Files.createTempDirectory("food-passport-test");
        return folder.resolve("data").resolve("users.json").toString();
    }

    @Test
    void newFileIsCreatedAndStartsEmpty() throws IOException {
        final String path = newUsersFile();

        final FileUserDataAccessObject dao = new FileUserDataAccessObject(path, factory);

        assertTrue(Files.exists(Path.of(path)));
        assertFalse(dao.existsByName("arnab"));
    }

    @Test
    void savedUserIsLoadedBackWithSameIdNameAndPassword() throws IOException {
        final String path = newUsersFile();
        final User saved = factory.create("arnab", "pw");
        new FileUserDataAccessObject(path, factory).save(saved);

        final FileUserDataAccessObject reloaded = new FileUserDataAccessObject(path, factory);

        assertTrue(reloaded.existsByName("arnab"));
        assertEquals(saved.getUserId(), reloaded.get("arnab").getUserId());
        assertEquals("arnab", reloaded.get("arnab").getUserName());
        assertEquals("pw", reloaded.get("arnab").getPassword());
    }

    @Test
    void severalUsersAreAllSaved() throws IOException {
        final String path = newUsersFile();
        final FileUserDataAccessObject dao = new FileUserDataAccessObject(path, factory);
        dao.save(factory.create("arnab", "pw1"));
        dao.save(factory.create("annie", "pw2"));

        final FileUserDataAccessObject reloaded = new FileUserDataAccessObject(path, factory);

        assertTrue(reloaded.existsByName("arnab"));
        assertTrue(reloaded.existsByName("annie"));
        assertEquals("pw2", reloaded.get("annie").getPassword());
    }

    @Test
    void unknownUsernameGivesNull() throws IOException {
        final FileUserDataAccessObject dao = new FileUserDataAccessObject(newUsersFile(), factory);

        assertNull(dao.get("nobody"));
    }

    @Test
    void currentUsernameIsRemembered() throws IOException {
        final FileUserDataAccessObject dao = new FileUserDataAccessObject(newUsersFile(), factory);

        dao.setCurrentUsername("arnab");
        assertEquals("arnab", dao.getCurrentUsername());

        dao.setCurrentUsername(null);
        assertNull(dao.getCurrentUsername());
    }

    @Test
    void changedUsernameIsSavedAndOldNameIsGone() throws IOException {
        final String path = newUsersFile();
        final FileUserDataAccessObject dao = new FileUserDataAccessObject(path, factory);
        final User user = factory.create("arnab", "pw");
        dao.save(user);

        user.setUserName("arnab2");
        dao.updateUsername("arnab", user);
        final FileUserDataAccessObject reloaded = new FileUserDataAccessObject(path, factory);

        assertFalse(reloaded.existsByName("arnab"));
        assertTrue(reloaded.existsByName("arnab2"));
        assertEquals(user.getUserId(), reloaded.get("arnab2").getUserId());
    }

    @Test
    void deletedUserIsGoneFromTheFile() throws IOException {
        final String path = newUsersFile();
        final FileUserDataAccessObject dao = new FileUserDataAccessObject(path, factory);
        dao.save(factory.create("arnab", "pw1"));
        dao.save(factory.create("annie", "pw2"));

        dao.delete("arnab");
        final FileUserDataAccessObject reloaded = new FileUserDataAccessObject(path, factory);

        assertFalse(reloaded.existsByName("arnab"));
        assertTrue(reloaded.existsByName("annie"));
    }

    @Test
    void changedPasswordIsSavedToTheFile() throws IOException {
        final String path = newUsersFile();
        final FileUserDataAccessObject dao = new FileUserDataAccessObject(path, factory);
        final User arnab = factory.create("arnab", "old");
        dao.save(arnab);
        arnab.setPassword("new");
        dao.save(arnab);

        final FileUserDataAccessObject reloaded = new FileUserDataAccessObject(path, factory);

        assertEquals("new", reloaded.get("arnab").getPassword());
    }

    @Test
    void loggedInUserIsNotRememberedAfterRestart() throws IOException {
        final String path = newUsersFile();
        final FileUserDataAccessObject dao = new FileUserDataAccessObject(path, factory);
        dao.save(factory.create("arnab", "pw"));
        dao.setCurrentUsername("arnab");

        final FileUserDataAccessObject reloaded = new FileUserDataAccessObject(path, factory);

        assertNull(reloaded.getCurrentUsername());
    }
}
