package app;

import data_access.MongoConnection;

import javax.swing.*;

public class Main {
    private Main() {
        // Entry point only: not instantiated.
    }

    public static void main(String[] args) {
        Runtime.getRuntime().addShutdownHook(new Thread(MongoConnection::close));

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new AppBuilder()
                    .addLoginUseCase()
                    .addSignupUseCase()
                    .addLogoutUseCase()
                    .addDailyScrambleUseCase()
                    .addLeaderboardUseCase()
                    .addFriendsUseCase()
                    .addPastTimesUseCase()
                    .addFriendsUseCase()
                    .addLoginView()
                    .addSignupView()
                    .addLoggedInView()
                    .addDailyScrambleView()
                    .addLeaderboardView()
                    .addFriendsView()
                    .addPastTimesView()
                    .addFriendsView()
                    .build();
            frame.setVisible(true);
        });
    }
}