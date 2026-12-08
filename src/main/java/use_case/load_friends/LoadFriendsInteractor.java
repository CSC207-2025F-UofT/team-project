package use_case.load_friends;

import entity.Solve;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Builds everything the friends screen shows: today's leaderboard for the
 * user and their friends, plus the pending (sent) and incoming requests.
 */
public class LoadFriendsInteractor implements LoadFriendsInputBoundary {
    private final LoadFriendsDataAccessInterface dataAccess;
    private final LoadFriendsOutputBoundary presenter;
    private final Clock clock;

    public LoadFriendsInteractor(LoadFriendsDataAccessInterface dataAccess,
                                 LoadFriendsOutputBoundary presenter,
                                 Clock clock) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
        this.clock = clock;
    }

    @Override
    public void execute(LoadFriendsInputData inputData) {
        String me = dataAccess.getCurrentUsername();
        if (me == null) {
            presenter.prepareFailView("You must be logged in to view your friends.");
            return;
        }

        LocalDate today = LocalDate.now(clock);

        Set<String> participants = new LinkedHashSet<>();
        participants.add(me);
        participants.addAll(dataAccess.getFriends(me));

        List<Solve> solves = new ArrayList<>(
                dataAccess.getSolves(participants, inputData.getPuzzleType(), today));
        solves.sort(Comparator.comparingLong(Solve::getSolveTime));

        Set<String> solvedUsers = new LinkedHashSet<>();
        for (Solve solve : solves) {
            solvedUsers.add(solve.getUsername());
        }
        List<String> withoutSolve = new ArrayList<>();
        for (String participant : participants) {
            if (!solvedUsers.contains(participant)) {
                withoutSolve.add(participant);
            }
        }
        withoutSolve.sort(String.CASE_INSENSITIVE_ORDER);

        presenter.prepareSuccessView(new LoadFriendsOutputData(
                me,
                inputData.getPuzzleType(),
                today,
                solves,
                withoutSolve,
                sorted(dataAccess.getIncomingRequests(me)),
                sorted(dataAccess.getOutgoingRequests(me))));
    }

    private static List<String> sorted(List<String> names) {
        List<String> copy = new ArrayList<>(names);
        copy.sort(String.CASE_INSENSITIVE_ORDER);
        return copy;
    }
}