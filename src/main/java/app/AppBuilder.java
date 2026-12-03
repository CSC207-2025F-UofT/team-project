package app;

import View.MasterView;
import View.RoutineAccessView;
import View.RoutineAddExerciseView;
import data_access.JsonRoutineRepository;
import interface_adapter.MasterViewManager;
import interface_adapter.Routine_Access.RoutineAccessController;
import interface_adapter.Routine_Access.RoutineAccessPresenter;
import interface_adapter.Routine_Access.RoutineAccessViewModel;
import interface_adapter.Routine_Creation.RoutineCreationController;
import interface_adapter.Routine_Creation.RoutineCreationPresenter;
import interface_adapter.Routine_Creation.RoutineCreationViewModel;
import interface_adapter.Routine_Add_Exercise.RoutineAddExerciseViewModel;
import use_case.routine.RoutineRepository;
import use_case.routine.create.CreateRoutineInputBoundary;
import use_case.routine.create.CreateRoutineInteractor;
import use_case.routine.create.CreateRoutineOutputBoundary;
import use_case.routine.get.GetRoutinesInputBoundary;
import use_case.routine.get.GetRoutinesInteractor;
import use_case.routine.get.GetRoutinesOutputBoundary;

import javax.swing.*;
import java.awt.CardLayout;
import java.nio.file.Path;
import java.util.Objects;

/** Assembles the workout application's views and use cases. */
public class AppBuilder {
    private final JPanel cardPanel = new JPanel();
    private final CardLayout cardLayout = new CardLayout();
    private final MasterViewManager masterViewManager = new MasterViewManager();
    private final MasterView masterView =
            new MasterView(cardPanel, cardLayout, masterViewManager);

    // Shared by all routine-related use cases.
    private final RoutineRepository routineRepository;

    private RoutineAccessView routineAccessView;
    private RoutineCreationViewModel routineCreationViewModel;
    private RoutineAccessViewModel routineAccessViewModel;
    private RoutineCreationController routineCreationController;
    private JPanel routineAddExerciseView;
    private RoutineAddExerciseViewModel routineAddExerciseViewModel;
    private boolean routineCreationUseCaseAdded;

    public AppBuilder() {
        this(Path.of("data", "routines.json"));
    }

    /** Use JSON persistence at a caller-specified path. */
    public AppBuilder(Path routineFile) {
        this(new JsonRoutineRepository(routineFile));
    }

    /** Allow a different repository implementation, including one for tests. */
    public AppBuilder(RoutineRepository routineRepository) {
        this.routineRepository = Objects.requireNonNull(routineRepository);
        cardPanel.setLayout(cardLayout);
    }

    /** Create the routine list and its embedded creation overlay. */
    public AppBuilder addRoutineAccessView() {
        if (routineAccessView != null) {
            throw new IllegalStateException("Routine access view already added.");
        }
        routineCreationViewModel = new RoutineCreationViewModel();
        routineAccessViewModel = new RoutineAccessViewModel();
        routineAccessView = new RoutineAccessView(masterViewManager, routineCreationViewModel, routineAccessViewModel);
        cardPanel.add(routineAccessView, RoutineAccessView.VIEW_NAME);
        return this;
    }

    /** Create the editor with the same ViewModel that the routine creation presenter will update. */
    public AppBuilder addRoutineAddExerciseView() {

        routineAddExerciseViewModel =
                new RoutineAddExerciseViewModel();

        routineAddExerciseView =
                new RoutineAddExerciseView(masterViewManager);

        cardPanel.add(
                routineAddExerciseView,
                RoutineAddExerciseViewModel.VIEW_NAME
        );

        return this;
    }

    public AppBuilder addRoutineAccessUseCase() {
        final GetRoutinesOutputBoundary outputBoundary = new RoutineAccessPresenter(routineAccessViewModel);

        final GetRoutinesInputBoundary interactor = new GetRoutinesInteractor(routineRepository, outputBoundary);

        final RoutineAccessController routineAccessController = new RoutineAccessController(interactor);

        routineAccessView.setRoutineAccessController(routineAccessController);

        return this;
    }


    /** Wire routine creation after its source and destination views exist. */
    public AppBuilder addRoutineCreationUseCase() {
        requireRoutineViews();
        if (routineCreationUseCaseAdded) {
            throw new IllegalStateException("Routine creation use case already added.");
        }

        final CreateRoutineOutputBoundary outputBoundary = new RoutineCreationPresenter(
                masterViewManager, routineCreationViewModel, routineAddExerciseViewModel);
        final CreateRoutineInputBoundary interactor = new CreateRoutineInteractor(
                routineRepository, outputBoundary);
        final RoutineCreationController controller = new RoutineCreationController(interactor);
        routineAccessView.setRoutineCreationController(controller);
        routineCreationUseCaseAdded = true;
        return this;
    }

    private void requireRoutineViews() {
        if (routineAccessView == null || routineAddExerciseView == null) {
            throw new IllegalStateException("Add both routine views before wiring the use case.");
        }
    }

    /** Build the window; the caller is responsible for making it visible. */
    public JFrame build() {
        requireRoutineViews();
        if (!routineCreationUseCaseAdded) {
            throw new IllegalStateException("Add the routine creation use case before building.");
        }
        final JFrame application = new JFrame("Workout Tracker");
        application.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        application.setContentPane(cardPanel);
        application.setSize(480, 750);
        application.setLocationRelativeTo(null);
        masterViewManager.setState(RoutineAccessView.VIEW_NAME);
        masterViewManager.notifyViewChanged();
        return application;
    }
}
