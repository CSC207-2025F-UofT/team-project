package use_case.search_users;

import java.util.List;

/** What the search use case needs from storage: usernames that start with some text. */
public interface SearchUsersDataAccessInterface {

    /** Up to {@code limit} usernames starting with {@code prefix}, in alphabetical order. */
    List<String> findUsernamesStartingWith(String prefix, int limit);
}
