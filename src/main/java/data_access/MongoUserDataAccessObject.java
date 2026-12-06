package data_access;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.ReplaceOptions;
import entity.Cuber;
import org.bson.Document;
import use_case.login.LoginUserDataAccessInterface;
import use_case.logout.LogoutUserDataAccessInterface;
import use_case.signup.SignupUserDataAccessInterface;

import java.util.Locale;

public class MongoUserDataAccessObject implements
        LoginUserDataAccessInterface,
        SignupUserDataAccessInterface,
        LogoutUserDataAccessInterface {

    private final MongoCollection<Document> users;

    // The "session" is app state, not database state, so it stays in memory.
    private String currentUsername;

    public MongoUserDataAccessObject() {
        this.users = MongoConnection.getDatabase().getCollection(MongoConnection.USERS);
    }

    private String normalize(String username) {
        return username.trim().toLowerCase(Locale.ROOT);
    }

    @Override
    public boolean existsByName(String username) {
        return users.countDocuments(Filters.eq("_id", normalize(username))) > 0;
    }

    @Override
    public Cuber get(String username) {
        Document doc = users.find(Filters.eq("_id", normalize(username))).first();
        if (doc == null) {
            return null;
        }
        return new Cuber(doc.getString("name"), doc.getString("password"));
    }

    @Override
    public void save(Cuber cuber) {
        Document doc = new Document("_id", normalize(cuber.getName()))
                .append("name", cuber.getName())
                .append("password", cuber.getPassword());
        // Upsert mirrors the in-memory map's put(): insert, or replace if it exists.
        users.replaceOne(Filters.eq("_id", doc.getString("_id")), doc,
                new ReplaceOptions().upsert(true));
    }

    @Override
    public void setCurrentUsername(String username) {
        this.currentUsername = username;
    }

    @Override
    public String getCurrentUsername() {
        return currentUsername;
    }
}