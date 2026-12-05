package app;

import javax.swing.JFrame;

/*
 * Adapted from the CSC207 ca-login example:
 * https://github.com/annie-yts/ca-login
 * Changes: adds the Profile view instead of LoggedIn;
 * adds the Account Settings view, change username, change password, and delete account; profile stats; export.
 */

/** The entry point of the Food Passport application. */
public class Main {
    public static void main(String[] args) {
        final AppBuilder appBuilder = new AppBuilder();
        final JFrame application =
                appBuilder
                        .addLoginView()
                        .addSignupView()
                        .addHomeView()
                        .addWorldMapView()
                        .addStampView()
                        .addProfileView()
                        .addAccountSettingsView()
                        .addDiscoverDishesView()
                        .addFindRestaurantsView()
                        .addSignupUseCase()
                        .addLoginUseCase()
                        .addLogoutUseCase()
                        .addChangePasswordUseCase()
                        .addChangeUsernameUseCase()
                        .addDeleteAccountUseCase()
                        .addViewProfileUseCase()
                        .addExportStatsUseCase()
                        .addDeleteStampUseCase()
                        .addDiscoverDishesUseCase()
                        .addFindRestaurantsUseCase()
                        .build();
        application.pack();
        application.setLocationRelativeTo(null);
        application.setVisible(true);
    }
}
