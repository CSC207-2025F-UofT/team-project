package data_access;

import entity.Solve;
import use_case.view_past_times.ViewPastTimesDataAccessInterface;

import java.util.ArrayList;
import java.util.List;

/**
 * Stores solves in memory for the lifetime of the program.
 * (used by PastTimesDemo until the app is wired up in AppBuilder)
 */
public class InMemoryPastTimesDataAccessObject implements ViewPastTimesDataAccessInterface {

    private final List<Solve> solves = new ArrayList<>();
    private String currentUsername;

    /** Set the logged-in user */
    public void setCurrentUsername(String username) {
        this.currentUsername = username;
    }

    @Override
    public String getCurrentUsername() {
        return currentUsername;
    }

    @Override
    public List<Solve> getSolvesByUser(String username) {
        List<Solve> matchingSolves = new ArrayList<>();
        for (Solve solve : solves) {
            if (solve.getUsername().equals(username)) {
                matchingSolves.add(solve);
            }
        }
        return matchingSolves;
    }

    public void save(Solve solve) {
        solves.add(solve);
    }
}
