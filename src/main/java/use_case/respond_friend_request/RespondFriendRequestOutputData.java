package use_case.respond_friend_request;

public class RespondFriendRequestOutputData {
    private final String requesterUsername;
    private final boolean accepted;

    public RespondFriendRequestOutputData(String requesterUsername, boolean accepted) {
        this.requesterUsername = requesterUsername;
        this.accepted = accepted;
    }

    public String getRequesterUsername() {
        return requesterUsername;
    }

    public boolean wasAccepted() {
        return accepted;
    }
}