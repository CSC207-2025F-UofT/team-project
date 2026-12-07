package app;

import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import data_access.MongoRecommendationDataAccess;
import data_access.MongoRouteDataAccessObject;
import data_access.MongoUserDataAccessObject;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

// Connects to the database named by the MONGO_URI environment variable, then lets AppBuilder put the app together.
public final class Main {

    private static final String DATABASE_NAME = "StravaClone"; // MongoDB names are case-sensitive

    private Main() {
    }

    public static void main(String[] args) {
        final String uri = System.getenv("MONGO_URI");
        if (uri == null || uri.isBlank()) {
            System.err.println("MONGO_URI is not set. Add it to your run configuration's environment variables.");
            return;
        }

        final MongoDatabase database = MongoClients.create(uri).getDatabase(DATABASE_NAME);
        final MongoUserDataAccessObject userDataAccess = new MongoUserDataAccessObject(database);
        final MongoRecommendationDataAccess recommendationDataAccess = new MongoRecommendationDataAccess(database);

        SwingUtilities.invokeLater(() -> {
            final JFrame application = new AppBuilder()
                    .addMapView()
                    .addAddWaypointUseCase()
                    .addMoveWaypointUseCase()
                    .addFindPathUseCase()
                    .addLookUpPlaceNameUseCase()
                    .addSaveRouteUseCase(new MongoRouteDataAccessObject(database))
                    .addRecommendationsUseCase(recommendationDataAccess)
                    .addSignupUseCase(userDataAccess)
                    .addLoginUseCase(userDataAccess)
                    .addSearchUsersUseCase(userDataAccess)
                    .addAddFriendUseCase(userDataAccess)
                    .addListFriendsUseCase(userDataAccess)
                    .addViewStatsUseCase(userDataAccess)
                    .build();

            application.pack();
            application.setLocationRelativeTo(null);
            application.setVisible(true);
        });
    }
}
