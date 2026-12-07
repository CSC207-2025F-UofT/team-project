package app;

import View.Exercise_Views.ExerciseAccessView;
import View.Goal_Views.GoalAccessView;
import View.Goal_Views.GoalCompleteView;
import View.Goal_Views.GoalsChangeView;
import View.MasterView;
import View.Routine_Views.RoutineAccessView;
import View.Routine_Views.RoutineEditingView;
import View.Routine_Views.RoutinesAccessView;
// import View.WorkoutDraftView;
import View.Workout_Views.WorkoutAccessView;
import View.Workout_Views.WorkoutDraftView;
import View.Workout_Views.WorkoutHomepageView;
import data_access.*;
import interface_adapter.Exercise_Access.ExerciseAccessViewModel;
import interface_adapter.Routine_Access.RoutineAccessPresenter;
import interface_adapter.Routine_Access.RoutineAccessViewModel;
import interface_adapter.Routine_Remove_Exercise.RoutineRemoveExerciseController;
import interface_adapter.Routine_Remove_Exercise.RoutineRemoveExercisePresenter;
import interface_adapter.Routines_Delete_Routine.RoutinesDeleteRoutineController;
import interface_adapter.Routines_Delete_Routine.RoutinesDeleteRoutinePresenter;
import interface_adapter.Search_Exercise_Instructions.SearchExerciseInstructionsController;
import interface_adapter.Search_Exercise_Instructions.SearchExerciseInstructionsPresenter;
import interface_adapter.Search_Exercise_Instructions.SearchExerciseInstructionsViewModel;
import interface_adapter.Search_exercise.SearchExercisePresenter;
import interface_adapter.Search_exercise.SearchExerciseViewModel;
import interface_adapter.Workout.Workout_Create_New.WorkoutCreateNewController;
import interface_adapter.Workout.Workout_Create_New.WorkoutCreateNewPresenter;
import interface_adapter.Workout.Workout_Draft_Access.WorkoutDraftAccessController;
import interface_adapter.Workout.Workout_Draft_Access.WorkoutDraftAccessPresenter;
import interface_adapter.Workout.Workout_Draft_Add_Exercise.WorkoutDraftAddExercisePresenter;
import interface_adapter.Workout.Workout_Draft_Add_Exercise.WorkoutDraftAddExerciseViewModel;
import interface_adapter.Workout.Workout_Draft_Delete_Exercise.WorkoutDraftDeleteExerciseController;
import interface_adapter.Workout.Workout_Draft_Delete_Exercise.WorkoutDraftDeleteExercisePresenter;
import interface_adapter.Workout.Workout_Draft_Discard.WorkoutDraftDiscardController;
import interface_adapter.Workout.Workout_Draft_Discard.WorkoutDraftDiscardPresenter;
import interface_adapter.Workout.Workout_HomePage.Goal_Access.GoalAccessController;
import interface_adapter.Workout.Workout_HomePage.Goal_Access.GoalAccessPresenter;
import interface_adapter.Workout.Workout_HomePage.Goal_Access.GoalAccessViewModel;
import interface_adapter.Workout.Workout_HomePage.Goal_Complete.GoalCompleteController;
import interface_adapter.Workout.Workout_HomePage.Goal_Complete.GoalCompletePresenter;
import interface_adapter.Workout.Workout_HomePage.Goal_Complete.GoalCompleteViewModel;
import interface_adapter.Workout.Workout_HomePage.Goal_Creation.GoalCreationController;
import interface_adapter.Workout.Workout_HomePage.Goal_Creation.GoalCreationPresenter;
import interface_adapter.Workout.Workout_HomePage.Goal_Creation.GoalCreationViewModel;
import interface_adapter.Workout.Workout_HomePage.Goal_Delete.GoalDeleteController;
import interface_adapter.Workout.Workout_HomePage.Goal_Delete.GoalDeletePresenter;
import interface_adapter.Workout.Workout_HomePage.Goals_Access.GoalsAccessController;
import interface_adapter.Workout.Workout_HomePage.Goals_Access.GoalsAccessPresenter;
import interface_adapter.Workout.Workout_HomePage.Goals_Change.GoalsChangeViewModel;
import interface_adapter.Workout.Workout_HomePage.WorkoutHomepageViewModel;
import interface_adapter.Workout.Workout_Submit.WorkoutAccessViewModel;
import interface_adapter.Workout.Workout_Submit.WorkoutSubmitController;
import interface_adapter.Workout.Workout_Submit.WorkoutSubmitPresenter;
import interface_adapter.Workout.WorkoutDraftViewModel;
import interface_adapter.MasterViewManager;
import interface_adapter.Routine_Add_Exercise.RoutineAddExerciseController;
import interface_adapter.Routine_Add_Exercise.RoutineAddExercisePresenter;
import interface_adapter.Routine_Editing.GetRoutineController;
import interface_adapter.Routine_Editing.RoutineEditingPresenter;
import interface_adapter.Routine_Editing.RoutineEditingViewModel;
import interface_adapter.Routines_Access.RoutinesAccessController;
import interface_adapter.Routines_Access.RoutinesAccessPresenter;
import interface_adapter.Routines_Access.RoutinesAccessViewModel;
import interface_adapter.Routine_Creation.RoutineCreationController;
import interface_adapter.Routine_Creation.RoutineCreationPresenter;
import interface_adapter.Routine_Creation.RoutineCreationViewModel;
import interface_adapter.Routine_Add_Exercise.RoutineAddExerciseViewModel;
import interface_adapter.Workout.Workout_Draft_Add_Exercise.WorkoutDraftAddExerciseController;
import interface_adapter.Search_exercise.SearchExerciseController;
import interface_adapter.Workout.Workout_Use_Routine.WorkoutUseRoutineController;
import interface_adapter.Workout.Workout_Use_Routine.WorkoutUseRoutinePresenter;
import use_case.exercise.ExerciseCatalogGateway;
import use_case.exercise.get_exercise_instructions.GetExerciseInstructionsInputBoundary;
import use_case.exercise.get_exercise_instructions.GetExerciseInstructionsInteractor;
import use_case.exercise.get_exercise_instructions.GetExerciseInstructionsOutputBoundary;
import use_case.exercise.search_exercise.SearchExerciseInputBoundary;
import use_case.exercise.search_exercise.SearchExerciseInteractor;
import use_case.exercise.search_exercise.SearchExerciseOutputBoundary;
import use_case.goal.GoalRepository;
import use_case.goal.complete.CompleteGoalInputBoundary;
import use_case.goal.complete.CompleteGoalInteractor;
import use_case.goal.create.CreateGoalInputBoundary;
import use_case.goal.create.CreateGoalInteractor;
import use_case.goal.delete.DeleteGoalInputBoundary;
import use_case.goal.delete.DeleteGoalInteractor;
import use_case.goal.get.GetGoalsInputBoundary;
import use_case.goal.get.GetGoalsInteractor;
import use_case.goal.get_single.GetGoalInputBoundary;
import use_case.goal.get_single.GetGoalInteractor;
import use_case.log_workout.add_exercise.AddExerciseInputBoundary;
import use_case.log_workout.add_exercise.AddExerciseInteractor;
import use_case.log_workout.create_workout.CreateWorkoutInputBoundary;
import use_case.log_workout.create_workout.CreateWorkoutInteractor;
import use_case.log_workout.discard_workout.DiscardWorkoutDraftInputBoundary;
import use_case.log_workout.discard_workout.DiscardWorkoutDraftInteractor;
import use_case.log_workout.get_workout.GetWorkoutInputBoundary;
import use_case.log_workout.get_workout.GetWorkoutInteractor;
import use_case.log_workout.remove_exercise.WorkoutRemoveExerciseInputBoundary;
import use_case.log_workout.remove_exercise.WorkoutRemoveExerciseInteractor;
import use_case.log_workout.remove_exercise.WorkoutRemoveExerciseOutputBoundary;
import use_case.log_workout.submit_workout.SubmitWorkoutDraftInputBoundary;
import use_case.log_workout.submit_workout.SubmitWorkoutDraftInteractor;
import use_case.log_workout.submit_workout.SubmitWorkoutDraftOutputBoundary;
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
import use_case.routine.delete.DeleteRoutineInputBoundary;
import use_case.routine.delete.DeleteRoutineInteractor;
import use_case.routine.delete.DeleteRoutineOutputBoundary;
import use_case.routine.get.GetRoutinesInputBoundary;
import use_case.routine.get.GetRoutinesInteractor;
import use_case.routine.get.GetRoutinesOutputBoundary;
import use_case.routine.get_single.GetRoutineInputBoundary;
import use_case.routine.get_single.GetRoutineInteractor;
import use_case.routine.get_single.GetRoutineOutputBoundary;
import use_case.routine.remove_exercise.RoutineRemoveExerciseInputBoundary;
import use_case.routine.remove_exercise.RoutineRemoveExerciseInteractor;
import use_case.routine.remove_exercise.RoutineRemoveExerciseOutputBoundary;
import use_case.workout_history.WorkoutHistoryDataAccessInterface;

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
    // Shared by all workout-related use cases.
    private WorkoutDraftDataAccessInterface workoutDraftDataAccess;
    // Shared by all goal-related use cases.
    private GoalRepository goalRepository;
    // Shared by all exercise search use cases.
    private SearchExerciseDataAccessInterface searchExerciseDataAccess;
    // Shared by all workout history use cases.
    private WorkoutHistoryDataAccessInterface workoutHistoryDataAccess;
    // Routine Views.
    private RoutinesAccessView routinesAccessView;
    private RoutineCreationViewModel routineCreationViewModel;
    private RoutinesAccessViewModel routinesAccessViewModel;
    private RoutineEditingView routineEditingView;
    private RoutineEditingViewModel routineEditingViewModel;
    private RoutineAddExerciseViewModel routineAddExerciseViewModel;
    private RoutineAccessView routineAccessView;
    private RoutineAccessViewModel routineAccessViewModel;
    private boolean routineCreationUseCaseAdded;
    private boolean routinesAddExerciseUseCaseAdded;
    private boolean routineAccessUseCaseAdded;
    private boolean routineDeleteExerciseUseCaseAdded;

    // Workout Views.
    private WorkoutHomepageView workoutHomepageView;
    private WorkoutHomepageViewModel workoutHomepageViewModel;
    private WorkoutDraftView workoutDraftView;
    private WorkoutDraftViewModel workoutDraftViewModel;
    private WorkoutDraftAddExerciseViewModel workoutDraftAddExerciseViewModel;
    private WorkoutAccessView workoutAccessView;
    private WorkoutAccessViewModel workoutAccessViewModel;
    private boolean workoutDraftAccessUseCaseAdded;
    private boolean workoutDraftDiscardUseCaseAdded;
    private boolean workoutDraftAddExerciseUseCaseAdded;
    private boolean workoutCreateNewUseCaseAdded;
    private boolean workoutSubmitUseCaseAdded;
    private boolean workoutUseRoutineUseCaseAdded;

    // Goal Views
    private GoalsChangeView goalsChangeView;
    private GoalsChangeViewModel goalsChangeViewModel;
    private GoalCreationViewModel goalCreationViewModel;
    private GoalAccessView goalAccessView;
    private GoalAccessViewModel goalAccessViewModel;
    private GoalCompleteView goalCompleteView;
    private GoalCompleteViewModel goalCompleteViewModel;
    private boolean goalsAccessUseCaseAdded;
    private boolean goalAccessUseCaseAdded;
    private boolean goalCreationUseCaseAdded;
    private boolean goalCompleteUseCaseAdded;
    private boolean goalDeleteUseCaseAdded;

    //Exercise Views
    private boolean searchExerciseUseCaseAdded;
    private boolean searchExerciseInstructionUseCaseAdded;

    private ExerciseAccessView exerciseAccessView;
    private ExerciseAccessViewModel exerciseAccessViewModel;
    private boolean workoutExerciseDeleteUseCaseAdded;
    private boolean routineExerciseDeleteUseCaseAdded;

    // Repository Initialization;
    // RoutineRepository
    // InMemoryWorkoutDraftDataAccess
    // SearchExerciseDataAccess
    // Exercise Catalog API
    // WorkoutHistoryDataAccess
    /** Initialize the application using default JSON file paths. */
    public AppBuilder() {
        this(
                Path.of("data", "routines.json"),
                Path.of("data", "goals.json"),
                Path.of("data", "workout history.json")
        );
    }

    /** Use JSON persistence at caller-specified paths. */
    public AppBuilder(Path routineFile, Path goalFile, Path workoutHistoryFile) {
        this(
                new JsonRoutineRepository(routineFile),
                new JsonGoalRepository(goalFile),
                new WorkoutHistoryDataAccessObject(workoutHistoryFile)
        );
    }

    /** Allow different repository implementations, including for tests. */
    public AppBuilder(RoutineRepository routineRepository,
                      GoalRepository goalRepository, WorkoutHistoryDataAccessInterface workoutHistoryDataAccess) {

        this.routineRepository =
                Objects.requireNonNull(routineRepository);

        this.goalRepository =
                Objects.requireNonNull(goalRepository);

        this.workoutHistoryDataAccess =
                Objects.requireNonNull(workoutHistoryDataAccess);

        this.workoutDraftDataAccess =
                new InMemoryWorkoutDraftDataAccess();

        ExerciseCatalogGateway exerciseCatalogGateway = new ExerciseDbApi();

        searchExerciseDataAccess = new SearchExerciseDataAccessObject(exerciseCatalogGateway);

        cardPanel.setLayout(cardLayout);
    }

    // MAIN VIEWS
    /** Create the routine list and its embedded creation overlay. */
    public AppBuilder addRoutinesAccessView() {
        if (routinesAccessView != null) {
            throw new IllegalStateException("Routine access view already added.");
        }

        routineCreationViewModel = new RoutineCreationViewModel();
        routinesAccessViewModel = new RoutinesAccessViewModel();
        routinesAccessView = new RoutinesAccessView(masterViewManager, routineCreationViewModel, routinesAccessViewModel);
        cardPanel.add(routinesAccessView, RoutinesAccessView.VIEW_NAME);
        return this;
    }

    /** Create a WorkoutHomepage View. */
    public AppBuilder addWorkoutHomepageView() {
        if (workoutHomepageView != null) {
            throw new IllegalStateException("Workout home page view already added.");
        }

        workoutHomepageViewModel = new  WorkoutHomepageViewModel();
        goalsChangeViewModel = new GoalsChangeViewModel();
        workoutHomepageView = new WorkoutHomepageView(masterViewManager, workoutHomepageViewModel, goalsChangeViewModel);
        cardPanel.add(workoutHomepageView, WorkoutHomepageView.VIEW_NAME);
        return this;
    }

    // TODO: ADD HISTORY HOMEPAGE VIEW

    // Access Views
    /** Create a workout access view to access a single complete workout. */
    public AppBuilder addWorkoutAccessView() {
        workoutAccessViewModel = new WorkoutAccessViewModel();
        workoutAccessView = new WorkoutAccessView(
                masterViewManager,
                workoutAccessViewModel
        );
        cardPanel.add(
                workoutAccessView,
                WorkoutAccessViewModel.VIEW_NAME
        );
        return this;
    }

    /** Create a goal access view to access a single goal. */
    public AppBuilder addGoalAccessView() {
        if (goalAccessView != null) {
            throw new IllegalStateException("Goal access view already added.");
        }
        goalAccessViewModel = new GoalAccessViewModel();
        goalAccessView = new GoalAccessView(masterViewManager, goalAccessViewModel);
        cardPanel.add(goalAccessView, GoalAccessView.VIEW_NAME);
        return this;
    }

    /** Create an exercise access view to access a single exercise. */
    public AppBuilder addExerciseAccessView() {
        exerciseAccessViewModel =
                new ExerciseAccessViewModel();
        exerciseAccessView = new ExerciseAccessView(
                masterViewManager,
                exerciseAccessViewModel
        );
        cardPanel.add(
                exerciseAccessView,
                ExerciseAccessViewModel.VIEW_NAME
        );
        return this;
    }

    /** Create a routine access view to access a single routine. */
    public AppBuilder addRoutineAccessView() {

        routineAccessViewModel =
                new RoutineAccessViewModel();

        routineAccessView = new RoutineAccessView(
                masterViewManager,
                routineAccessViewModel,
                exerciseAccessViewModel
        );

        cardPanel.add(
                routineAccessView,
                RoutineAccessViewModel.VIEW_NAME
        );

        return this;
    }

    // Editing Views
    // Routine Editing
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

    // Workout Draft Editing
    /** Create a workout draft editor and its embedded exercise creation overlay. */
    public AppBuilder addWorkoutDraftView() {
        if (workoutDraftView != null) {
            throw new IllegalStateException("Workout draft view already added.");
        }
        workoutDraftViewModel = new WorkoutDraftViewModel();
        workoutDraftAddExerciseViewModel = new WorkoutDraftAddExerciseViewModel();
        workoutDraftView = new WorkoutDraftView(
                masterViewManager, workoutDraftViewModel, workoutDraftAddExerciseViewModel, exerciseAccessViewModel);
        cardPanel.add(workoutDraftView, WorkoutDraftView.VIEW_NAME);
        return this;
    }

    // Goal Editing View
    /** Create a goal editing page and its embedded exercise creation overlay. */
    public AppBuilder addGoalsChangeView() {
        if (goalsChangeView != null) {
            throw new IllegalStateException("Goal change view already added.");
        }
        goalCreationViewModel = new GoalCreationViewModel();
        goalsChangeView = new GoalsChangeView(masterViewManager, goalsChangeViewModel, goalCreationViewModel);
        cardPanel.add(goalsChangeView, GoalsChangeView.VIEW_NAME);
        return this;
    }

    // Other Views

    /** Create a goal complete view to show completion of a goal. */
    public AppBuilder addGoalCompleteView() {
        if (goalCompleteView != null) {
            throw new IllegalStateException("Goal complete view already added.");
        }
        goalCompleteViewModel = new GoalCompleteViewModel();
        goalCompleteView = new GoalCompleteView(masterViewManager, goalCompleteViewModel);
        cardPanel.add(goalCompleteView, GoalCompleteView.VIEW_NAME);
        return this;
    }

    // USE CASES
        // Routine Use Cases;
    public AppBuilder addRoutinesAccessUseCase() {
        final GetRoutinesOutputBoundary outputBoundary = new RoutinesAccessPresenter(routinesAccessViewModel);

        final GetRoutinesInputBoundary interactor = new GetRoutinesInteractor(routineRepository, outputBoundary);

        final RoutinesAccessController routinesAccessController = new RoutinesAccessController(interactor);

        routinesAccessView.setRoutineAccessController(routinesAccessController);

        return this;
    }

    public AppBuilder addRoutineEditingUseCase() {
        final GetRoutineOutputBoundary outputBoundary = new RoutineEditingPresenter(routineEditingViewModel, masterViewManager);

        final GetRoutineInputBoundary interactor = new GetRoutineInteractor(routineRepository, outputBoundary);

        final GetRoutineController getRoutineController = new GetRoutineController(interactor);

        routineEditingView.setRoutineEditingController(getRoutineController);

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
        routinesAccessView.setRoutineCreationController(controller);
        routineCreationUseCaseAdded = true;
        return this;
    }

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

    public AppBuilder addRoutineAccessUseCase() {
        requireRoutineViews();
        if (routineAccessUseCaseAdded) {
            throw new IllegalStateException(
                    "Routine access use case already added."
            );
        }
        final GetRoutineOutputBoundary outputBoundary =
                new RoutineAccessPresenter(
                        routineAccessViewModel,
                        masterViewManager
                );
        final GetRoutineInputBoundary interactor =
                new GetRoutineInteractor(
                        routineRepository,
                        outputBoundary
                );
        final GetRoutineController routineAccessController =
                new GetRoutineController(interactor);
        routineAccessView.setRoutineAccessController(
                routineAccessController
        );
        // NEW: Allow the routine list to retrieve a selected routine.
        routinesAccessView.setGetRoutineController(
                routineAccessController
        );
        routineAccessUseCaseAdded = true;
        return this;
    }

    public AppBuilder addWorkoutUseRoutineUseCase() {
        requireRoutineViews();
        if (workoutUseRoutineUseCaseAdded) {
            throw new IllegalStateException("Workout use case already added.");
        }
        final UseRoutineOutputBoundary outputBoundary = new WorkoutUseRoutinePresenter(
                masterViewManager, workoutDraftViewModel);
        final UseRoutineInputBoundary interactor = new UseRoutineInteractor(
                routineRepository, workoutDraftDataAccess, outputBoundary);
        final WorkoutUseRoutineController controller = new WorkoutUseRoutineController(interactor);
        routineAccessView.setWorkoutUseRoutineController(controller);
        workoutUseRoutineUseCaseAdded = true;
        return this;
    }

    public AppBuilder addRoutineDeleteExerciseUseCase() {
        requireRoutineViews();
        if (routineDeleteExerciseUseCaseAdded) {
            throw new IllegalStateException("Routine delete exercise use case already added.");
        }
        final DeleteRoutineOutputBoundary outputBoundary = new RoutinesDeleteRoutinePresenter(
                routinesAccessViewModel, masterViewManager);
        final DeleteRoutineInputBoundary interactor = new DeleteRoutineInteractor(
                routineRepository, outputBoundary);
        final RoutinesDeleteRoutineController controller = new RoutinesDeleteRoutineController(interactor);
        routineAccessView.setRoutinesDeleteRoutineController(controller);
        routineDeleteExerciseUseCaseAdded = true;
        return this;
    }

    private void requireRoutineViews() {
        if (routinesAccessView == null || routineEditingView == null || routineAccessView ==  null) {
            throw new IllegalStateException("Add both routine views before wiring the use case.");
        }
    }

        // Workout Use cases
    public AppBuilder addWorkoutDraftAccessUseCase() {
        requireWorkoutViews();
        if (workoutDraftAccessUseCaseAdded) {
            throw new IllegalStateException("Workout draft access use case already added.");
        }

        final WorkoutDraftAccessPresenter outputBoundary = new WorkoutDraftAccessPresenter(
                workoutDraftViewModel, masterViewManager);
        final GetWorkoutInputBoundary interactor = new GetWorkoutInteractor(
                workoutDraftDataAccess, outputBoundary);
        final WorkoutDraftAccessController controller = new WorkoutDraftAccessController(interactor);
        workoutDraftView.setWorkoutDraftAccessController(controller);
        workoutDraftAccessUseCaseAdded = true;
        return this;
    }

    public AppBuilder addWorkoutDraftDiscardUseCase() {
        requireWorkoutViews();
        if (workoutDraftDiscardUseCaseAdded) {
            throw new IllegalStateException("Workout draft discard use case already added.");
        }
        final WorkoutDraftDiscardPresenter outputBoundary = new WorkoutDraftDiscardPresenter(
                masterViewManager, workoutHomepageViewModel);
        final DiscardWorkoutDraftInputBoundary interactor = new DiscardWorkoutDraftInteractor(
                workoutDraftDataAccess, outputBoundary);
        final WorkoutDraftDiscardController controller = new WorkoutDraftDiscardController(interactor);
        workoutDraftView.setWorkoutDraftDiscardController(controller);
        workoutDraftDiscardUseCaseAdded = true;
        return this;
    }

    public AppBuilder addWorkoutDraftAddExerciseUseCase() {
        requireWorkoutViews();
        if (workoutDraftAddExerciseUseCaseAdded) {
            throw new IllegalStateException("Workout draft add exercise use case already added.");
        }
        final WorkoutDraftAddExercisePresenter outputBoundary = new WorkoutDraftAddExercisePresenter(
                workoutDraftViewModel, masterViewManager, workoutDraftAddExerciseViewModel);
        final AddExerciseInputBoundary interactor = new AddExerciseInteractor(
                workoutDraftDataAccess, outputBoundary);
        final WorkoutDraftAddExerciseController controller = new WorkoutDraftAddExerciseController(interactor);
        workoutDraftView.setWorkoutDraftAddExerciseController(controller);
        workoutDraftAddExerciseUseCaseAdded = true;
        return this;
    }

    public AppBuilder addWorkoutCreateNewUseCase() {
        requireWorkoutViews();
        if (workoutCreateNewUseCaseAdded) {
            throw new IllegalStateException("Workout create new use case already added.");
        }
        final WorkoutCreateNewPresenter outputBoundary = new WorkoutCreateNewPresenter(
                workoutDraftViewModel, masterViewManager);
        final CreateWorkoutInputBoundary interactor = new CreateWorkoutInteractor(
                workoutDraftDataAccess, outputBoundary);
        final WorkoutCreateNewController controller = new WorkoutCreateNewController(interactor);
        workoutHomepageView.setWorkoutCreateNewController(controller);
        workoutCreateNewUseCaseAdded = true;
        return this;
    }

    public AppBuilder addWorkoutSubmitUseCase() {
        requireWorkoutViews();
        if (workoutSubmitUseCaseAdded) {
            throw new IllegalStateException("Workout submit use case already added.");
        }
        final SubmitWorkoutDraftOutputBoundary outputBoundary =
                new WorkoutSubmitPresenter(
                        workoutAccessViewModel,
                        masterViewManager
                );
        final SubmitWorkoutDraftInputBoundary interactor = new SubmitWorkoutDraftInteractor(
                workoutDraftDataAccess,
                workoutHistoryDataAccess,
                outputBoundary);
        final WorkoutSubmitController controller =
                new WorkoutSubmitController(interactor);
        workoutDraftView.setWorkoutSubmitController(controller);
        workoutSubmitUseCaseAdded = true;
        return this;
    }

    private void requireWorkoutViews() {
        if (workoutDraftView == null || workoutHomepageView == null || workoutAccessView == null) {
            throw new IllegalStateException("Add workout views before wiring the use case.");
        }
    }

        // Goals Use Cases
    public AppBuilder addGoalsAccessUseCase() {
        requireGoalViews();
        if (goalsAccessUseCaseAdded) {
            throw new IllegalStateException("Goals access use case already added.");
        }
        final GoalsAccessPresenter outputBoundary = new GoalsAccessPresenter(
                workoutHomepageViewModel, goalsChangeViewModel);
        final GetGoalsInputBoundary interactor = new GetGoalsInteractor(
                goalRepository, outputBoundary);
        final GoalsAccessController controller = new GoalsAccessController(interactor);
        workoutHomepageView.setGoalsAccessController(controller);
        goalsChangeView.setGoalsAccessController(controller);
        goalsAccessUseCaseAdded = true;
        return this;
    }

    public AppBuilder addGoalAccessUseCase() {
        requireGoalViews();
        if (goalAccessUseCaseAdded) {
            throw new IllegalStateException("Goal access use case already added.");
        }
        final GoalAccessPresenter outputBoundary = new GoalAccessPresenter(
                goalAccessViewModel, masterViewManager);
        final GetGoalInputBoundary interactor = new GetGoalInteractor(
                goalRepository, outputBoundary);
        final GoalAccessController controller = new GoalAccessController(interactor);
        workoutHomepageView.setGoalAccessController(controller);
        goalsChangeView.setGoalAccessController(controller);
        goalAccessUseCaseAdded = true;
        return this;
    }

    public AppBuilder addGoalCreationUseCase() {
        requireGoalViews();
        if (goalCreationUseCaseAdded) {
            throw new IllegalStateException("Goal creation use case already added.");
        }
        final GoalCreationPresenter outputBoundary = new GoalCreationPresenter(
                workoutHomepageViewModel, masterViewManager, goalCreationViewModel);
        final CreateGoalInputBoundary interactor = new CreateGoalInteractor(
                goalRepository, outputBoundary);
        final GoalCreationController controller = new GoalCreationController(interactor);
        goalsChangeView.setGoalCreationController(controller);
        goalCreationUseCaseAdded = true;
        return this;
    }

    public AppBuilder addGoalCompleteUseCase() {
        requireGoalViews();
        if (goalCompleteUseCaseAdded) {
            throw new IllegalStateException("Goal complete use case already added.");
        }
        final GoalCompletePresenter outputBoundary = new GoalCompletePresenter(
                goalCompleteViewModel, masterViewManager);
        final CompleteGoalInputBoundary interactor = new CompleteGoalInteractor(
                goalRepository, outputBoundary);
        final GoalCompleteController controller = new GoalCompleteController(interactor);
        goalAccessView.setGoalCompleteController(controller);
        goalCompleteUseCaseAdded = true;
        return this;
    }

    public AppBuilder addGoalDeleteUseCase() {
        requireGoalViews();
        if (goalDeleteUseCaseAdded) {
            throw new IllegalStateException("Goal delete use case already added.");
        }
        final GoalDeletePresenter outputBoundary = new GoalDeletePresenter(
                workoutHomepageViewModel,
                masterViewManager);
        final DeleteGoalInputBoundary interactor = new DeleteGoalInteractor(
                goalRepository,
                outputBoundary);
        final GoalDeleteController controller = new GoalDeleteController(interactor);
        goalAccessView.setDiscardGoalController(controller);
        goalDeleteUseCaseAdded = true;
        return this;
    }

    private void requireGoalViews() {
        if (goalAccessView == null || goalCompleteView == null || goalsChangeView == null) {
            throw new IllegalStateException("Add goal views before wiring the use case.");
        }
    }

        // Exercise use cases
    public AppBuilder addWorkoutRemoveExerciseUseCase() {
        requireExerciseViews();
        if (workoutExerciseDeleteUseCaseAdded) {
            throw new IllegalStateException("Exercise delete use case already added.");
        }
        final WorkoutRemoveExerciseOutputBoundary outputBoundary =
                new WorkoutDraftDeleteExercisePresenter(
                        workoutDraftViewModel,
                        masterViewManager
                );
        final WorkoutRemoveExerciseInputBoundary interactor = new WorkoutRemoveExerciseInteractor(
                workoutDraftDataAccess, outputBoundary);
        final WorkoutDraftDeleteExerciseController controller = new WorkoutDraftDeleteExerciseController(interactor);
        exerciseAccessView.setWorkoutDraftDeleteExerciseController(
                controller
        );
        workoutExerciseDeleteUseCaseAdded = true;
        return this;
    }

    public AppBuilder addRoutineRemoveExerciseUseCase() {
        requireExerciseViews();
        if (routineExerciseDeleteUseCaseAdded) {
            throw new IllegalStateException("Exercise delete use case already added.");
        }
        final RoutineRemoveExerciseOutputBoundary outputBoundary = new RoutineRemoveExercisePresenter(
                masterViewManager);
        final RoutineRemoveExerciseInputBoundary interactor = new RoutineRemoveExerciseInteractor(
                routineRepository, outputBoundary);
        final RoutineRemoveExerciseController controller = new RoutineRemoveExerciseController(interactor);
        exerciseAccessView.setRoutineRemoveExerciseController(controller);
        routineExerciseDeleteUseCaseAdded = true;
        return this;
    }

    private void requireExerciseViews() {
        if (exerciseAccessView == null) {
            throw new IllegalStateException("Add exercise views before wiring the use case.");
        }
    }

    // API SEARCH USE CASES
    public AppBuilder addSearchExerciseUseCase() {
        requireGoalViews();
        requireRoutineViews();
        requireWorkoutViews();
        if (searchExerciseUseCaseAdded) {
            throw new IllegalStateException("Search exercise use case already added.");
        }

        final SearchExerciseViewModel searchViewModel =
                new SearchExerciseViewModel();

        final SearchExerciseOutputBoundary presenter =
                new SearchExercisePresenter(searchViewModel);

        final SearchExerciseInputBoundary interactor =
                new SearchExerciseInteractor(searchExerciseDataAccess, presenter);

        final SearchExerciseController controller =
                new SearchExerciseController(interactor);

        routineEditingView.setSearchExerciseUseCase(
                controller,
                searchViewModel
        );

        workoutDraftView.setSearchExerciseUseCase(
                controller,
                searchViewModel
        );

        goalsChangeView.setSearchExerciseUseCase(
                controller,
                searchViewModel
        );
        searchExerciseUseCaseAdded = true;
        return this;
    }

    public AppBuilder addSearchExerciseInstructionsUseCase() {
        if (searchExerciseInstructionUseCaseAdded) {
            throw new IllegalStateException("Search exercise instructions use case already added.");
        }

        final SearchExerciseInstructionsViewModel viewModel =
                new SearchExerciseInstructionsViewModel();

        final GetExerciseInstructionsOutputBoundary presenter =
                new SearchExerciseInstructionsPresenter(
                        viewModel,
                        SwingUtilities::invokeLater
                );

        final GetExerciseInstructionsInputBoundary interactor =
                new GetExerciseInstructionsInteractor(
                        searchExerciseDataAccess,
                        presenter
                );

        final SearchExerciseInstructionsController controller =
                new SearchExerciseInstructionsController(
                        interactor
                );

        routineEditingView.setSearchExerciseInstructionsUseCase(
                controller,
                viewModel
        );

        workoutDraftView.setSearchExerciseInstructionsUseCase(
                controller,
                viewModel
        );
        searchExerciseInstructionUseCaseAdded = true;
        return this;
    }


    /**
     * Creates and connects the use-routine use case.
     */
    /*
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
*/
    /**
     * Adds the add exercise use case to the application.
     *
     * @return this AppBuilder
     */
    /*
    TODO: RENAME TO addWorkoutDraftAddExerciseUseCase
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
    */
    /**
     * Adds the search exercise use case to the application.
     *
     * @return this AppBuilder
     */
    /*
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
        // TODO SEARCH EXERCISE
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
    */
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
        masterViewManager.setState(WorkoutHomepageViewModel.VIEW_NAME);
        masterViewManager.notifyViewChanged();

        return application;
    }
}
