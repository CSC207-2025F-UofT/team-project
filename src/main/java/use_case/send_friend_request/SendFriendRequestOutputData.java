package use_case.send_friend_request;

public class SendFriendRequestOutputData {
    private final String requestedUsername;

    public SendFriendRequestOutputData(String requestedUsername) {
        this.requestedUsername = requestedUsername;
    }

    public String getRequestedUsername() {
        return requestedUsername;
    }
}