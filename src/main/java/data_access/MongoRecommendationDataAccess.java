package data_access;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.bson.Document;
import org.bson.types.ObjectId;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Projections;
import com.mongodb.client.model.ReplaceOptions;

import entity.GeoPoint;
import entity.WalkRoute;
import entity.Walker;
import use_case.recommendation.Catalog;
import use_case.recommendation.RecommendationDataAccessInterface;
import use_case.recommendation.ScoredRoute;
import use_case.recommendation.ScoredWalker;

/**
 * MongoDB implementation of the recommendation data access. This is the only class in the
 * recommendation code that imports the MongoDB driver.
 *
 * <p>Reads {@code Users} (friends and savedRoutes are lists of ObjectIds) and {@code Routes}
 * (points, duration, completionCount); writes {@code Recommendations}.
 * The password hash is never requested.
 */
public class MongoRecommendationDataAccess implements RecommendationDataAccessInterface {

    /** Collection names. Check these match the team's database (names are case-sensitive). */
    public static final String USERS = "Users";
    public static final String ROUTES = "Routes";
    public static final String RECOMMENDATIONS = "Recommendations";

    private final MongoCollection<Document> users;
    private final MongoCollection<Document> routes;
    private final MongoCollection<Document> recommendations;

    /**
     * Creates the data access.
     *
     * @param database the team's database
     */
    public MongoRecommendationDataAccess(MongoDatabase database) {
        this.users = database.getCollection(USERS);
        this.routes = database.getCollection(ROUTES);
        this.recommendations = database.getCollection(RECOMMENDATIONS);
    }

    @Override
    public Catalog loadCatalog() {
        final Map<String, WalkRoute> routeById = new HashMap<>();
        for (Document doc : routes.find()) {
            final WalkRoute route = toRoute(doc);
            if (route != null) {
                routeById.put(route.id(), route);
            }
        }

        final List<Walker> walkers = new ArrayList<>();
        for (Document doc : users.find().projection(
                Projections.include("username", "friends", "savedRoutes"))) {
            walkers.add(toWalker(doc, routeById));
        }
        return new Catalog(walkers, new ArrayList<>(routeById.values()));
    }

    @Override
    public void saveRouteRecommendations(String walkerId, String type, List<ScoredRoute> items) {
        final List<Document> docs = new ArrayList<>();
        for (ScoredRoute item : items) {
            docs.add(new Document("routeId", new ObjectId(item.route().id()))
                    .append("routeName", item.route().name())
                    .append("score", item.score()));
        }
        save(walkerId, type, docs);
    }

    @Override
    public void saveWalkerRecommendations(String walkerId, List<ScoredWalker> items) {
        final List<Document> docs = new ArrayList<>();
        for (ScoredWalker item : items) {
            docs.add(new Document("userId", new ObjectId(item.walker().id()))
                    .append("username", item.walker().username())
                    .append("score", item.score()));
        }
        save(walkerId, "similarUsers", docs);
    }

    private void save(String walkerId, String type, List<Document> items) {
        final ObjectId userId = new ObjectId(walkerId);
        final Document doc = new Document("userId", userId)
                .append("type", type)
                .append("items", items)
                .append("generatedAt", new Date());
        recommendations.replaceOne(
                Filters.and(Filters.eq("userId", userId), Filters.eq("type", type)),
                doc, new ReplaceOptions().upsert(true));
    }

    private static Walker toWalker(Document doc, Map<String, WalkRoute> routeById) {
        final Set<String> friendIds = new HashSet<>();
        for (ObjectId id : doc.getList("friends", ObjectId.class, List.of())) {
            friendIds.add(id.toHexString());
        }
        final List<WalkRoute> saved = new ArrayList<>();
        for (ObjectId id : doc.getList("savedRoutes", ObjectId.class, List.of())) {
            final WalkRoute route = routeById.get(id.toHexString());
            if (route != null) {
                saved.add(route);
            }
        }
        return new Walker(doc.getObjectId("_id").toHexString(), doc.getString("username"),
                friendIds, saved);
    }

    /** Converts a Routes document, or returns null if it has fewer than two points. */
    private static WalkRoute toRoute(Document doc) {
        final List<Document> raw = new ArrayList<>(
                doc.getList("geolocationPoints", Document.class, List.of()));
        if (raw.size() < 2) {
            return null;
        }
        // Keep points in the order they were walked
        raw.sort(Comparator.comparing((Document p) -> p.getDate("timestamp"),
                Comparator.nullsLast(Comparator.<Date>naturalOrder())));

        final List<GeoPoint> points = new ArrayList<>();
        for (Document p : raw) {
            points.add(toGeoPoint(p.get("location", Document.class)));
        }
        final Document average = doc.get("averageGeolocation", Document.class);
        final GeoPoint center = average != null ? toGeoPoint(average) : mean(points);

        final ObjectId owner = doc.getObjectId("ownerId");
        final Number duration = (Number) doc.get("runDuration");
        final Number completions = (Number) doc.get("completionCount");
        return new WalkRoute(doc.getObjectId("_id").toHexString(), doc.getString("name"),
                owner == null ? null : owner.toHexString(), center, points,
                duration == null ? 0.0 : duration.doubleValue(),
                completions == null ? 0 : completions.intValue());
    }

    /** GeoJSON stores coordinates as [longitude, latitude]; GeoPoint is (latitude, longitude). */
    private static GeoPoint toGeoPoint(Document geoJson) {
        final List<Double> coordinates = geoJson.getList("coordinates", Double.class);
        return new GeoPoint(coordinates.get(1), coordinates.get(0));
    }

    private static GeoPoint mean(List<GeoPoint> points) {
        double lat = 0;
        double lng = 0;
        for (GeoPoint p : points) {
            lat += p.lat();
            lng += p.lng();
        }
        return new GeoPoint(lat / points.size(), lng / points.size());
    }
}
