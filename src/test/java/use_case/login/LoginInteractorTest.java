package use_case.login;

import data_access.InMemoryUserDataAccessObject;
import entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mindrot.jbcrypt.BCrypt;
import use_case.signup.SignupInteractor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LoginInteractorTest {
    private InMemoryUserDataAccessObject userDataAccess;
    private LoginInteractor interactor;

    @BeforeEach
    void setUp() {
        userDataAccess = new InMemoryUserDataAccessObject();
        // Use the real sign-up so the stored password is a genuine bcrypt hash.
        new SignupInteractor(userDataAccess).execute("alice", "walking123");
        interactor = new LoginInteractor(userDataAccess);
    }

    @Test
    void correctPasswordLogsIn() {
        User user = interactor.execute("alice", "walking123");
        assertEquals("alice", user.username());
    }

    @Test
    void usernameIsCaseInsensitive() {
        assertEquals("alice", interactor.execute("ALICE", "walking123").username());
    }

    @Test
    void wrongPasswordIsRejected() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> interactor.execute("alice", "wrong-password"));
        assertEquals("Wrong username or password", error.getMessage());
    }

    @Test
    void hashFromOtherToolsIsAccepted() {
        // Node.js bcrypt writes "$2b$" hashes, like the team's existing test users.
        String hash2a = BCrypt.hashpw("hiking456", BCrypt.gensalt());
        userDataAccess.save(new User("bob_bikes", "$2b$" + hash2a.substring(4)));

        assertEquals("bob_bikes", interactor.execute("bob_bikes", "hiking456").username());
    }

    @Test
    void brokenHashCountsAsWrongPassword() {
        userDataAccess.save(new User("carol", "not-a-real-hash"));

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> interactor.execute("carol", "anything"));
        assertEquals("Wrong username or password", error.getMessage());
    }

    @Test
    void unknownUserGetsTheSameMessage() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> interactor.execute("bob", "walking123"));
        assertEquals("Wrong username or password", error.getMessage());
    }
}
