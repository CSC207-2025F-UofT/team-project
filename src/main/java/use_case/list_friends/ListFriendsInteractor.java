package use_case.list_friends;

import java.util.List;

/** Gets a user's friends, for the friends page and the friends' progress on the stats page. */
public class ListFriendsInteractor {
    private final ListFriendsDataAccessInterface userDataAccess;

    public ListFriendsInteractor(ListFriendsDataAccessInterface userDataAccess) {
        this.userDataAccess = userDataAccess;
    }

    public List<String> execute(String currentUsername) {
        return userDataAccess.getFriendUsernames(currentUsername);
    }
}
