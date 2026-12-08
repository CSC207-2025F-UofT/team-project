package use_case.respond_friend_request;

public class RespondFriendRequestInputData {
    private final String requesterUsername;
    private final boolean accept;

    public RespondFriendRequestInputData(String requesterUsername, boolean accept) {
        this.requesterUsername = requesterUsername;
        this.accept = accept;
    }

    public String getRequesterUsername() {
        return requesterUsername;
    }

    public boolean isAccept() {
        return accept;
    }
}