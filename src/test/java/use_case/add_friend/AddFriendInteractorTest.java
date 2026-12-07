package use_case.add_friend;

import data_access.InMemoryUserDataAccessObject;
import entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AddFriendInteractorTest {
    private InMemoryUserDataAccessObject userDataAccess;
    private AddFriendInteractor interactor;

    @BeforeEach
    void setUp() {
        userDataAccess = new InMemoryUserDataAccessObject();
        userDataAccess.save(new User("alice", "hash"));
        userDataAccess.save(new User("bob_bikes", "hash"));
        interactor = new AddFriendInteractor(userDataAccess);
    }

    @Test
    void addsFriendToList() {
        assertEquals("bob_bikes", interactor.execute("alice", "Bob_Bikes"));
        assertEquals(List.of("bob_bikes"), userDataAccess.getFriendUsernames("alice"));
    }

    @Test
    void addingIsOneWay() {
        interactor.execute("alice", "bob_bikes");
        assertEquals(List.of(), userDataAccess.getFriendUsernames("bob_bikes"));
    }

    @Test
    void cannotAddYourself() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> interactor.execute("alice", "alice"));
        assertEquals("You can't add yourself as a friend", error.getMessage());
    }

    @Test
    void unknownUserIsRejected() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> interactor.execute("alice", "nobody"));
        assertEquals("There is no user called nobody", error.getMessage());
    }

    @Test
    void cannotAddSameFriendTwice() {
        interactor.execute("alice", "bob_bikes");
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> interactor.execute("alice", "bob_bikes"));
        assertEquals("bob_bikes is already your friend", error.getMessage());
    }
}
