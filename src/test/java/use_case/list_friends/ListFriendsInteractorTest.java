package use_case.list_friends;

import data_access.InMemoryUserDataAccessObject;
import entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ListFriendsInteractorTest {
    private InMemoryUserDataAccessObject userDataAccess;
    private ListFriendsInteractor interactor;

    @BeforeEach
    void setUp() {
        userDataAccess = new InMemoryUserDataAccessObject();
        for (String name : List.of("alice", "bob_bikes", "carol")) {
            userDataAccess.save(new User(name, "hash"));
        }
        interactor = new ListFriendsInteractor(userDataAccess);
    }

    @Test
    void newUserHasNoFriends() {
        assertTrue(interactor.execute("alice").isEmpty());
    }

    @Test
    void friendsComeBackInAlphabeticalOrder() {
        userDataAccess.addFriend("alice", "carol");
        userDataAccess.addFriend("alice", "bob_bikes");
        assertEquals(List.of("bob_bikes", "carol"), interactor.execute("alice"));
    }
}
