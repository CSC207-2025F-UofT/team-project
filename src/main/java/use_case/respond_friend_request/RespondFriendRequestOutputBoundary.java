package use_case.respond_friend_request;

public interface RespondFriendRequestOutputBoundary {
    void prepareSuccessView(RespondFriendRequestOutputData outputData);

    void prepareFailView(String errorMessage);
}