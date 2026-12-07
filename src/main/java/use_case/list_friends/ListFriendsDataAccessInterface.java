package use_case.list_friends;

import java.util.List;

/** What the list-friends use case needs from storage. */
public interface ListFriendsDataAccessInterface {

    /** The usernames of everyone in this user's friends list, in alphabetical order. */
    List<String> getFriendUsernames(String username);
}
