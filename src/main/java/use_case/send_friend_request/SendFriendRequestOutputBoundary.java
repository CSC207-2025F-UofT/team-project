package use_case.send_friend_request;

public interface SendFriendRequestOutputBoundary {
    void prepareSuccessView(SendFriendRequestOutputData outputData);

    void prepareFailView(String errorMessage);
}