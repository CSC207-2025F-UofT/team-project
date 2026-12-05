package app;

import View.MasterView;
import View.RoutineEditingView;
import View.RoutinesAccessView;
import View.RoutineAddExerciseView;
// import View.WorkoutDraftView;
import data_access.JsonRoutineRepository;
import data_access.InMemoryWorkoutDraftDataAccess;
import data_access.WorkoutDraftDataAccessInterface;
import interface_adapter.Log_Workout.UseRoutineController;
import interface_adapter.Log_Workout.UseRoutinePresenter;
import interface_adapter.Log_Workout.WorkoutDraftViewModel;
import interface_adapter.MasterViewManager;
import interface_adapter.Routine_Add_Exercise.RoutineAddExerciseController;
import interface_adapter.Routine_Add_Exercise.RoutineAddExercisePresenter;
import interface_adapter.Routine_Editing.RoutineEditingController;
import interface_adapter.Routine_Editing.RoutineEditingPresenter;
import interface_adapter.Routine_Editing.RoutineEditingViewModel;
import interface_adapter.Routines_Access.RoutinesAccessController;
import interface_adapter.Routines_Access.RoutinesAccessPresenter;
import interface_adapter.Routines_Access.RoutinesAccessViewModel;
import interface_adapter.Routine_Creation.RoutineCreationController;
import interface_adapter.Routine_Creation.RoutineCreationPresenter;
import interface_adapter.Routine_Creation.RoutineCreationViewModel;
import interface_adapter.Routine_Add_Exercise.RoutineAddExerciseViewModel;
import use_case.log_workout.use_routine.UseRoutineInputBoundary;
import use_case.log_workout.use_routine.UseRoutineInteractor;
import use_case.log_workout.use_routine.UseRoutineOutputBoundary;
import use_case.routine.RoutineRepository;
import use_case.routine.add_exercise.RoutineAddExerciseInputBoundary;
import use_case.routine.add_exercise.RoutineAddExerciseInteractor;
import use_case.routine.add_exercise.RoutineAddExerciseOutputBoundary;
import use_case.routine.create.CreateRoutineInputBoundary;
import use_case.routine.create.CreateRoutineInteractor;
import use_case.routine.create.CreateRoutineOutputBoundary;
import use_case.routine.get.GetRoutinesInputBoundary;
import use_case.routine.get.GetRoutinesInteractor;
import use_case.routine.get.GetRoutinesOutputBoundary;
import use_case.routine.get_single.GetRoutineInputBoundary;
import use_case.routine.get_single.GetRoutineInteractor;
import use_case.routine.get_single.GetRoutineOutputBoundary;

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

    private RoutinesAccessView routineAccessView;
    private RoutineCreationViewModel routineCreationViewModel;
    private RoutinesAccessViewModel routinesAccessViewModel;
    private RoutineEditingView routineEditingView;
    private RoutineEditingViewModel routineEditingViewModel;
    private RoutineAddExerciseViewModel routineAddExerciseViewModel;
    private boolean routineCreationUseCaseAdded;
    private boolean routinesAddExerciseUseCaseAdded;

    // private WorkoutDraftView workoutDraftView;
    private WorkoutDraftViewModel workoutDraftViewModel;
    private WorkoutDraftDataAccessInterface workoutDraftDataAccess;
    private UseRoutineController useRoutineController;
    private boolean useRoutineUseCaseAdded;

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
        routinesAccessViewModel = new RoutinesAccessViewModel();
        routineAccessView = new RoutinesAccessView(masterViewManager, routineCreationViewModel, routinesAccessViewModel);
        cardPanel.add(routineAccessView, RoutinesAccessView.VIEW_NAME);
        return this;
    }

    /** Create the routine editor and its embedded exercise creation overlay. */
    public AppBuilder addRoutineEditingView() {
        if (routineEditingView != null) {
            throw new IllegalStateException("Routine editing view already added.");
        }
        routineEditingViewModel = new RoutineEditingViewModel();
        routineAddExerciseViewModel = new RoutineAddExerciseViewModel();
        routineEditingView = new RoutineEditingView(masterViewManager, routineEditingViewModel, routineAddExerciseViewModel);
        cardPanel.add(routineEditingView, RoutineEditingView.VIEW_NAME);
        return this;
    }

    public AppBuilder addRoutineAccessUseCase() {
        final GetRoutinesOutputBoundary outputBoundary = new RoutinesAccessPresenter(routinesAccessViewModel);

        final GetRoutinesInputBoundary interactor = new GetRoutinesInteractor(routineRepository, outputBoundary);

        final RoutinesAccessController routinesAccessController = new RoutinesAccessController(interactor);

        routineAccessView.setRoutineAccessController(routinesAccessController);

        return this;
    }

    public AppBuilder addRoutineEditingUseCase() {
        final GetRoutineOutputBoundary outputBoundary = new RoutineEditingPresenter(routineEditingViewModel, masterViewManager);

        final GetRoutineInputBoundary interactor = new GetRoutineInteractor(routineRepository, outputBoundary);

        final RoutineEditingController routineEditingController = new RoutineEditingController(interactor);

        routineEditingView.setRoutineEditingController(routineEditingController);

        return this;
    }

    /** Wire routine creation after its source and destination views exist. */
    public AppBuilder addRoutineCreationUseCase() {
        requireRoutineViews();
        if (routineCreationUseCaseAdded) {
            throw new IllegalStateException("Routine creation use case already added.");
        }

        final CreateRoutineOutputBoundary outputBoundary = new RoutineCreationPresenter(
                masterViewManager, routineCreationViewModel, routineEditingViewModel);
        final CreateRoutineInputBoundary interactor = new CreateRoutineInteractor(
                routineRepository, outputBoundary);
        final RoutineCreationController controller = new RoutineCreationController(interactor);
        routineAccessView.setRoutineCreationController(controller);
        routineCreationUseCaseAdded = true;
        return this;
    }

    /**
     * Creates and connects the use-routine use case.
     */
    /*
    public AppBuilder addUseRoutineUseCase() {
        if (workoutDraftView == null) {
            throw new IllegalStateException("Add the workout draft view before wiring the use case.");
        }
        if (useRoutineUseCaseAdded) {
            throw new IllegalStateException("Use routine use case already added.");
        }

        workoutDraftDataAccess = new InMemoryWorkoutDraftDataAccess();

        UseRoutineOutputBoundary outputBoundary = new UseRoutinePresenter(
                masterViewManager,
                workoutDraftViewModel
        );

        UseRoutineInputBoundary interactor = new UseRoutineInteractor(
                routineRepository,
                workoutDraftDataAccess,
                outputBoundary
        );

        useRoutineController = new UseRoutineController(interactor);
        workoutDraftView.setUseRoutineController(useRoutineController);
        useRoutineUseCaseAdded = true;

        return this;
    }
*/
    /** Wire add exercise after its source and destination views exist. */
    public AppBuilder addRoutineAddExerciseUseCase() {
        requireRoutineViews();
        if (routinesAddExerciseUseCaseAdded) {
            throw new IllegalStateException("Routine add exercise use case already added.");
        }

        final RoutineAddExerciseOutputBoundary outputBoundary = new RoutineAddExercisePresenter(
                routineAddExerciseViewModel, masterViewManager, routineEditingViewModel
        );
        final RoutineAddExerciseInputBoundary interactor = new RoutineAddExerciseInteractor(
                routineRepository, outputBoundary
        );
        final RoutineAddExerciseController controller = new RoutineAddExerciseController(interactor);
        routineEditingView.setRoutineAddExerciseController(controller);
        routinesAddExerciseUseCaseAdded = true;
        return this;
    }

    private void requireRoutineViews() {
        if (routineAccessView == null || routineEditingView == null) {
            throw new IllegalStateException("Add both routine views before wiring the use case.");
        }
    }

    /**
     * Creates and registers the workout draft view with the application.
     * Initializes its ViewModel and connects it to the shared view manager.
     */
    /*
    public AppBuilder addWorkoutDraftView() {
        if (workoutDraftView != null) {
            throw new IllegalStateException("Workout draft view already added.");
        }

        workoutDraftViewModel = new WorkoutDraftViewModel();

        new WorkoutDraftView(
                masterViewManager,
                workoutDraftViewModel,
                useRoutineController
        );

        cardPanel.add(
                workoutDraftView,
                WorkoutDraftViewModel.VIEW_NAME
        );

        return this;
    }
*/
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
        masterViewManager.setState(RoutinesAccessView.VIEW_NAME);
        masterViewManager.notifyViewChanged();
        return application;
    }
}
