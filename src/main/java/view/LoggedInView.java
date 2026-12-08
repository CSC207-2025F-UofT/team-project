package view;

import interface_adapter.logged_in.LoggedInState;
import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.logged_in.LoggedInViewModelListener;
import interface_adapter.logout.LogoutController;
import interface_adapter.daily_scramble.DailyScrambleController;
import interface_adapter.past_times.PastTimesController;

import javax.swing.*;
import java.awt.*;

public class LoggedInView extends JPanel implements LoggedInViewModelListener {
    private final JButton dailyScrambleButton = new JButton("Solve Daily Scramble");
    private final JButton leaderboardButton = new JButton("Leaderboard");
    private final JButton friendsButton = new JButton("Friends");
    private final JButton pastTimesButton = new JButton("View Past Times");
    private final JButton friendsButton = new JButton("Friends");
    private final JButton logoutButton = new JButton("Log out");

    public LoggedInView(LoggedInViewModel viewModel, LogoutController logoutController,
                        DailyScrambleController dailyScrambleController,
                        Runnable openLeaderboard,
                        PastTimesController pastTimesController,
                        Runnable openFriends) {
        viewModel.addListener(this);

        setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);

        c.gridy = 0;
        add(dailyScrambleButton, c);

        c.gridy = 1;
        add(leaderboardButton, c);

        c.gridy = 3;
        add(friendsButton, c);

        c.gridy = 2;
        add(pastTimesButton, c);

        c.gridy = 4;
        add(logoutButton, c);

        dailyScrambleButton.addActionListener(e -> dailyScrambleController.switchToDailyScrambleView());
        leaderboardButton.addActionListener(e -> openLeaderboard.run());
        friendsButton.addActionListener(e -> openFriends.run());
        pastTimesButton.addActionListener(e -> pastTimesController.switchToPastTimesView());
        friendsButton.addActionListener(e -> openFriends.run());
        logoutButton.addActionListener(e -> logoutController.execute());
    }

    @Override
    public void loggedInStateChanged(LoggedInState state) {
        String name = state.getUsername();
    }
}