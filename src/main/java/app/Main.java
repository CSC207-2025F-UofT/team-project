package app;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import data_access.MongoUserDataAccessObject;

import javax.swing.*;

// Connects to the database, then lets AppBuilder put the app together.
public class Main {
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public final class Main {

    private Main() {
    }

    private static final String DATABASE_NAME = "StravaClone"; // MongoDB names are case-sensitive

    public static void main(String[] args) {
        final String uri = System.getenv("MONGODB_URI");
        if (uri == null || uri.isBlank()) {
            System.err.println("MONGODB_URI is not set. Add it to your run configuration's environment variables.");
            return;
        }

        final MongoClient client = MongoClients.create(uri);
        final MongoUserDataAccessObject userDataAccess =
                new MongoUserDataAccessObject(client.getDatabase(DATABASE_NAME));

        SwingUtilities.invokeLater(() -> {
            final JFrame application = new AppBuilder()
                    .addMapView()
                    .addAddWaypointUseCase()
                    .addSignupUseCase(userDataAccess)
                    .addLoginUseCase(userDataAccess)
                    .addSearchUsersUseCase(userDataAccess)
                    .addAddFriendUseCase(userDataAccess)
                    .addListFriendsUseCase(userDataAccess)
                    .addViewStatsUseCase(userDataAccess)
                    .addMoveWaypointUseCase()
                    .addFindPathUseCase()
                    .addLookUpPlaceNameUseCase()
                    .addSaveRouteUseCase()
                    .build();

            application.pack();
            application.setLocationRelativeTo(null);
            application.setVisible(true);
        });
    }
}
