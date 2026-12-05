package app;

import View.MasterView;
import View.RoutineAccessView;
import View.RoutineAddExerciseView;
import View.WorkoutDraftView;
import data_access.JsonRoutineRepository;
import data_access.InMemoryWorkoutDraftDataAccess;
import data_access.WorkoutDraftDataAccessInterface;
import data_access.ExerciseDbApi;
import data_access.SearchExerciseDataAccessInterface;
import data_access.SearchExerciseDataAccessObject;
import interface_adapter.Log_Workout.UseRoutineController;
import interface_adapter.Log_Workout.UseRoutinePresenter;
import interface_adapter.Log_Workout.WorkoutDraftViewModel;
import interface_adapter.MasterViewManager;
import interface_adapter.Routine_Access.RoutineAccessController;
import interface_adapter.Routine_Access.RoutineAccessPresenter;
import interface_adapter.Routine_Access.RoutineAccessViewModel;
import interface_adapter.Routine_Creation.RoutineCreationController;
import interface_adapter.Routine_Creation.RoutineCreationPresenter;
import interface_adapter.Routine_Creation.RoutineCreationViewModel;
import interface_adapter.Routine_Add_Exercise.RoutineAddExerciseViewModel;
import interface_adapter.Log_Workout.AddExerciseController;
import interface_adapter.Log_Workout.AddExercisePresenter;
import interface_adapter.Log_Workout.SearchExerciseController;
import interface_adapter.Log_Workout.SearchExercisePresenter;
import use_case.log_workout.use_routine.UseRoutineInputBoundary;
import use_case.log_workout.use_routine.UseRoutineInteractor;
import use_case.log_workout.use_routine.UseRoutineOutputBoundary;
import use_case.routine.RoutineRepository;
import use_case.routine.create.CreateRoutineInputBoundary;
import use_case.routine.create.CreateRoutineInteractor;
import use_case.routine.create.CreateRoutineOutputBoundary;
import use_case.routine.get.GetRoutinesInputBoundary;
import use_case.routine.get.GetRoutinesInteractor;
import use_case.routine.get.GetRoutinesOutputBoundary;
import use_case.exercise.ExerciseCatalogGateway;
import use_case.log_workout.add_exercise.AddExerciseInputBoundary;
import use_case.log_workout.add_exercise.AddExerciseInteractor;
import use_case.log_workout.add_exercise.AddExerciseOutputBoundary;
import use_case.log_workout.search_exercise.SearchExerciseInputBoundary;
import use_case.log_workout.search_exercise.SearchExerciseInteractor;
import use_case.log_workout.search_exercise.SearchExerciseOutputBoundary;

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
    private JPanel routineAddExerciseView;
    private RoutineAddExerciseViewModel routineAddExerciseViewModel;
    private boolean routineCreationUseCaseAdded;

    private WorkoutDraftView workoutDraftView;
    private WorkoutDraftViewModel workoutDraftViewModel;
    private WorkoutDraftDataAccessInterface workoutDraftDataAccess;
    private UseRoutineController useRoutineController;
    private boolean useRoutineUseCaseAdded;

    private SearchExerciseController searchExerciseController;
    private AddExerciseController addExerciseController;

    private boolean searchExerciseUseCaseAdded;
    private boolean addExerciseUseCaseAdded;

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

        routineAccessView = new RoutineAccessView(
                masterViewManager,
                routineCreationViewModel,
                routineAccessViewModel
        );

        cardPanel.add(routineAccessView, RoutineAccessView.VIEW_NAME);
        return this;
    }

    /** Create the editor with the same ViewModel that the routine creation presenter will update. */
    public AppBuilder addRoutineAddExerciseView() {
        routineAddExerciseViewModel = new RoutineAddExerciseViewModel();

        routineAddExerciseView = new RoutineAddExerciseView(masterViewManager);

        cardPanel.add(
                routineAddExerciseView,
                RoutineAddExerciseViewModel.VIEW_NAME
        );

        return this;
    }

    /** Connect the routine retrieval use case to the routine access view. */
    public AppBuilder addRoutineAccessUseCase() {
        final GetRoutinesOutputBoundary outputBoundary =
                new RoutineAccessPresenter(routineAccessViewModel);

        final GetRoutinesInputBoundary interactor =
                new GetRoutinesInteractor(routineRepository, outputBoundary);

        final RoutineAccessController controller =
                new RoutineAccessController(interactor);

        routineAccessView.setRoutineAccessController(controller);

        return this;
    }

    /** Wire routine creation after its source and destination views exist. */
    public AppBuilder addRoutineCreationUseCase() {
        requireRoutineViews();

        if (routineCreationUseCaseAdded) {
            throw new IllegalStateException("Routine creation use case already added.");
        }

        final CreateRoutineOutputBoundary outputBoundary =
                new RoutineCreationPresenter(
                        masterViewManager,
                        routineCreationViewModel,
                        routineAddExerciseViewModel
                );

        final CreateRoutineInputBoundary interactor =
                new CreateRoutineInteractor(routineRepository, outputBoundary);

        final RoutineCreationController controller =
                new RoutineCreationController(interactor);

        routineAccessView.setRoutineCreationController(controller);
        routineCreationUseCaseAdded = true;

        return this;
    }

    /** Create and register the workout draft view. */
    public AppBuilder addWorkoutDraftView() {
        if (workoutDraftView != null) {
            throw new IllegalStateException("Workout draft view already added.");
        }

        workoutDraftViewModel = new WorkoutDraftViewModel();

        workoutDraftView = new WorkoutDraftView(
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

    /** Creates and connects the use-routine use case. */
    public AppBuilder addUseRoutineUseCase() {
        if (workoutDraftView == null) {
            throw new IllegalStateException(
                    "Add the workout draft view before wiring the use case."
            );
        }

        if (useRoutineUseCaseAdded) {
            throw new IllegalStateException("Use routine use case already added.");
        }

        workoutDraftDataAccess = new InMemoryWorkoutDraftDataAccess();

        final UseRoutineOutputBoundary outputBoundary =
                new UseRoutinePresenter(
                        masterViewManager,
                        workoutDraftViewModel
                );

        final UseRoutineInputBoundary interactor =
                new UseRoutineInteractor(
                        routineRepository,
                        workoutDraftDataAccess,
                        outputBoundary
                );

        useRoutineController = new UseRoutineController(interactor);
        workoutDraftView.setUseRoutineController(useRoutineController);
        useRoutineUseCaseAdded = true;

        return this;
    }

    /**
     * Adds the search exercise use case to the application.
     *
     * @return this AppBuilder
     */
    public AppBuilder addSearchExerciseUseCase() {
        if (workoutDraftView == null) {
            throw new IllegalStateException(
                    "Add the workout draft view before wiring the use case."
            );
        }

        if (searchExerciseUseCaseAdded) {
            throw new IllegalStateException(
                    "Search exercise use case already added."
            );
        }

        ExerciseCatalogGateway exerciseCatalogGateway = new ExerciseDbApi();

        SearchExerciseDataAccessInterface searchExerciseDataAccess =
                new SearchExerciseDataAccessObject(exerciseCatalogGateway);

        SearchExerciseOutputBoundary outputBoundary =
                new SearchExercisePresenter(workoutDraftViewModel);

        SearchExerciseInputBoundary interactor =
                new SearchExerciseInteractor(
                        searchExerciseDataAccess,
                        outputBoundary
                );

        searchExerciseController = new SearchExerciseController(interactor);
        workoutDraftView.setSearchExerciseController(searchExerciseController);

        searchExerciseUseCaseAdded = true;

        return this;
    }

    /**
     * Adds the add exercise use case to the application.
     *
     * @return this AppBuilder
     */
    public AppBuilder addAddExerciseUseCase() {
        if (workoutDraftView == null) {
            throw new IllegalStateException(
                    "Add the workout draft view before wiring the use case."
            );
        }

        if (!useRoutineUseCaseAdded || workoutDraftDataAccess == null) {
            throw new IllegalStateException(
                    "Add the use routine use case before wiring add exercise."
            );
        }

        if (addExerciseUseCaseAdded) {
            throw new IllegalStateException(
                    "Add exercise use case already added."
            );
        }

        AddExerciseOutputBoundary outputBoundary =
                new AddExercisePresenter(workoutDraftViewModel);

        AddExerciseInputBoundary interactor =
                new AddExerciseInteractor(
                        workoutDraftDataAccess,
                        outputBoundary
                );

        addExerciseController = new AddExerciseController(interactor);
        workoutDraftView.setAddExerciseController(addExerciseController);

        addExerciseUseCaseAdded = true;

        return this;
    }

    private void requireRoutineViews() {
        if (routineAccessView == null || routineAddExerciseView == null) {
            throw new IllegalStateException(
                    "Add both routine views before wiring the use case."
            );
        }
    }

    /** Build the window; the caller is responsible for making it visible. */
    public JFrame build() {
        requireRoutineViews();

        if (!routineCreationUseCaseAdded) {
            throw new IllegalStateException(
                    "Add the routine creation use case before building."
            );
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
