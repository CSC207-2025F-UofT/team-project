package use_case.view_past_times;

import entity.Solve;

import java.util.List;

/** Data the view-past-times use case needs from storage. */
public interface ViewPastTimesDataAccessInterface {
    /** @return the logged-in user's username, or null if nobody is logged in */
    String getCurrentUsername();

    /** @return every solve the user has saved, in any order */
    List<Solve> getSolvesByUser(String username);
}
