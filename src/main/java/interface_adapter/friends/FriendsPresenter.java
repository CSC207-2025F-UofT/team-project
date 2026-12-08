package interface_adapter.friends;

import use_case.load_friends.LoadFriendsOutputBoundary;
import use_case.load_friends.LoadFriendsOutputData;
import use_case.respond_friend_request.RespondFriendRequestOutputBoundary;
import use_case.respond_friend_request.RespondFriendRequestOutputData;
import use_case.send_friend_request.SendFriendRequestOutputBoundary;
import use_case.send_friend_request.SendFriendRequestOutputData;

/** Converts the results of all three friends use cases into FriendsState for the view. */
public class FriendsPresenter implements LoadFriendsOutputBoundary,
        SendFriendRequestOutputBoundary, RespondFriendRequestOutputBoundary {

    private final FriendsViewModel viewModel;

    public FriendsPresenter(FriendsViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(LoadFriendsOutputData outputData) {
        FriendsState state = viewModel.getState();
        state.setCurrentUsername(outputData.getCurrentUsername());
        state.setPuzzleType(outputData.getPuzzleType());
        state.setDate(outputData.getDate());
        state.setRankedSolves(outputData.getRankedSolves());
        state.setUsersWithoutSolve(outputData.getUsersWithoutSolve());
        state.setIncomingRequests(outputData.getIncomingRequests());
        state.setOutgoingRequests(outputData.getOutgoingRequests());
        viewModel.setState(state);
        viewModel.fireStateChanged();
    }

    @Override
    public void prepareSuccessView(SendFriendRequestOutputData outputData) {
        showMessage("Friend request sent to " + outputData.getRequestedUsername() + ".", false);
    }

    @Override
    public void prepareSuccessView(RespondFriendRequestOutputData outputData) {
        String name = outputData.getRequesterUsername();
        showMessage(outputData.wasAccepted()
                ? "You are now friends with " + name + "."
                : "Declined the request from " + name + ".", false);
    }

    @Override
    public void prepareFailView(String errorMessage) {
        showMessage(errorMessage, true);
    }

    /** Shows a message once: it is cleared again so later refreshes don't repeat it. */
    private void showMessage(String message, boolean isError) {
        FriendsState state = viewModel.getState();
        state.setMessage(message);
        state.setMessageIsError(isError);
        viewModel.setState(state);
        viewModel.fireStateChanged();
        state.setMessage(null);
    }
}