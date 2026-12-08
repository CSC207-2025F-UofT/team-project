package data_access;

import entity.PuzzleType;
import entity.Solve;
import use_case.load_friends.LoadFriendsDataAccessInterface;
import use_case.respond_friend_request.RespondFriendRequestDataAccessInterface;
import use_case.send_friend_request.SendFriendRequestDataAccessInterface;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** In-memory stand-in for the Mongo friends DAO, used by tests. */
public class InMemoryFriendsDataAccessObject implements
        LoadFriendsDataAccessInterface,
        SendFriendRequestDataAccessInterface,
        RespondFriendRequestDataAccessInterface {

    /** Key "from->to"; value true once accepted. */
    private final Map<String, Boolean> requests = new LinkedHashMap<>();
    private final List<String> users = new ArrayList<>();
    private final List<Solve> solves = new ArrayList<>();
    private String currentUsername;

    public void addUser(String username) {
        users.add(username);
    }

    public void addSolve(Solve solve) {
        solves.add(solve);
    }

    public void setCurrentUsername(String currentUsername) {
        this.currentUsername = currentUsername;
    }

    private static String key(String from, String to) {
        return from + "->" + to;
    }

    @Override
    public String getCurrentUsername() {
        return currentUsername;
    }

    @Override
    public String findUsername(String username) {
        for (String user : users) {
            if (user.equalsIgnoreCase(username.trim())) {
                return user;
            }
        }
        return null;
    }

    @Override
    public boolean areFriends(String userA, String userB) {
        return Boolean.TRUE.equals(requests.get(key(userA, userB)))
                || Boolean.TRUE.equals(requests.get(key(userB, userA)));
    }

    @Override
    public boolean hasPendingRequest(String from, String to) {
        return Boolean.FALSE.equals(requests.get(key(from, to)));
    }

    @Override
    public void saveRequest(String from, String to) {
        requests.put(key(from, to), false);
    }

    @Override
    public void acceptRequest(String from, String to) {
        requests.put(key(from, to), true);
    }

    @Override
    public void deleteRequest(String from, String to) {
        requests.remove(key(from, to));
    }

    @Override
    public List<String> getFriends(String username) {
        List<String> friends = new ArrayList<>();
        for (Map.Entry<String, Boolean> entry : requests.entrySet()) {
            if (!entry.getValue()) {
                continue;
            }
            String[] parts = entry.getKey().split("->");
            if (parts[0].equals(username)) {
                friends.add(parts[1]);
            } else if (parts[1].equals(username)) {
                friends.add(parts[0]);
            }
        }
        return friends;
    }

    @Override
    public List<String> getIncomingRequests(String username) {
        List<String> names = new ArrayList<>();
        for (Map.Entry<String, Boolean> entry : requests.entrySet()) {
            String[] parts = entry.getKey().split("->");
            if (!entry.getValue() && parts[1].equals(username)) {
                names.add(parts[0]);
            }
        }
        return names;
    }

    @Override
    public List<String> getOutgoingRequests(String username) {
        List<String> names = new ArrayList<>();
        for (Map.Entry<String, Boolean> entry : requests.entrySet()) {
            String[] parts = entry.getKey().split("->");
            if (!entry.getValue() && parts[0].equals(username)) {
                names.add(parts[1]);
            }
        }
        return names;
    }

    @Override
    public List<Solve> getSolves(Collection<String> usernames, PuzzleType puzzleType, LocalDate date) {
        List<Solve> result = new ArrayList<>();
        for (Solve solve : solves) {
            if (usernames.contains(solve.getUsername())
                    && solve.getScramble().getPuzzleType() == puzzleType
                    && solve.getScramble().getDate().equals(date)) {
                result.add(solve);
            }
        }
        return result;
    }
}