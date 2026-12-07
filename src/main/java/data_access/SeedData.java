package data_access;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.bson.Document;
import org.bson.types.ObjectId;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Projections;

import entity.GeoPoint;
import use_case.recommendation.FrechetRouteSimilarity;
import use_case.recommendation.GeoMath;
import use_case.recommendation.RecommendationInteractor;
import use_case.recommendation.ScoredRoute;
import use_case.recommendation.ScoredWalker;

/**
 * Development tool: fills the database with fake users and routes, then prints recommendations.
 * Set the MONGO_URI environment variable first. Fake documents carry seed=true, so re-running
 * only deletes fake data. Routes sit around San Francisco, near the original alice_runs sample.
 */
public final class SeedData {

    private static final String DATABASE = "StravaClone";
    private static final double BASE_LAT = 37.7749;
    private static final double BASE_LNG = -122.4194;
    private static final int USER_COUNT = 20;

    private SeedData() {
    }

    /**
     * Seeds the database and prints a few recommendations.
     *
     * @param args unused
     */
    public static void main(String[] args) {
        final String uri = System.getenv("MONGO_URI");
        if (uri == null || uri.isBlank()) {
            throw new IllegalStateException("Set the MONGO_URI environment variable first.");
        }
        try (MongoClient client = MongoClients.create(uri)) {
            final MongoDatabase db = client.getDatabase(DATABASE);
            seed(db);

            final RecommendationInteractor interactor = new RecommendationInteractor(
                    new MongoRecommendationDataAccess(db), new FrechetRouteSimilarity());
            final String firstUserId = db.getCollection(MongoRecommendationDataAccess.USERS)
                    .find(Filters.eq("username", "seed_user_0")).first()
                    .getObjectId("_id").toHexString();

            System.out.println("Similar routes for seed_user_0:");
            for (ScoredRoute s : interactor.recommendSimilarRoutes(firstUserId, 5)) {
                System.out.printf("  %-10s score=%.3f%n", s.route().name(), s.score());
            }
            System.out.println("Similar users for seed_user_0:");
            for (ScoredWalker s : interactor.recommendSimilarWalkers(firstUserId, 5)) {
                System.out.printf("  %-12s score=%.3f%n", s.walker().username(), s.score());
            }
            System.out.println("Popular routes near San Francisco:");
            for (ScoredRoute s : interactor.popularRoutesNear(
                    new GeoPoint(BASE_LAT, BASE_LNG), 10.0, 5)) {
                System.out.printf("  %-10s completions=%.0f%n", s.route().name(), s.score());
            }
        }
    }

    private static void seed(MongoDatabase db) {
        final MongoCollection<Document> users =
                db.getCollection(MongoRecommendationDataAccess.USERS);
        final MongoCollection<Document> routes =
                db.getCollection(MongoRecommendationDataAccess.ROUTES);
        final MongoCollection<Document> recs =
                db.getCollection(MongoRecommendationDataAccess.RECOMMENDATIONS);

        // Remove old fake data and the recommendations that belonged to it
        final List<ObjectId> oldIds = new ArrayList<>();
        for (Document d : users.find(Filters.eq("seed", true))
                .projection(Projections.include("_id"))) {
            oldIds.add(d.getObjectId("_id"));
        }
        if (!oldIds.isEmpty()) {
            recs.deleteMany(Filters.in("userId", oldIds));
        }
        users.deleteMany(Filters.eq("seed", true));
        routes.deleteMany(Filters.eq("seed", true));

        final Random random = new Random(42);
        final List<List<GeoPoint>> bases = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            bases.add(randomWalk(random));
        }

        // Each user owns 2-4 routes (noisy copies of the base paths) and saves one more
        final List<ObjectId> userIds = new ArrayList<>();
        for (int u = 0; u < USER_COUNT; u++) {
            userIds.add(new ObjectId());
        }
        final List<Document> routeDocs = new ArrayList<>();
        final List<List<ObjectId>> owned = new ArrayList<>();
        for (int u = 0; u < USER_COUNT; u++) {
            final double speedKmh = 4.0 + random.nextDouble() * 3.0;
            final List<ObjectId> mine = new ArrayList<>();
            final int count = 2 + random.nextInt(3);
            for (int j = 0; j < count; j++) {
                final int base = random.nextInt(bases.size());
                final Document doc = routeDoc(userIds.get(u), "Route " + base,
                        variant(random, bases.get(base), random.nextBoolean()), speedKmh);
                routeDocs.add(doc);
                mine.add(doc.getObjectId("_id"));
            }
            owned.add(mine);
        }

