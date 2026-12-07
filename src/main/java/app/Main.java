package app;

import data_access.MongoConnection;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        Runtime.getRuntime().addShutdownHook(new Thread(MongoConnection::close));

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new AppBuilder()
                    .addLoginUseCase()
                    .addSignupUseCase()
                    .addLogoutUseCase()
                    .addDailyScrambleUseCase()
                    .addLeaderboardUseCase()
                    .addLoginView()
                    .addSignupView()
                    .addLoggedInView()
                    .addDailyScrambleView()
                    .addLeaderboardView()
                    .build();
            frame.setVisible(true);
        });
    }
}