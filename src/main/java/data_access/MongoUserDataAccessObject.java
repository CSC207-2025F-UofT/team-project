package data_access;

import com.mongodb.ErrorCategory;
import com.mongodb.MongoWriteException;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;
import com.mongodb.client.model.Projections;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.Updates;
import entity.User;
import org.bson.Document;
import org.bson.types.ObjectId;
import use_case.add_friend.AddFriendDataAccessInterface;
import use_case.list_friends.ListFriendsDataAccessInterface;
import use_case.login.LoginUserDataAccessInterface;
import use_case.search_users.SearchUsersDataAccessInterface;
import use_case.signup.SignupUserDataAccessInterface;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Stores users in the MongoDB "Users" collection. Drop-in replacement for the in-memory version.
 * The friends array holds other users' _id (ObjectId), like the team's existing documents;
 * this class translates between those ids and usernames so the rest of the app only sees usernames.
 */
public class MongoUserDataAccessObject
        implements SignupUserDataAccessInterface, LoginUserDataAccessInterface,
                   SearchUsersDataAccessInterface, AddFriendDataAccessInterface,
                   ListFriendsDataAccessInterface {
    private static final String COLLECTION_NAME = "Users"; // MongoDB names are case-sensitive

    private final MongoCollection<Document> users;

    public MongoUserDataAccessObject(MongoDatabase database) {
        this.users = database.getCollection(COLLECTION_NAME);
        // The database itself refuses two users with the same username.
        users.createIndex(Indexes.ascending("username"), new IndexOptions().unique(true));
    }

    @Override
    public boolean existsByUsername(String username) {
        return users.countDocuments(Filters.eq("username", username)) > 0;
    }

    @Override
    public void save(User user) {
        // Same shape as the team's existing user documents: new users start
        // with no friends and no saved routes.
        Document doc = new Document("username", user.username())
                .append("passwordHash", user.passwordHash())
                .append("friends", new ArrayList<>())
                .append("savedRoutes", new ArrayList<>())
                .append("createdAt", new Date());
        try {
            users.insertOne(doc);
        } catch (MongoWriteException e) {
            if (e.getError().getCategory() == ErrorCategory.DUPLICATE_KEY) {
                throw new IllegalArgumentException("Username is already taken");
            }
            throw e;
        }
    }

    @Override
    public Optional<User> findByUsername(String username) {
        Document doc = users.find(Filters.eq("username", username)).first();
        if (doc == null) {
            return Optional.empty();
        }
        return Optional.of(new User(
                doc.getString("username"),
                doc.getString("passwordHash")));
    }

    @Override
    public List<String> findUsernamesStartingWith(String prefix, int limit) {
        // "^" means "starts with"; Pattern.quote stops characters like . or * acting as regex symbols.
        List<String> usernames = new ArrayList<>();
        users.find(Filters.regex("username", "^" + Pattern.quote(prefix)))
                .projection(Projections.include("username"))
                .sort(Sorts.ascending("username"))
                .limit(limit)
                .forEach(doc -> usernames.add(doc.getString("username")));
        return usernames;
    }

    @Override
    public List<String> getFriendUsernames(String username) {
        Document user = users.find(Filters.eq("username", username))
                .projection(Projections.include("friends"))
                .first();
        if (user == null) {
            return new ArrayList<>();
        }
        List<ObjectId> friendIds = user.getList("friends", ObjectId.class, new ArrayList<>());
        if (friendIds.isEmpty()) {
            return new ArrayList<>();
        }
        // Look up all the friends' documents at once and keep just their usernames.
        List<String> usernames = new ArrayList<>();
        users.find(Filters.in("_id", friendIds))
                .projection(Projections.include("username"))
                .sort(Sorts.ascending("username"))
                .forEach(doc -> usernames.add(doc.getString("username")));
        return usernames;
    }

    @Override
    public void addFriend(String username, String friendUsername) {
        Document friend = users.find(Filters.eq("username", friendUsername))
                .projection(Projections.include("_id"))
                .first();
        if (friend == null) {
            throw new IllegalArgumentException("There is no user called " + friendUsername);
        }
        // $addToSet only adds the id if it isn't already in the array.
        users.updateOne(Filters.eq("username", username),
                Updates.addToSet("friends", friend.getObjectId("_id")));
    }
}
