package data_access;

import com.mongodb.MongoException;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.UpdateOptions;
import entity.Geolocation;
import entity.Route;
import org.bson.Document;
import org.bson.types.ObjectId;
import use_case.save_route.SaveRouteDataAccessInterface;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

// Saves planned routes to the MongoDB Routes collection, in the same document shape as the rest of the team's data.
// Connects on the first save, using the connection string from the MONGO_URI environment variable.
public class MongoRouteDataAccessObject implements SaveRouteDataAccessInterface {

    private static final String DATABASE = "StravaClone";

    private final String connectionString;
    private MongoCollection<Document> routes;

    // connectionString may be null (MONGO_URI not set); saving then fails with an explanation instead of crashing.
    public MongoRouteDataAccessObject(String connectionString) {
        this.connectionString = connectionString;
    }

    @Override
    public synchronized String save(Route route) throws IOException {
        final ObjectId id = route.getId() == null ? new ObjectId() : new ObjectId(route.getId());
        final Document routeFields = new Document("name", route.getName())
                .append("mainWaypoints", route.getMainWaypoints().stream()
                        .map(MongoRouteDataAccessObject::geoJson).collect(Collectors.toList()))
                .append("geolocationPoints", route.getGeolocationPoints().stream()
                        .map(point -> new Document("location", geoJson(point.getLocation()))
                                .append("timestamp", Date.from(point.getTimestamp())))
                        .collect(Collectors.toList()))
                .append("averageGeolocation", route.getAverageGeolocation()
                        .map(MongoRouteDataAccessObject::geoJson).orElse(null));
        // Walking stats belong to other features, so they are only written when the route is first stored.
        final Document firstSaveOnly = new Document("runDuration", route.getRunDuration())
                .append("completionCount", route.getCompletionCount())
                .append("createdAt", new Date());
        try {
            routes().updateOne(Filters.eq("_id", id),
                    new Document("$set", routeFields).append("$setOnInsert", firstSaveOnly),
                    new UpdateOptions().upsert(true));
        }
        catch (MongoException | IllegalArgumentException e) {
            throw new IOException("the database could not be reached.", e);
        }
        return id.toHexString();
    }

    private MongoCollection<Document> routes() throws IOException {
        if (routes == null) {
            if (connectionString == null || connectionString.isBlank()) {
                throw new IOException("set the MONGO_URI environment variable to the database connection string.");
            }
            routes = MongoClients.create(connectionString).getDatabase(DATABASE)
                    .getCollection(MongoRecommendationDataAccess.ROUTES);
        }
        return routes;
    }

    // GeoJSON lists longitude first: {type: "Point", coordinates: [longitude, latitude]}.
    private static Document geoJson(Geolocation location) {
        return new Document("type", "Point")
                .append("coordinates", List.of(location.getLongitude(), location.getLatitude()));
    }
}
