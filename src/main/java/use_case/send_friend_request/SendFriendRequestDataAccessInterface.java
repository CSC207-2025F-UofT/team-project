package use_case.send_friend_request;

public interface SendFriendRequestDataAccessInterface {
    /** @return the logged-in username, or null if nobody is logged in */
    String getCurrentUsername();

    /**
     * Looks a user up ignoring case.
     *
     * @return the user's properly capitalised username, or null if there is no such user
     */
    String findUsername(String username);

    boolean areFriends(String userA, String userB);

    /** @return true if {@code from} has a pending request to {@code to} */
    boolean hasPendingRequest(String from, String to);

    void saveRequest(String from, String to);
}