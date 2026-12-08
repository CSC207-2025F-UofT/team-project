package use_case.load_friends;

import entity.PuzzleType;
import entity.Solve;

import java.time.LocalDate;
import java.util.List;

public class LoadFriendsOutputData {
    private final String currentUsername;
    private final PuzzleType puzzleType;
    private final LocalDate date;
    private final List<Solve> rankedSolves;
    private final List<String> usersWithoutSolve;
    private final List<String> incomingRequests;
    private final List<String> outgoingRequests;

    public LoadFriendsOutputData(String currentUsername, PuzzleType puzzleType, LocalDate date,
                                 List<Solve> rankedSolves, List<String> usersWithoutSolve,
                                 List<String> incomingRequests, List<String> outgoingRequests) {
        this.currentUsername = currentUsername;
        this.puzzleType = puzzleType;
        this.date = date;
        this.rankedSolves = rankedSolves;
        this.usersWithoutSolve = usersWithoutSolve;
        this.incomingRequests = incomingRequests;
        this.outgoingRequests = outgoingRequests;
    }

    public String getCurrentUsername() {
        return currentUsername;
    }

    public PuzzleType getPuzzleType() {
        return puzzleType;
    }

    public LocalDate getDate() {
        return date;
    }

    /** Solves of the user and their friends, fastest first. */
    public List<Solve> getRankedSolves() {
        return rankedSolves;
    }

    /** The user and friends who have not solved this puzzle today, alphabetical. */
    public List<String> getUsersWithoutSolve() {
        return usersWithoutSolve;
    }

    public List<String> getIncomingRequests() {
        return incomingRequests;
    }

    public List<String> getOutgoingRequests() {
        return outgoingRequests;
    }
}