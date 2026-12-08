package use_case.send_friend_request;

import data_access.InMemoryFriendsDataAccessObject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SendFriendRequestInteractorTest {
    private InMemoryFriendsDataAccessObject dao;
    private FakePresenter presenter;
    private SendFriendRequestInteractor interactor;

    @BeforeEach
    void setUp() {
        dao = new InMemoryFriendsDataAccessObject();
        dao.addUser("Alice");
        dao.addUser("Bob");
        dao.setCurrentUsername("Alice");
        presenter = new FakePresenter();
        interactor = new SendFriendRequestInteractor(dao, presenter);
    }

    @Test
    void sendsRequestIgnoringCaseAndUsesStoredCapitalisation() {
        interactor.execute(new SendFriendRequestInputData("  bOB "));

        assertNull(presenter.error);
        assertEquals("Bob", presenter.success.getRequestedUsername());
        assertTrue(dao.hasPendingRequest("Alice", "Bob"));
    }

    @Test
    void failsWhenNobodyLoggedIn() {
        dao.setCurrentUsername(null);
        interactor.execute(new SendFriendRequestInputData("Bob"));
        assertNotNull(presenter.error);
        assertNull(presenter.success);
    }

    @Test
    void failsOnBlankUsername() {
        interactor.execute(new SendFriendRequestInputData("   "));
        assertEquals("Enter a username to add.", presenter.error);
    }

    @Test
    void failsWhenUserDoesNotExist() {
        interactor.execute(new SendFriendRequestInputData("nobody"));
        assertEquals("No user named \"nobody\" was found.", presenter.error);
        assertFalse(dao.hasPendingRequest("Alice", "nobody"));
    }

    @Test
    void failsWhenAddingYourself() {
        interactor.execute(new SendFriendRequestInputData("alice"));
        assertEquals("You can't add yourself as a friend.", presenter.error);
    }

    @Test
    void failsWhenAlreadyFriends() {
        dao.saveRequest("Bob", "Alice");
        dao.acceptRequest("Bob", "Alice");
        interactor.execute(new SendFriendRequestInputData("Bob"));
        assertEquals("You are already friends with Bob.", presenter.error);
    }

    @Test
    void failsWhenRequestAlreadySent() {
        dao.saveRequest("Alice", "Bob");
        interactor.execute(new SendFriendRequestInputData("Bob"));
        assertEquals("You already sent a request to Bob.", presenter.error);
    }

    @Test
    void failsWhenTheOtherUserAlreadyRequestedYou() {
        dao.saveRequest("Bob", "Alice");
        interactor.execute(new SendFriendRequestInputData("Bob"));
        assertNotNull(presenter.error);
        assertTrue(presenter.error.contains("already sent you a request"));
        assertFalse(dao.hasPendingRequest("Alice", "Bob"));
    }

    private static class FakePresenter implements SendFriendRequestOutputBoundary {
        SendFriendRequestOutputData success;
        String error;

        @Override public void prepareSuccessView(SendFriendRequestOutputData outputData) { success = outputData; }
        @Override public void prepareFailView(String errorMessage) { error = errorMessage; }
    }
}