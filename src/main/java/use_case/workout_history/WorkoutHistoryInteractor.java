package use_case.workout_history;

import entity.Exercise;
import entity.Workout;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Interactor for the workout history use case.
 */
public class WorkoutHistoryInteractor implements WorkoutHistoryInputBoundary {
    /**
     * Message for the failed use case.
     */
    static final String LOAD_FAILED_MESSAGE = "Unable to load workout history. Please try again.";

    private final WorkoutHistoryDataAccessInterface dataAccess;
    private final WorkoutHistoryOutputBoundary presenter;

    /**
     * Creates a new {@code WorkoutHistoryInteractor}.
     *
     * @param dataAccess the data access interface for loading workout history
     * @param presenter the presenter for displaying history or errors
     */
    public WorkoutHistoryInteractor(WorkoutHistoryDataAccessInterface dataAccess,
                                    WorkoutHistoryOutputBoundary presenter) {
        this.dataAccess = Objects.requireNonNull(dataAccess, "dataAccess");
        this.presenter = Objects.requireNonNull(presenter, "presenter");
    }

    @Override
    public void execute(WorkoutHistoryInputData inputData) {
        Objects.requireNonNull(inputData, "inputData");

        List<Workout> workouts;
        try {
            workouts = dataAccess.getAllWorkouts();
        } catch (WorkoutHistoryDataAccessException e) {
            presenter.prepareFailView(LOAD_FAILED_MESSAGE);
            return;
        }

        String query = inputData.getSearchParameter().toLowerCase(Locale.ROOT);
        List<WorkoutEntry> history = workouts.stream()
                .filter(workout -> matchesSearch(workout, query))
                .sorted(workoutOrder(inputData.getFilterParameter()))
                .map(WorkoutHistoryInteractor::toWorkoutEntry)
                .collect(Collectors.toList());

        presenter.prepareSuccessView(new WorkoutHistoryOutputData(history));
    }

    // Helpers

    /**
     * Checks whether a workout or any of its exercises matches the search query.
     *
     * @param workout the workout to check
     * @param query lower-cased search text; empty matches everything
     * @return {@code true} if matched
     */
    private static boolean matchesSearch(Workout workout, String query) {
        if (query.isEmpty()) {
            return true;
        }
        return containsIgnoreCase(workout.getName(), query)
                || workout.getExercises().stream()
                .anyMatch(e -> containsIgnoreCase(e.getName(), query));
    }

    /**
     * Returns whether {@code text} contains {@code lowerCaseQuery} ignoring case.
     */
    private static boolean containsIgnoreCase(String text, String lowerCaseQuery) {
        return text.toLowerCase(Locale.ROOT).contains(lowerCaseQuery);
    }

    /**
     * Returns a comparator that sorts workouts by time.
     *
     * @param ascending determines whether ascending or not
     */
    private static Comparator<Workout> workoutOrder(boolean ascending) {
        Comparator<Workout> byDate = Comparator.comparing(Workout::getLoggedAt);
        if (!ascending) {
            byDate = byDate.reversed();
        }
        return byDate.thenComparing(Workout::getName);
    }

    /**
     * Reformats the workout object as an output data object for exterior presenters.
     */
    private static WorkoutEntry toWorkoutEntry(Workout workout) {
        List<ExerciseEntry> exercises = workout.getExercises().stream()
                .map(WorkoutHistoryInteractor::toExerciseEntry)
                .collect(Collectors.toList());
        return new WorkoutEntry(workout.getName(), workout.getLoggedAt(), exercises);
    }

    /**
     * Reformats the exercise object as an output data object for exterior presenters.
     */
    private static ExerciseEntry toExerciseEntry(Exercise exercise) {
        return new ExerciseEntry(exercise.getName(), exercise.getLoggedAt(), exercise.getSets(),
                exercise.getRepsOrDistance(), exercise.getWeightOrTime());
    }
}
