package app;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        AppBuilder appBuilder = new AppBuilder();
        JFrame application = appBuilder
                .addLoginView()
                .addSignupView()
                .addLoggedInView()
                .addSearchResultsView()
                .addSignupUseCase()
                .addLoginUseCase()
                .addLogoutUseCase()
                .addSpotifyUseCases()
                .addSearchTracksUseCase()
                .build();

        application.pack();
        application.setLocationRelativeTo(null);
        application.setVisible(true);
    }
}
