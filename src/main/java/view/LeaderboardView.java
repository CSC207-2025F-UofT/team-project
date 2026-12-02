package view;

import entity.PuzzleType;
import entity.Solve;
import interface_adapter.leaderboard.LeaderboardController;
import interface_adapter.leaderboard.LeaderboardState;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Locale;

public class LeaderboardView extends JPanel {
    private final LeaderboardController controller;
    private final LeaderboardState state;
    private final String username;

    private final JComboBox<PuzzleType> puzzleSelector =
            new JComboBox<>(PuzzleType.values());
    private final JTextField dateField =
            new JTextField(LocalDate.now().toString(), 10);
    private final JLabel rankLabel = new JLabel();
    private final JTextArea resultsArea = new JTextArea();
    private final JButton moreButton = new JButton("View More");

    private int page = 0;

    public LeaderboardView(
            LeaderboardController controller,
            LeaderboardState state,
            String username
    ) {
        this.controller = controller;
        this.state = state;
        this.username = username;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        puzzleSelector.setSelectedItem(PuzzleType.THREE);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filters.add(new JLabel("Puzzle:"));
        filters.add(puzzleSelector);
        filters.add(new JLabel("Date (YYYY-MM-DD):"));
        filters.add(dateField);

        JButton searchButton = new JButton("Search");
        filters.add(searchButton);

        JPanel heading = new JPanel(new BorderLayout());
        JLabel title = new JLabel("Daily Leaderboard", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        heading.add(title, BorderLayout.NORTH);
        heading.add(filters, BorderLayout.SOUTH);

        resultsArea.setEditable(false);
        resultsArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));

        JPanel footer = new JPanel(new BorderLayout());
        footer.add(rankLabel, BorderLayout.WEST);
        footer.add(moreButton, BorderLayout.EAST);

        add(heading, BorderLayout.NORTH);
        add(new JScrollPane(resultsArea), BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);

        searchButton.addActionListener(event -> loadPage(0));
        moreButton.addActionListener(event -> loadPage(page + 1));

        loadPage(0);
    }

    private void loadPage(int requestedPage) {
        try {
            PuzzleType puzzle = (PuzzleType) puzzleSelector.getSelectedItem();
            LocalDate date = LocalDate.parse(dateField.getText().trim());

            page = requestedPage;
            controller.execute(puzzle, date, username, page);
            displayResults();
        } catch (DateTimeParseException exception) {
            JOptionPane.showMessageDialog(
                    this,
                    "Enter the date in YYYY-MM-DD format.",
                    "Invalid date",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void displayResults() {
        Integer userRank = state.getUserRank();

        if (userRank == null) {
            rankLabel.setText("Your rank: no solve recorded");
        } else {
            rankLabel.setText("Your rank: #" + userRank);
        }


        List<Solve> solves = state.getSolves();
        StringBuilder text = new StringBuilder("Rank   Username             Time\n");
        text.append("----------------------------------------\n");

        if (solves == null || solves.isEmpty()) {
            text.append("No solves found for these filters.");
        } else {
            for (int i = 0; i < solves.size(); i++) {
                Solve solve = solves.get(i);
                int displayedRank = page * 10 + i + 1;
                double seconds = solve.getSolveTime() / 1000.0;

                text.append(String.format(
                        Locale.ROOT,
                        "%-6d %-20s %.3f s%n",
                        displayedRank,
                        solve.getUsername(),
                        seconds
                ));
            }
        }

        resultsArea.setText(text.toString());
        moreButton.setEnabled(state.hasMore());
    }
}