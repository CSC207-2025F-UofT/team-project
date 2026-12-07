package use_case.add_friend;

/** The add-friend rules: the friend must exist, can't be you, and can't already be a friend. */
public class AddFriendInteractor {
    private final AddFriendDataAccessInterface userDataAccess;

    public AddFriendInteractor(AddFriendDataAccessInterface userDataAccess) {
        this.userDataAccess = userDataAccess;
    }

    /**
     * Adds a friend to the current user's friends list.
     * @return the friend's username, as stored
     * @throws IllegalArgumentException with a user-friendly message if they can't be added
     */
    public String execute(String currentUsername, String friendUsername) {
        if (friendUsername == null || friendUsername.isBlank()) {
            throw new IllegalArgumentException("Choose someone to add");
        }
        String friend = friendUsername.trim().toLowerCase();
        if (friend.equals(currentUsername)) {
            throw new IllegalArgumentException("You can't add yourself as a friend");
        }
        if (!userDataAccess.existsByUsername(friend)) {
            throw new IllegalArgumentException("There is no user called " + friend);
        }
        if (userDataAccess.getFriendUsernames(currentUsername).contains(friend)) {
            throw new IllegalArgumentException(friend + " is already your friend");
        }
        userDataAccess.addFriend(currentUsername, friend);
        return friend;
    }
}
