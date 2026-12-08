package interface_adapter.friends;

import entity.PuzzleType;
import entity.Solve;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class FriendsState {
    private String currentUsername = "";
    private PuzzleType puzzleType;
    private LocalDate date;
    private List<Solve> rankedSolves = new ArrayList<>();
    private List<String> usersWithoutSolve = new ArrayList<>();
    private List<String> incomingRequests = new ArrayList<>();
    private List<String> outgoingRequests = new ArrayList<>();

    /** One-shot feedback for the user; null when there is nothing new to show. */
    private String message;
    private boolean messageIsError;

    public String getCurrentUsername() {
        return currentUsername;
    }
    public void setCurrentUsername(String currentUsername) {
        this.currentUsername = currentUsername;
    }

    public PuzzleType getPuzzleType() {
        return puzzleType;
    }
    public void setPuzzleType(PuzzleType puzzleType) {
        this.puzzleType = puzzleType;
    }

    public LocalDate getDate() {
        return date;
    }
    public void setDate(LocalDate date) {
        this.date = date;
    }

    public List<Solve> getRankedSolves() {
        return rankedSolves;
    }
    public void setRankedSolves(List<Solve> rankedSolves) {
        this.rankedSolves = rankedSolves;
    }

    public List<String> getUsersWithoutSolve() {
        return usersWithoutSolve;
    }
    public void setUsersWithoutSolve(List<String> usersWithoutSolve) {
        this.usersWithoutSolve = usersWithoutSolve;
    }

    public List<String> getIncomingRequests() {
        return incomingRequests;
    }
    public void setIncomingRequests(List<String> incomingRequests) {
        this.incomingRequests = incomingRequests;
    }

    public List<String> getOutgoingRequests() {
        return outgoingRequests;
    }
    public void setOutgoingRequests(List<String> outgoingRequests) {
        this.outgoingRequests = outgoingRequests;
    }

    public String getMessage() {
        return message;
    }
    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isMessageError() {
        return messageIsError;
    }
    public void setMessageIsError(boolean messageIsError) {
        this.messageIsError = messageIsError;
    }
}