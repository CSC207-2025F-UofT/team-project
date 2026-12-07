package use_case.view_stats;

import entity.Route;

import java.util.List;

/** What the stats use case needs from storage. */
public interface ViewStatsDataAccessInterface {

    /** The routes in this user's savedRoutes list (their completed routes). */
    List<Route> getSavedRoutes(String username);

    /** The usernames of everyone in this user's friends list, in alphabetical order. */
    List<String> getFriendUsernames(String username);
}
