package use_case.load_friends;

import entity.PuzzleType;
import entity.Solve;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface LoadFriendsDataAccessInterface {
    /** @return the logged-in username, or null if nobody is logged in */
    String getCurrentUsername();

    /** @return usernames of everyone the user has an accepted friendship with */
    List<String> getFriends(String username);

    /** @return usernames of people who sent the user a request that is still pending */
    List<String> getIncomingRequests(String username);

    /** @return usernames of people the user sent a request to that is still pending */
    List<String> getOutgoingRequests(String username);

    /** @return the solves of the given users for one puzzle type on one date */
    List<Solve> getSolves(Collection<String> usernames, PuzzleType puzzleType, LocalDate date);
}