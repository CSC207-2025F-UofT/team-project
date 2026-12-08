package use_case.load_friends;

public interface LoadFriendsOutputBoundary {
    void prepareSuccessView(LoadFriendsOutputData outputData);

    void prepareFailView(String errorMessage);
}