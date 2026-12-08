package data_access;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

/**
 * Access point to the cuble MongoDB database.
 *
 * connection string read from the MONGODB_URI env. variable,
 * Only accessed by classes in data_access
 */
public final class MongoConnection {

    public static final String URI_ENV_VAR = "MONGODB_URI";

    public static final String DATABASE_NAME = "cuble";

    public static final String USERS = "users";
    public static final String DAILY_SCRAMBLES = "dailyScrambles";
    public static final String SOLVES = "solves";
    public static final String FRIEND_REQUESTS = "friendRequests";

    private static MongoClient client;

    private MongoConnection() {
        // Utility class: not instantiated.
    }

    /**
     * Returns the cuble database, creating the shared client on first use.
     *
     * @throws IllegalStateException if MONGODB_URI is not set
     */
    public static synchronized MongoDatabase getDatabase() {
        if (client == null) {
            String uri = System.getenv(URI_ENV_VAR);
            if (uri == null || uri.isBlank()) {
                throw new IllegalStateException(
                        "Environment variable " + URI_ENV_VAR + " is not set. "
                                + "Ask a teammate for the Atlas connection string.");
            }
            client = MongoClients.create(uri);
        }
        return client.getDatabase(DATABASE_NAME);
    }

    /**
     * Check connection
     *
     * @throws com.mongodb.MongoException if the database cannot be reached
     */
    public static void ping() {
        getDatabase().runCommand(new Document("ping", 1));
    }

    public static synchronized void close() {
        if (client != null) {
            client.close();
            client = null;
        }
    }
}