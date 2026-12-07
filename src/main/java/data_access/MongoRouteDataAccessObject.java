package data_access;

import com.mongodb.MongoException;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Projections;
import com.mongodb.client.model.UpdateOptions;
import com.mongodb.client.model.Updates;
import entity.Geolocation;
import entity.Route;
import org.bson.Document;
import org.bson.types.ObjectId;
import use_case.save_route.SaveRouteDataAccessInterface;

import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

// Saves planned routes to the MongoDB Routes collection, in the same document shape as the rest of the team's data,
// and lists each route under its owner's savedRoutes in the Users collection.
public class MongoRouteDataAccessObject implements SaveRouteDataAccessInterface {

    private final MongoDatabase database;

    public MongoRouteDataAccessObject(MongoDatabase database) {
        this.database = database;
    }

    @Override
    public synchronized String save(Route route, String username) throws IOException {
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
        try {
            final MongoCollection<Document> users = database.getCollection(MongoRecommendationDataAccess.USERS);
            final Document owner = users.find(Filters.eq("username", username))
                    .projection(Projections.include("_id")).first();
            if (owner == null) {
                throw new IOException("there is no user called " + username + ".");
            }
            // The owner and walking stats are only written when the route is first stored.
            final Document firstSaveOnly = new Document("ownerId", owner.getObjectId("_id"))
                    .append("runDuration", route.getRunDuration())
                    .append("completionCount", route.getCompletionCount())
                    .append("createdAt", new Date());
            database.getCollection(MongoRecommendationDataAccess.ROUTES).updateOne(Filters.eq("_id", id),
                    new Document("$set", routeFields).append("$setOnInsert", firstSaveOnly),
                    new UpdateOptions().upsert(true));
            users.updateOne(Filters.eq("_id", owner.getObjectId("_id")), Updates.addToSet("savedRoutes", id));
        }
        catch (MongoException | IllegalArgumentException e) {
            throw new IOException("the database could not be reached.", e);
        }
        return id.toHexString();
    }

    // GeoJSON lists longitude first: {type: "Point", coordinates: [longitude, latitude]}.
    private static Document geoJson(Geolocation location) {
        return new Document("type", "Point")
                .append("coordinates", List.of(location.getLongitude(), location.getLatitude()));
    }
}
