package app;

import data_access.InMemorySolveDataAccessObject;
import entity.PuzzleType;
import entity.Scramble;
import entity.Solve;
import interface_adapter.leaderboard.LeaderboardController;
import interface_adapter.leaderboard.LeaderboardPresenter;
import interface_adapter.leaderboard.LeaderboardState;
import use_case.leaderboard.LeaderboardInteractor;
import view.LeaderboardView;

import javax.swing.*;
import java.time.LocalDate;

public class LeaderboardDemo {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            InMemorySolveDataAccessObject dataAccess =
                    new InMemorySolveDataAccessObject();

            LocalDate today = LocalDate.now();
            Scramble scramble = new Scramble(
                    PuzzleType.THREE,
                    today,
                    "R U R' U'"
            );

            String[] names = {
                    "Jiu", "Tanish", "Adrian", "Jae", "Alice", "Lily",
                    "Kiersten", "Mehar", "Hamseka", "Nick", "Henry", "Joshua"
            };
            long[] times = {
                    14200, 9800, 12500, 11200, 13200, 10800,
                    17000, 15100, 11800, 12300, 14500, 10700
            };

            for (int i = 0; i < names.length; i++) {
                dataAccess.saveSolve(new Solve(names[i], scramble, times[i]));
            }

            LeaderboardState state = new LeaderboardState();
            LeaderboardPresenter presenter = new LeaderboardPresenter(state);
            LeaderboardInteractor interactor =
                    new LeaderboardInteractor(dataAccess, presenter);
            LeaderboardController controller =
                    new LeaderboardController(interactor);

            JFrame frame = new JFrame("Cuble Daily Leaderboard");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(new LeaderboardView(controller, state, "Jiu"));
            frame.setSize(700, 450);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}