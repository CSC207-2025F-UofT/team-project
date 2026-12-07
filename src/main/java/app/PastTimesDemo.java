package app;

import data_access.InMemoryPastTimesDataAccessObject;
import entity.PuzzleType;
import entity.Scramble;
import entity.Solve;
import interface_adapter.past_times.PastTimesController;
import interface_adapter.past_times.PastTimesPresenter;
import interface_adapter.past_times.PastTimesViewModel;
import use_case.view_past_times.ViewPastTimesInputBoundary;
import use_case.view_past_times.ViewPastTimesInteractor;
import view.PastTimesView;

import javax.swing.*;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Random;

/**
 * hardcoded demo example with sample solves (recreate in AppBuilder once the app is wired up)
 */
public class PastTimesDemo {

    public static void main(String[] args) {
        // Swing components must be created on the Swing event thread
        SwingUtilities.invokeLater(PastTimesDemo::createAndShowWindow);
    }

    private static void createAndShowWindow() {
        // data access (temp): in-memory solves for a hardcoded user -----
        InMemoryPastTimesDataAccessObject dataAccess = new InMemoryPastTimesDataAccessObject();
        dataAccess.setCurrentUsername("jae");
        Clock clock = Clock.systemDefaultZone();
        seedSampleSolves(dataAccess, LocalDate.now(clock));

        PastTimesViewModel viewModel = new PastTimesViewModel();
        PastTimesPresenter presenter = new PastTimesPresenter(viewModel);

        ViewPastTimesInputBoundary interactor = new ViewPastTimesInteractor(dataAccess, presenter, clock);
        PastTimesController controller = new PastTimesController(interactor);

        PastTimesView view = new PastTimesView(viewModel, controller);

        JFrame frame = new JFrame("Cuble - Past Times (demo)");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(view);
        frame.setSize(900, 600);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        view.loadInitial();
    }

    /** Adds random solves over the last 60 days for 2x2x2, 3x3x3 and 4x4x4 (fixed seed, so it's repeatable). */
    private static void seedSampleSolves(InMemoryPastTimesDataAccessObject dataAccess, LocalDate today) {
        Random random = new Random(207);
        for (int daysAgo = 0; daysAgo < 60; daysAgo++) {
            LocalDate date = today.minusDays(daysAgo);
            if (random.nextInt(3) == 0) {
                addSolve(dataAccess, PuzzleType.THREE, date, 9000 + random.nextInt(12000));
            }
            if (random.nextInt(4) == 0) {
                addSolve(dataAccess, PuzzleType.TWO, date, 2000 + random.nextInt(5000));
            }
            if (random.nextInt(5) == 0) {
                addSolve(dataAccess, PuzzleType.FOUR, date, 40000 + random.nextInt(40000));
            }
        }
    }

    private static void addSolve(InMemoryPastTimesDataAccessObject dataAccess,
                                 PuzzleType puzzleType, LocalDate date, long solveTime) {
        Scramble scramble = new Scramble(puzzleType, date, "R U R' U' (sample)");
        dataAccess.save(new Solve("jae", scramble, solveTime));
    }
}
