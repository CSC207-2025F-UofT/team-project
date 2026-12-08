package app;

import data_access.MongoLeaderboardDataAccessObject;
import interface_adapter.leaderboard.LeaderboardController;
import interface_adapter.leaderboard.LeaderboardPresenter;
import interface_adapter.leaderboard.LeaderboardState;
import use_case.leaderboard.LeaderboardInteractor;
import view.LeaderboardView;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class LeaderboardDemo {
    private LeaderboardDemo() {
        // Entry point only: not instantiated.
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MongoLeaderboardDataAccessObject dataAccess =
                    new MongoLeaderboardDataAccessObject();

            LeaderboardState state = new LeaderboardState();
            LeaderboardPresenter presenter =
                    new LeaderboardPresenter(state);
            LeaderboardInteractor interactor =
                    new LeaderboardInteractor(dataAccess, presenter);
            LeaderboardController controller =
                    new LeaderboardController(interactor);

            JFrame frame = new JFrame("Cuble Daily Leaderboard");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(
                    new LeaderboardView(controller, state, () -> "Jiu", frame::dispose)
            );
            frame.setSize(700, 450);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}