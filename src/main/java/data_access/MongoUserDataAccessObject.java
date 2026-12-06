package data_access;

import com.mongodb.ErrorCategory;
import com.mongodb.MongoWriteException;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;
import entity.User;
import org.bson.Document;
import use_case.login.LoginUserDataAccessInterface;
import use_case.signup.SignupUserDataAccessInterface;

import java.util.ArrayList;
import java.util.Date;
import java.util.Optional;

/** Stores users in the MongoDB "Users" collection. Drop-in replacement for the in-memory version. */
public class MongoUserDataAccessObject
        implements SignupUserDataAccessInterface, LoginUserDataAccessInterface {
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
}
