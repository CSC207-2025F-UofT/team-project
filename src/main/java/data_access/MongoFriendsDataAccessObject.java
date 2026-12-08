package data_access;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.Indexes;
import com.mongodb.client.model.Updates;
import entity.PuzzleType;
import entity.Scramble;
import entity.Solve;
import org.bson.Document;
import org.bson.conversions.Bson;
import use_case.load_friends.LoadFriendsDataAccessInterface;
import use_case.respond_friend_request.RespondFriendRequestDataAccessInterface;
import use_case.send_friend_request.SendFriendRequestDataAccessInterface;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;

/**
 * Stores friendships in the MongoDB "friendRequests" collection.
 * Document format: { from, to, status }
 * - from / to: usernames as stored in the users collection (original capitalisation)
 * - status: "PENDING" until {@code to} accepts, then "ACCEPTED"
 * A declined or cancelled request is simply deleted.
 */
public class MongoFriendsDataAccessObject implements
        LoadFriendsDataAccessInterface,
        SendFriendRequestDataAccessInterface,
        RespondFriendRequestDataAccessInterface {

    private static final String FROM = "from";
    private static final String TO = "to";
    private static final String STATUS = "status";
    private static final String PENDING = "PENDING";
    private static final String ACCEPTED = "ACCEPTED";

    private final MongoCollection<Document> requests;
    private final MongoCollection<Document> users;
    private final MongoCollection<Document> solves;
    private final Supplier<String> currentUsername;

    /**
     * @param currentUsername returns the logged-in username, or null if nobody is logged in
     *                        (use the user DAO's getCurrentUsername)
     */
    public MongoFriendsDataAccessObject(Supplier<String> currentUsername) {
        this.currentUsername = currentUsername;
        this.requests = MongoConnection.getDatabase().getCollection(MongoConnection.FRIEND_REQUESTS);
        this.users = MongoConnection.getDatabase().getCollection(MongoConnection.USERS);
        this.solves = MongoConnection.getDatabase().getCollection(MongoConnection.SOLVES);

        // At most one request document per direction between two users.
        requests.createIndex(Indexes.ascending(FROM, TO), new IndexOptions().unique(true));
    }

    @Override
    public String getCurrentUsername() {
        return currentUsername.get();
    }

    @Override
    public String findUsername(String username) {
        // User documents use the lower-cased username as their _id.
        Document doc = users.find(Filters.eq("_id", username.trim().toLowerCase(Locale.ROOT))).first();
        return doc == null ? null : doc.getString("name");
    }

    @Override
    public boolean areFriends(String userA, String userB) {
        Bson eitherDirection = Filters.or(
                Filters.and(Filters.eq(FROM, userA), Filters.eq(TO, userB)),
                Filters.and(Filters.eq(FROM, userB), Filters.eq(TO, userA)));
        return requests.countDocuments(Filters.and(eitherDirection, Filters.eq(STATUS, ACCEPTED))) > 0;
    }

    @Override
    public boolean hasPendingRequest(String from, String to) {
        return requests.countDocuments(Filters.and(
                Filters.eq(FROM, from), Filters.eq(TO, to), Filters.eq(STATUS, PENDING))) > 0;
    }

    @Override
    public void saveRequest(String from, String to) {
        requests.insertOne(new Document(FROM, from).append(TO, to).append(STATUS, PENDING));
    }

    @Override
    public void acceptRequest(String from, String to) {
        requests.updateOne(
                Filters.and(Filters.eq(FROM, from), Filters.eq(TO, to), Filters.eq(STATUS, PENDING)),
                Updates.set(STATUS, ACCEPTED));
    }

    @Override
    public void deleteRequest(String from, String to) {
        requests.deleteOne(
                Filters.and(Filters.eq(FROM, from), Filters.eq(TO, to), Filters.eq(STATUS, PENDING)));
    }

    @Override
    public List<String> getFriends(String username) {
        List<String> friends = new ArrayList<>();
        Bson filter = Filters.and(
                Filters.eq(STATUS, ACCEPTED),
                Filters.or(Filters.eq(FROM, username), Filters.eq(TO, username)));
        for (Document doc : requests.find(filter)) {
            String from = doc.getString(FROM);
            friends.add(from.equals(username) ? doc.getString(TO) : from);
        }
        return friends;
    }

    @Override
    public List<String> getIncomingRequests(String username) {
        List<String> names = new ArrayList<>();
        for (Document doc : requests.find(Filters.and(Filters.eq(TO, username), Filters.eq(STATUS, PENDING)))) {
            names.add(doc.getString(FROM));
        }
        return names;
    }

    @Override
    public List<String> getOutgoingRequests(String username) {
        List<String> names = new ArrayList<>();
        for (Document doc : requests.find(Filters.and(Filters.eq(FROM, username), Filters.eq(STATUS, PENDING)))) {
            names.add(doc.getString(TO));
        }
        return names;
    }

    @Override
    public List<Solve> getSolves(Collection<String> usernames, PuzzleType puzzleType, LocalDate date) {
        List<Solve> result = new ArrayList<>();
        Bson filter = Filters.and(
                Filters.in("username", usernames),
                Filters.eq("puzzleType", puzzleType.name()),
                Filters.eq("date", date.toString()));
        for (Document doc : solves.find(filter)) {
            Scramble scramble = new Scramble(
                    PuzzleType.valueOf(doc.getString("puzzleType")),
                    LocalDate.parse(doc.getString("date")),
                    doc.getString("moves"));
            Number time = doc.get("solveTime", Number.class);
            result.add(new Solve(doc.getString("username"), scramble, time.longValue()));
        }
        return result;
    }
}