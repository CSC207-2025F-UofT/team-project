package use_case.respond_friend_request;

public class RespondFriendRequestInteractor implements RespondFriendRequestInputBoundary {
    private final RespondFriendRequestDataAccessInterface dataAccess;
    private final RespondFriendRequestOutputBoundary presenter;

    public RespondFriendRequestInteractor(RespondFriendRequestDataAccessInterface dataAccess,
                                          RespondFriendRequestOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(RespondFriendRequestInputData inputData) {
        String me = dataAccess.getCurrentUsername();
        if (me == null) {
            presenter.prepareFailView("You must be logged in to respond to requests.");
            return;
        }

        String requester = inputData.getRequesterUsername();
        if (requester == null || !dataAccess.hasPendingRequest(requester, me)) {
            presenter.prepareFailView("That friend request no longer exists.");
            return;
        }

        if (inputData.isAccept()) {
            dataAccess.acceptRequest(requester, me);
        } else {
            dataAccess.deleteRequest(requester, me);
        }
        presenter.prepareSuccessView(
                new RespondFriendRequestOutputData(requester, inputData.isAccept()));
    }
}