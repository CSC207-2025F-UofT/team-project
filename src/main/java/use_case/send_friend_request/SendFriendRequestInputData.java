package use_case.send_friend_request;

public class SendFriendRequestInputData {
    private final String username;

    public SendFriendRequestInputData(String username) {
        this.username = username;
    }

    public String getUsername() {
        return username;
    }
}