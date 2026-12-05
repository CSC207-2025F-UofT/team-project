package app;

import data_access.FixedScrambleProvider;
import data_access.MongoDailyScrambleProvider;
import data_access.MongoSolveDataAccessObject;
import interface_adapter.daily_scramble.DailyScrambleController;
import interface_adapter.daily_scramble.DailyScramblePresenter;
import interface_adapter.daily_scramble.DailyScrambleViewModel;
import interface_adapter.ViewManagerModel;
import use_case.DailyScrambleProvider;
import use_case.load_scramble.LoadScrambleInputBoundary;
import use_case.load_scramble.LoadScrambleInteractor;
import use_case.submit_solve.SubmitSolveInputBoundary;
import use_case.submit_solve.SubmitSolveInteractor;
import view.DailyScrambleView;


import javax.swing.*;
import java.time.Clock;


/**
 * harcoded demo example (recreate in AppBuilder once DB is setup)
 */
public class DailyScrambleDemo {

    public static void main(String[] args) {
        // Swing components must be created on the Swing event thread
        SwingUtilities.invokeLater(DailyScrambleDemo::createAndShowWindow);
    }

    private static void createAndShowWindow() {
        // data access (temp): Mongo storage, placeholder scramble generator, hardcoded user
        MongoSolveDataAccessObject solveDataAccess = new MongoSolveDataAccessObject(() -> "tanish");
        DailyScrambleProvider scrambleProvider = new MongoDailyScrambleProvider(new FixedScrambleProvider());
        Clock clock = Clock.systemDefaultZone();

        DailyScrambleViewModel viewModel = new DailyScrambleViewModel();
        DailyScramblePresenter presenter = new DailyScramblePresenter(viewModel, new ViewManagerModel());

        LoadScrambleInputBoundary loadScrambleInteractor =
                new LoadScrambleInteractor(solveDataAccess, scrambleProvider, presenter, clock);
        SubmitSolveInputBoundary submitSolveInteractor =
                new SubmitSolveInteractor(solveDataAccess, scrambleProvider, presenter, clock);

        DailyScrambleController controller =
                new DailyScrambleController(loadScrambleInteractor, submitSolveInteractor);

        DailyScrambleView view = new DailyScrambleView(viewModel, controller);

        JFrame frame = new JFrame("Cuble - Daily Scramble (demo)");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(view);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        view.requestFocusInWindow();
    }
}