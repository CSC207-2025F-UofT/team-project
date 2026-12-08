package use_case.add_friend;

import java.util.List;

/** What the add-friend use case needs from storage. */
public interface AddFriendDataAccessInterface {

    boolean existsByUsername(String username);

    List<String> getFriendUsernames(String username);

    /** Adds friendUsername to username's friends list. */
    void addFriend(String username, String friendUsername);
}
