package use_case.respond_friend_request;

public interface RespondFriendRequestDataAccessInterface {
    /** @return the logged-in username, or null if nobody is logged in */
    String getCurrentUsername();

    /** @return true if {@code from} has a pending request to {@code to} */
    boolean hasPendingRequest(String from, String to);

    /** Turns the pending request into a friendship. */
    void acceptRequest(String from, String to);

    /** Removes the pending request. */
    void deleteRequest(String from, String to);
}