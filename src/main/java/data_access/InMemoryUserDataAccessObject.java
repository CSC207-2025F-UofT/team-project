package data_access;

import entity.User;
import use_case.add_friend.AddFriendDataAccessInterface;
import use_case.list_friends.ListFriendsDataAccessInterface;
import use_case.login.LoginUserDataAccessInterface;
import use_case.search_users.SearchUsersDataAccessInterface;
import use_case.signup.SignupUserDataAccessInterface;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeSet;

/**
 * Stores users in memory (a HashMap) instead of a real database.
 * Everything is lost when the app closes, which is fine for development
 * and tests. MongoUserDataAccessObject is the real-database version.
 */
public class InMemoryUserDataAccessObject
        implements SignupUserDataAccessInterface, LoginUserDataAccessInterface,
                   SearchUsersDataAccessInterface, AddFriendDataAccessInterface,
                   ListFriendsDataAccessInterface {
    private final Map<String, User> users = new HashMap<>();
    // username -> their friends' usernames (a TreeSet keeps them sorted and without duplicates)
    private final Map<String, TreeSet<String>> friends = new HashMap<>();

    @Override
    public boolean existsByUsername(String username) {
        return users.containsKey(username);
    }

    @Override
    public void save(User user) {
        users.put(user.username(), user);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return Optional.ofNullable(users.get(username));
    }

    @Override
    public List<String> findUsernamesStartingWith(String prefix, int limit) {
        return users.keySet().stream()
                .filter(name -> name.startsWith(prefix))
                .sorted()
                .limit(limit)
                .toList();
    }

    @Override
    public List<String> getFriendUsernames(String username) {
        return new ArrayList<>(friends.getOrDefault(username, new TreeSet<>()));
    }

    @Override
    public void addFriend(String username, String friendUsername) {
        friends.computeIfAbsent(username, name -> new TreeSet<>()).add(friendUsername);
    }
}