        final List<List<ObjectId>> saved = new ArrayList<>();
        final Map<ObjectId, Integer> completions = new HashMap<>();
        for (int u = 0; u < USER_COUNT; u++) {
            final List<ObjectId> list = new ArrayList<>(owned.get(u));
            final List<ObjectId> theirs =
                    owned.get((u + 1 + random.nextInt(USER_COUNT - 1)) % USER_COUNT);
            list.add(theirs.get(random.nextInt(theirs.size())));
            saved.add(list);
            for (ObjectId id : list) {
                completions.merge(id, 1, Integer::sum);
            }
        }
        for (Document doc : routeDocs) {
            doc.append("completionCount", completions.getOrDefault(doc.getObjectId("_id"), 0));
        }
        routes.insertMany(routeDocs);

        final List<Document> userDocs = new ArrayList<>();
        for (int u = 0; u < USER_COUNT; u++) {
            userDocs.add(new Document("_id", userIds.get(u))
                    .append("username", "seed_user_" + u)
                    .append("passwordHash", "not-a-real-hash")
                    .append("friends", new ArrayList<ObjectId>())
                    .append("savedRoutes", saved.get(u))
                    .append("createdAt", new Date())
                    .append("seed", true));
        }
        users.insertMany(userDocs);
        System.out.println("Inserted " + routeDocs.size() + " routes and "
                + userDocs.size() + " users.");
    }

    private static Document geoJson(GeoPoint p) {
        return new Document("type", "Point").append("coordinates", List.of(p.lng(), p.lat()));
    }

    private static Document routeDoc(ObjectId ownerId, String name, List<GeoPoint> points,
                                     double speedKmh) {
        final long startMs = System.currentTimeMillis() - 24L * 3600 * 1000;
        final List<Document> geolocationPoints = new ArrayList<>();
        double km = 0;
        double lat = 0;
        double lng = 0;
        for (int i = 0; i < points.size(); i++) {
            if (i > 0) {
                km += GeoMath.distanceKm(points.get(i - 1), points.get(i));
            }
            lat += points.get(i).lat();
            lng += points.get(i).lng();
            final long offsetMs = (long) (km / speedKmh * 3600_000);
            geolocationPoints.add(new Document("location", geoJson(points.get(i)))
                    .append("timestamp", new Date(startMs + offsetMs)));
        }
        final GeoPoint center = new GeoPoint(lat / points.size(), lng / points.size());
        return new Document("_id", new ObjectId())
                .append("name", name)
                .append("ownerId", ownerId)
                .append("averageGeolocation", geoJson(center))
                .append("geolocationPoints", geolocationPoints)
                .append("runDuration", (int) Math.round(km / speedKmh * 3600))
                .append("createdAt", new Date())
                .append("seed", true);
    }

    /** A wandering walk of 15-40 points, roughly 120 m apart. */
    private static List<GeoPoint> randomWalk(Random random) {
        double lat = BASE_LAT + (random.nextDouble() - 0.5) * 0.08;
        double lng = BASE_LNG + (random.nextDouble() - 0.5) * 0.12;
        double heading = random.nextDouble() * 2 * Math.PI;
        final int count = 15 + random.nextInt(26);
        final List<GeoPoint> points = new ArrayList<>();
        points.add(new GeoPoint(lat, lng));
        for (int i = 1; i < count; i++) {
            heading += (random.nextDouble() - 0.5);
            final double stepKm = 0.12;
            lat += stepKm * Math.cos(heading) / 111.0;
            lng += stepKm * Math.sin(heading) / (111.0 * Math.cos(Math.toRadians(lat)));
            points.add(new GeoPoint(lat, lng));
        }
        return points;
    }

    /** The same path with each point nudged by about 30 m; optionally every other point. */
    private static List<GeoPoint> variant(Random random, List<GeoPoint> base, boolean sparse) {
        final List<GeoPoint> out = new ArrayList<>();
        for (int i = 0; i < base.size(); i++) {
            if (sparse && i % 2 != 0 && i != base.size() - 1) {
                continue;
            }
            final GeoPoint p = base.get(i);
            out.add(new GeoPoint(p.lat() + (random.nextDouble() - 0.5) * 0.0005,
                    p.lng() + (random.nextDouble() - 0.5) * 0.0005));
        }
        return out;
    }
}
