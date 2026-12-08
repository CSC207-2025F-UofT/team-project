package interface_adapter.friends;

import entity.PuzzleType;
import use_case.load_friends.LoadFriendsInputBoundary;
import use_case.load_friends.LoadFriendsInputData;
import use_case.respond_friend_request.RespondFriendRequestInputBoundary;
import use_case.respond_friend_request.RespondFriendRequestInputData;
import use_case.send_friend_request.SendFriendRequestInputBoundary;
import use_case.send_friend_request.SendFriendRequestInputData;

public class FriendsController {
    private final LoadFriendsInputBoundary loadInteractor;
    private final SendFriendRequestInputBoundary sendInteractor;
    private final RespondFriendRequestInputBoundary respondInteractor;

    public FriendsController(LoadFriendsInputBoundary loadInteractor,
                             SendFriendRequestInputBoundary sendInteractor,
                             RespondFriendRequestInputBoundary respondInteractor) {
        this.loadInteractor = loadInteractor;
        this.sendInteractor = sendInteractor;
        this.respondInteractor = respondInteractor;
    }

    /** Loads the leaderboard for the given event, along with both request lists. */
    public void load(PuzzleType puzzleType) {
        loadInteractor.execute(new LoadFriendsInputData(puzzleType));
    }

    /** Sends a friend request, then refreshes the screen. */
    public void sendRequest(String username, PuzzleType puzzleType) {
        sendInteractor.execute(new SendFriendRequestInputData(username));
        load(puzzleType);
    }

    /** Accepts or declines an incoming request, then refreshes the screen. */
    public void respondToRequest(String requester, boolean accept, PuzzleType puzzleType) {
        respondInteractor.execute(new RespondFriendRequestInputData(requester, accept));
        load(puzzleType);
    }
}